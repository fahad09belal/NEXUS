/**
 * Strict ELF32 little-endian ARM executable header/program-header reader.
 * Maps PT_LOAD segments into caller-provided guest RAM. Relocations, dynamic
 * linking, TLS, and interpreter binaries are intentionally unsupported.
 */
public final class Elf32Loader {
    public static final class Image {
        public final int entry;
        public final int programHeaders;
        public Image(int e,int p) { entry=e; programHeaders=p; }
    }
    private static int u8(byte[] b,int p) { return b[p] & 255; }
    private static int u16(byte[] b,int p) {
        return u8(b,p) | (u8(b,p+1)<<8);
    }
    private static int u32(byte[] b,int p) {
        return u8(b,p) | (u8(b,p+1)<<8) |
               (u8(b,p+2)<<16) | (u8(b,p+3)<<24);
    }
    private static void range(byte[] b,int p,int n) {
        if (p<0 || n<0 || (long)p+n>b.length)
            throw new IllegalArgumentException("ELF range outside file");
    }
    public static Image load(byte[] elf, GuestMemory memory) {
        range(elf,0,52);
        if (u8(elf,0)!=127 || u8(elf,1)!=69 ||
            u8(elf,2)!=76 || u8(elf,3)!=70)
            throw new IllegalArgumentException("not ELF");
        if (u8(elf,4)!=1 || u8(elf,5)!=1 || u8(elf,6)!=1)
            throw new IllegalArgumentException("requires ELF32 little-endian");
        if (u16(elf,16)!=2 || u16(elf,18)!=40)
            throw new IllegalArgumentException("requires ARM executable");
        int entry=u32(elf,24), phoff=u32(elf,28);
        int ehsize=u16(elf,40), phentsize=u16(elf,42), phnum=u16(elf,44);
        if (ehsize<52 || phentsize<32 || phnum==0 || phnum>64)
            throw new IllegalArgumentException("invalid ELF headers");
        range(elf,phoff,phentsize*phnum);
        int loaded=0;
        for(int i=0;i<phnum;i++) {
            int p=phoff+i*phentsize;
            if(u32(elf,p)!=1) continue;
            int off=u32(elf,p+4), va=u32(elf,p+8);
            int filesz=u32(elf,p+16), memsz=u32(elf,p+20);
            if(filesz<0 || memsz<filesz || memsz>memory.size())
                throw new IllegalArgumentException("invalid PT_LOAD size");
            range(elf,off,filesz);
            memory.copyIn(va,elf,off,filesz);
            for(int j=filesz;j<memsz;j++) memory.write8(va+j,0);
            loaded++;
        }
        if(loaded==0) throw new IllegalArgumentException("no loadable segments");
        return new Image(entry,phnum);
    }
}
