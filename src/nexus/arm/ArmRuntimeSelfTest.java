package nexus.arm;

/** Deterministic host-side smoke tests for the implemented runtime subset. */
public final class ArmRuntimeSelfTest {
 private static void check(boolean ok,String message){if(!ok)throw new RuntimeException("FAIL: "+message);}
 public static void main(String[] args){
  GuestMemory m=new GuestMemory(4096);
  m.write32(0,0xE3A0002A); // MOV r0,#42
  m.write32(4,0xE2801001); // ADD r1,r0,#1
  m.write32(8,0xE5821000); // STR r1,[r2]
  m.write32(12,0xE5923000); // LDR r3,[r2]
  ArmCpu cpu=new ArmCpu(m);cpu.reset(0,4000);cpu.r[2]=512;
  cpu.step();cpu.step();cpu.step();cpu.step();
  check(cpu.r[0]==42,"MOV immediate");
  check(cpu.r[1]==43,"ADD immediate");
  check(m.read32(512)==43,"STR word");
  check(cpu.r[3]==43,"LDR word");
  VirtualFileSystem fs=new VirtualFileSystem();
  fs.mkdir("/bin");fs.put("/bin/test",new byte[]{1,2,3});
  check(fs.read("/bin/test").length==3,"VFS read");
  check(fs.exists("/bin/test"),"VFS exists");
  byte[] msg=new byte[]{'O','K','\n'};m.copyIn(700,msg,0,msg.length);
  LinuxSyscalls sc=new LinuxSyscalls(m,fs);cpu.r[0]=1;cpu.r[1]=700;cpu.r[2]=3;
  sc.dispatch(cpu,LinuxSyscalls.WRITE);
  check(cpu.r[0]==3,"write return");
  check("OK\n".equals(sc.takeConsoleText()),"console output");
  sc.dispatch(cpu,LinuxSyscalls.EXIT);
  check(sc.hasExited()&&cpu.isHalted(),"exit");
  System.out.println("NEXUS ARM runtime subset: PASS");
 }
}