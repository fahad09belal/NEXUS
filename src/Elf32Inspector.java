/**
 * NEXUS ARM ELF32 inspector.
 *
 * Parses ELF headers only; it does NOT load or execute native code.
 * Kept compatible with the project's CLDC 1.1 / Java ME source level.
 */
public final class Elf32Inspector {
    public static final int ELFCLASS32 = 1;
    public static final int ELFDATA2LSB = 1;
    public static final int ELFDATA2MSB = 2;
    public static final int EM_ARM = 40;
    public static final int ET_EXEC = 2;
    public static final int ET_DYN = 3;

    private Elf32Inspector() { }

    public static final class Info {
        public final int elfType;
        public final int machine;
        public final int dataEncoding;
        public final long entryPoint;
        public final long programHeaderOffset;
        public final int programHeaderEntrySize;
        public final int programHeaderCount;

        private Info(int type, int mach, int data, long entry,
                     long phoff, int phentsize, int phnum) {
            elfType = type;
            machine = mach;
            dataEncoding = data;
            entryPoint = entry;
            programHeaderOffset = phoff;
            programHeaderEntrySize = phentsize;
            programHeaderCount = phnum;
        }

        public boolean isArm32() {
            return machine == EM_ARM;
        }

        public boolean isExecutableImage() {
            return elfType == ET_EXEC || elfType == ET_DYN;
        }
    }

    /**
     * Inspect an ELF image held in memory.
     * @throws IllegalArgumentException when the input is not a supported
     *         ELF32 header or is truncated.
     */
    public static Info inspect(byte[] image) {
        if (image == null || image.length < 52)
            throw new IllegalArgumentException("ELF header truncated");

        if ((image[0] & 255) != 0x7f ||
            image[1] != 'E' || image[2] != 'L' || image[3] != 'F')
            throw new IllegalArgumentException("Not an ELF file");

        int elfClass = image[4] & 255;
        int data = image[5] & 255;
        if (elfClass != ELFCLASS32)
            throw new IllegalArgumentException("Only ELF32 is supported");
        if (data != ELFDATA2LSB && data != ELFDATA2MSB)
            throw new IllegalArgumentException("Unknown ELF byte order");
        if ((image[6] & 255) != 1)
            throw new IllegalArgumentException("Unsupported ELF version");

        boolean little = data == ELFDATA2LSB;
        int type = u16(image, 16, little);
        int machine = u16(image, 18, little);
        long entry = u32(image, 24, little);
        long phoff = u32(image, 28, little);
        int ehsize = u16(image, 40, little);
        int phentsize = u16(image, 42, little);
        int phnum = u16(image, 44, little);

        if (ehsize < 52 || ehsize > image.length)
            throw new IllegalArgumentException("Invalid ELF header size");
        if (phnum > 0 && phentsize < 32)
            throw new IllegalArgumentException("Invalid program header size");
        if (phnum > 0) {
            long end = phoff + ((long) phentsize * (long) phnum);
            if (phoff < 0 || end < phoff || end > image.length)
                throw new IllegalArgumentException("Program headers truncated");
        }

        return new Info(type, machine, data, entry, phoff,
                        phentsize, phnum);
    }

    private static int u16(byte[] b, int p, boolean little) {
        if (little)
            return (b[p] & 255) | ((b[p + 1] & 255) << 8);
        return ((b[p] & 255) << 8) | (b[p + 1] & 255);
    }

    private static long u32(byte[] b, int p, boolean little) {
        long a = b[p] & 255L;
        long c = b[p + 1] & 255L;
        long d = b[p + 2] & 255L;
        long e = b[p + 3] & 255L;
        if (little)
            return a | (c << 8) | (d << 16) | (e << 24);
        return (a << 24) | (c << 16) | (d << 8) | e;
    }
}
