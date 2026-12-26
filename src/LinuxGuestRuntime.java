/**
 * Wires the initial ARM interpreter, bounded guest RAM, ELF loader and syscall
 * bridge. It is a bring-up harness, not a complete Linux runtime: the CPU
 * instruction subset and syscall ABI are incomplete and no kernel is present.
 */
public final class LinuxGuestRuntime {
    public static final int DEFAULT_BASE=0x00010000;
    private final GuestMemory memory;
    private final Armv5Cpu cpu;
    private final LinuxSyscalls syscalls;
    private LinuxGuestRuntime(int ramBytes,LinuxSyscalls.Console console) {
        memory=new GuestMemory(DEFAULT_BASE,ramBytes);
        cpu=new Armv5Cpu(memory);
        syscalls=new LinuxSyscalls(memory,console,DEFAULT_BASE+0x1000);
        cpu.setSyscallTrap(syscalls);
    }
    public static LinuxGuestRuntime load(byte[] elf,int ramBytes,
            LinuxSyscalls.Console console) {
        LinuxGuestRuntime guest=new LinuxGuestRuntime(ramBytes,console);
        Elf32Loader.Image image=Elf32Loader.load(elf,guest.memory);
        guest.cpu.setPc(image.entry);
        return guest;
    }
    public int runSlice(int instructionBudget) {
        if(instructionBudget<1) return 0;
        return cpu.run(instructionBudget);
    }
    public boolean hasExited() { return syscalls.hasExited(); }
    public int exitStatus() { return syscalls.exitStatus(); }
    public long instructionsExecuted() { return cpu.getInstructionCount(); }
    public boolean haltedOnUnsupportedInstruction() {
        return cpu.isHalted() && !syscalls.hasExited();
    }
}
