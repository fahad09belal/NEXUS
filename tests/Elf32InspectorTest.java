/**
 * Small no-dependency regression harness for Elf32Inspector.
 * Run with: javac -d build/test-classes src/Elf32Inspector.java
 * tests/Elf32InspectorTest.java && java -cp build/test-classes Elf32InspectorTest
 */
public final class Elf32InspectorTest {
    private static void check(boolean ok, String message) {
        if (!ok) throw new RuntimeException("FAIL: " + message);
    }

    private static byte[] minimalArmElf() {
        byte[] b = new byte[52];
        b[0] = 0x7f; b[1] = 'E'; b[2] = 'L'; b[3] = 'F';
        b[4] = 1; // ELF32
        b[5] = 1; // little endian
        b[6] = 1; // ELF version
        b[16] = 2; // ET_EXEC
        b[18] = 40; // EM_ARM
        b[20] = 1; // e_version
        b[24] = 0x00; b[25] = 0x10; b[26] = 0x00; b[27] = 0x00;
        b[40] = 52; // e_ehsize
        return b;
    }

    public static void main(String[] args) {
        Elf32Inspector.Info info = Elf32Inspector.inspect(minimalArmElf());
        check(info.isArm32(), "ARM machine field");
        check(info.isExecutableImage(), "ET_EXEC type");
        check(info.entryPoint == 0x1000L, "entry point");
        check(info.dataEncoding == Elf32Inspector.ELFDATA2LSB,
              "little-endian encoding");

        boolean rejected = false;
        try { Elf32Inspector.inspect(new byte[] { 1, 2, 3 }); }
        catch (IllegalArgumentException expected) { rejected = true; }
        check(rejected, "truncated header rejected");

        byte[] bad = minimalArmElf();
        bad[4] = 2; // ELF64
        rejected = false;
        try { Elf32Inspector.inspect(bad); }
        catch (IllegalArgumentException expected) { rejected = true; }
        check(rejected, "ELF64 rejected");

        System.out.println("Elf32Inspector: all tests passed");
    }
}
