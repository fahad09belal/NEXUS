package nexus.arm;
/** Initial ARM EABI syscall dispatch. This is not yet a complete Linux ABI. */
public final class LinuxSyscalls {
 public static final int EXIT=1,READ=3,WRITE=4,OPEN=5,CLOSE=6,LSEEK=19,BRK=45,UNAME=122;
 private final GuestMemory mem;private final VirtualFileSystem fs;private final StringBuffer console=new StringBuffer();private boolean exited;
 public LinuxSyscalls(GuestMemory m,VirtualFileSystem f){mem=m;fs=f;}
 public boolean hasExited(){return exited;}
 public String takeConsoleText(){String s=console.toString();console.setLength(0);return s;}
 public void dispatch(ArmCpu cpu,int nr){int fd=cpu.r[0],ptr=cpu.r[1],len=cpu.r[2];switch(nr){
 case EXIT:exited=true;cpu.stop();cpu.r[0]=0;break;
 case WRITE:if(fd==1||fd==2){if(len<0||len>65536){cpu.r[0]=-22;break;}for(int i=0;i<len;i++)console.append((char)mem.read8(ptr+i));cpu.r[0]=len;}else cpu.r[0]=-9;break;
 case READ:case OPEN:case LSEEK:cpu.r[0]=-38;break;
 case CLOSE:cpu.r[0]=-9;break;
 case BRK:cpu.r[0]=0;break;
 case UNAME:cpu.r[0]=-38;break;
 default:cpu.r[0]=-38;
 }}
}