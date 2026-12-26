public final class ArmCoreSelfTest {
    private static void check(boolean ok,String name) {
        if(!ok) throw new RuntimeException("FAIL: "+name);
        System.out.println("PASS: "+name);
    }
    public static void main(String[] args) {
        GuestMemory mem=new GuestMemory(0x1000,4096);
        mem.write32(0x1000,0xE3A0002A); // MOV r0,#42
        mem.write32(0x1004,0xE2801008); // ADD r1,r0,#8
        Armv5Cpu cpu=new Armv5Cpu(mem);
        cpu.setPc(0x1000);
        check(cpu.run(2)==2,"two ARM instructions execute");
        check(cpu.getRegister(0)==42,"MOV immediate");
        check(cpu.getRegister(1)==50,"ADD immediate");
        mem.write8(0x1010,0xA5);
        check(mem.read8(0x1010)==0xA5,"guest byte memory");
        mem.write32(0x1014,0x12345678);
        check(mem.read32(0x1014)==0x12345678,"guest little-endian word memory");
        boolean trapped=false;
        try { mem.read8(0x0FFF); }
        catch(IndexOutOfBoundsException e) { trapped=true; }
        check(trapped,"guest memory bounds");
        System.out.println("ARM core smoke tests passed.");
    }
}
