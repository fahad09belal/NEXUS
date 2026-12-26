/** Bounded little-endian guest RAM implementing the ARM CPU bus. */
public final class GuestMemory implements Armv5Cpu.Bus {
    private final byte[] data;
    private final int base;
    public GuestMemory(int baseAddress, int size) {
        if (size <= 0) throw new IllegalArgumentException("size");
        base = baseAddress;
        data = new byte[size];
    }
    private int offset(int address, int length) {
        long off = ((long) address) - ((long) base);
        if (off < 0 || off + length > data.length)
            throw new IndexOutOfBoundsException("guest address");
        return (int) off;
    }
    public int size() { return data.length; }
    public int baseAddress() { return base; }
    public int read8(int address) { return data[offset(address,1)] & 255; }
    public void write8(int address, int value) {
        data[offset(address,1)] = (byte) value;
    }
    public int read32(int address) {
        int p = offset(address,4);
        return (data[p] & 255) | ((data[p+1] & 255) << 8) |
               ((data[p+2] & 255) << 16) | (data[p+3] << 24);
    }
    public void write32(int address, int value) {
        int p = offset(address,4);
        data[p] = (byte)value;
        data[p+1] = (byte)(value >>> 8);
        data[p+2] = (byte)(value >>> 16);
        data[p+3] = (byte)(value >>> 24);
    }
    public void copyIn(int address, byte[] source, int sourceOffset, int length) {
        int p = offset(address,length);
        if (sourceOffset < 0 || length < 0 ||
                sourceOffset + length > source.length)
            throw new IndexOutOfBoundsException("source");
        System.arraycopy(source,sourceOffset,data,p,length);
    }
    public void clear() {
        for (int i=0;i<data.length;i++) data[i]=0;
    }
}
