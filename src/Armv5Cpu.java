/**
 * Small ARM-state interpreter core for the NEXUS guest runtime.
 * Implements a deliberately limited ARMv4/ARMv5-compatible instruction subset.
 * This is not yet sufficient to boot Linux: Thumb, CP15, exceptions, MMU,
 * coprocessors, block transfers, multiply, and many opcodes remain TODO.
 */
public final class Armv5Cpu {
    public interface Bus {
        int read32(int address);
        void write32(int address, int value);
        int read8(int address);
        void write8(int address, int value);
    }
    private final int[] r = new int[16];
    private final Bus bus;
    private boolean n,z,c,v;
    private boolean halted;
    private long instructions;
    private SyscallTrap syscallTrap;
    public interface SyscallTrap { void handle(Armv5Cpu cpu, int immediate); }
    public void setSyscallTrap(SyscallTrap trap) { syscallTrap = trap; }

    public Armv5Cpu(Bus memory) { bus = memory; }
    public int getRegister(int index) { return r[index & 15]; }
    public void setRegister(int index, int value) { r[index & 15] = value; }
    public void setPc(int value) { r[15] = value; halted = false; }
    public int getPc() { return r[15]; }
    public long getInstructionCount() { return instructions; }
    public boolean isHalted() { return halted; }
    public void halt() { halted = true; }

    private boolean condition(int cond) {
        switch (cond) {
        case 0: return z;
        case 1: return !z;
        case 2: return c;
        case 3: return !c;
        case 4: return n;
        case 5: return !n;
        case 6: return v;
        case 7: return !v;
        case 8: return c && !z;
        case 9: return !c || z;
        case 10: return n == v;
        case 11: return n != v;
        case 12: return !z && n == v;
        case 13: return z || n != v;
        case 14: return true;
        default: return false;
        }
    }
    private void nz(int value) { n = value < 0; z = value == 0; }
    private int reg(int index) {
        index &= 15;
        return index == 15 ? r[15] + 4 : r[index];
    }
    private int operand2(int ins) {
        if ((ins & 0x02000000) != 0) {
            int imm = ins & 255;
            int rot = ((ins >>> 8) & 15) * 2;
            if (rot == 0) return imm;
            return (imm >>> rot) | (imm << (32 - rot));
        }
        int rm = ins & 15;
        int value = reg(rm);
        int type = (ins >>> 5) & 3;
        int amount;
        if ((ins & 0x10) != 0) amount = reg((ins >>> 8) & 15) & 255;
        else amount = (ins >>> 7) & 31;
        if (amount == 0) return value;
        if (type == 0) return value << amount;
        if (type == 1) return value >>> amount;
        if (type == 2) return value >> amount;
        return (value >>> amount) | (value << (32 - amount));
    }

    /** Execute at most max instructions; returns number executed. */
    public int run(int max) {
        int done = 0;
        while (!halted && done < max) {
            int pc = r[15];
            int ins = bus.read32(pc);
            r[15] = pc + 4;
            execute(ins, pc);
            done++;
            instructions++;
        }
        return done;
    }

    public void execute(int ins, int pc) {
        int cond = ins >>> 28;
        if (!condition(cond)) return;
        if ((ins & 0x0F000000) == 0x0F000000) {
            if (syscallTrap == null) halted = true;
            else syscallTrap.handle(this, ins & 0x00FFFFFF);
            return;
        }
        if ((ins & 0x0E000000) == 0x0A000000) {
            int off = ins & 0x00FFFFFF;
            if ((off & 0x00800000) != 0) off |= 0xFF000000;
            if ((ins & 0x01000000) != 0) r[14] = pc + 4;
            r[15] = pc + 8 + (off << 2);
            return;
        }
        if ((ins & 0x0C000000) == 0x04000000) {
            transfer(ins);
            return;
        }
        if ((ins & 0x0C000000) == 0) {
            dataProcessing(ins);
            return;
        }
        // Unsupported instruction: stop rather than silently corrupt state.
        halted = true;
    }

    private void dataProcessing(int ins) {
        int opcode = (ins >>> 21) & 15;
        boolean setFlags = (ins & 0x00100000) != 0;
        int rn = reg((ins >>> 16) & 15);
        int op2 = operand2(ins);
        int result = 0;
        boolean write = true;
        switch (opcode) {
        case 0: result = rn & op2; break;
        case 1: result = rn ^ op2; break;
        case 2: result = rn - op2; break;
        case 3: result = op2 - rn; break;
        case 4: result = rn + op2; break;
        case 8: result = rn & op2; write = false; setFlags = true; break;
        case 9: result = rn ^ op2; write = false; setFlags = true; break;
        case 10: result = rn - op2; write = false; setFlags = true; break;
        case 11: result = rn + op2; write = false; setFlags = true; break;
        case 12: result = rn | op2; break;
        case 13: result = op2; break;
        case 14: result = rn & ~op2; break;
        case 15: result = ~op2; break;
        default: halted = true; return;
        }
        if (setFlags) nz(result);
        if (write) {
            int rd = (ins >>> 12) & 15;
            r[rd] = result;
            if (rd == 15) r[15] = result;
        }
    }

    private void transfer(int ins) {
        boolean pre = (ins & 0x01000000) != 0;
        boolean up = (ins & 0x00800000) != 0;
        boolean byteTransfer = (ins & 0x00400000) != 0;
        boolean writeBack = (ins & 0x00200000) != 0;
        boolean load = (ins & 0x00100000) != 0;
        int rn = (ins >>> 16) & 15;
        int rd = (ins >>> 12) & 15;
        int base = reg(rn);
        int offset = (ins & 0x02000000) != 0 ?
                operand2(ins) : (ins & 4095);
        int adjusted = up ? base + offset : base - offset;
        int address = pre ? adjusted : base;
        if (load) r[rd] = byteTransfer ?
                bus.read8(address) & 255 : bus.read32(address);
        else if (byteTransfer) bus.write8(address, reg(rd));
        else bus.write32(address, reg(rd));
        if (!pre || writeBack) r[rn] = adjusted;
    }
}
