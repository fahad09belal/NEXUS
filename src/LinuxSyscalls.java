/**
 * First Linux ARM EABI syscall bridge for the NEXUS guest.
 * Supported calls are deliberately few: exit, read, write, getpid, brk,
 * uname. Unsupported calls return -ENOSYS. No host filesystem access exists.
 */
public final class LinuxSyscalls implements Armv5Cpu.SyscallTrap {
    public interface Console {
        int read(byte[] dst, int offset, int length);
        void write(byte[] src, int offset, int length);
    }
    private final GuestMemory memory;
    private final Console console;
    private int brk;
    private boolean exited;
    private int exitStatus;
    private static final int ENOSYS = 38;
    private static final int EFAULT = 14;
    public LinuxSyscalls(GuestMemory mem, Console io, int initialBrk) {
        memory=mem; console=io; brk=initialBrk;
    }
    public boolean hasExited() { return exited; }
    public int exitStatus() { return exitStatus; }
    private void result(Armv5Cpu c,int value) { c.setRegister(0,value); }
    private void putString(int address,String value) {
        for(int i=0;i<65;i++) {
            int ch = i<value.length() ? value.charAt(i) : 0;
            memory.write8(address+i,ch);
            if(ch==0) break;
        }
    }
    public void handle(Armv5Cpu cpu,int immediate) {
        int nr=cpu.getRegister(7);
        int a0=cpu.getRegister(0), a1=cpu.getRegister(1);
        int a2=cpu.getRegister(2);
        try {
            if(nr==1) {
                exitStatus=a0; exited=true; cpu.halt(); result(cpu,0);
            } else if(nr==3) {
                if(a0!=0) { result(cpu,-ENOSYS); return; }
                int count=a2;
                if(count<0 || count>4096) { result(cpu,-EFAULT); return; }
                byte[] data=new byte[count];
                int got=console.read(data,0,count);
                if(got<0) got=0;
                for(int i=0;i<got;i++) memory.write8(a1+i,data[i]);
                result(cpu,got);
            } else if(nr==4) {
                if(a0!=1 && a0!=2) { result(cpu,-ENOSYS); return; }
                if(a2<0 || a2>4096) { result(cpu,-EFAULT); return; }
                byte[] data=new byte[a2];
                for(int i=0;i<a2;i++) data[i]=(byte)memory.read8(a1+i);
                console.write(data,0,a2);
                result(cpu,a2);
            } else if(nr==20) {
                result(cpu,1);
            } else if(nr==45) {
                if(a0==0) result(cpu,brk);
                else if(a0>=brk && a0<memory.baseAddress()+memory.size()) {
                    brk=a0; result(cpu,brk);
                } else result(cpu,brk);
            } else if(nr==122) {
                putString(a0,"Linux");
                putString(a0+65,"nexus");
                putString(a0+130,"0.1.0");
                putString(a0+195,"#1 JavaME ARM guest");
                putString(a0+260,"armv5tejl");
                putString(a0+325,"");
                result(cpu,0);
            } else {
                result(cpu,-ENOSYS);
            }
        } catch(IndexOutOfBoundsException e) {
            result(cpu,-EFAULT);
        }
    }
}
