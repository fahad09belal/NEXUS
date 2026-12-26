package nexus.arm;
/** ARM-state interpreter prototype. Unsupported encodings trap, never silently execute. */
public final class ArmCpu {
 public final int[] r=new int[16]; public boolean n,z,c,v;
 private final GuestMemory mem; private boolean halted;
 public ArmCpu(GuestMemory m){if(m==null)throw new IllegalArgumentException();mem=m;}
 public boolean isHalted(){return halted;}
 public void reset(int pc,int sp){for(int i=0;i<16;i++)r[i]=0;r[13]=sp;r[15]=pc;n=z=c=v=false;halted=false;}
 public void stop(){halted=true;}
 public void step(){if(halted)return;int pc=r[15],ins=mem.read32(pc);r[15]=pc+4;int cond=ins>>>28;if(!condition(cond))return;
  if((ins&0x0c000000)==0)data(ins);else if((ins&0x0c000000)==0x04000000)transfer(ins);else if((ins&0x0e000000)==0x0a000000)branch(ins,pc);else throw new IllegalArgumentException("unsupported ARM opcode @"+Integer.toHexString(pc));}
 private void data(int i){int op=(i>>>21)&15,rn=(i>>>16)&15,rd=(i>>>12)&15,a=r[rn],b;
  if((i&(1<<25))!=0){int x=i&255,rot=((i>>>8)&15)*2;b=rot==0?x:(x>>>rot)|(x<<(32-rot));}
  else{if((i&0x10)!=0)throw new IllegalArgumentException("register shift unsupported");b=r[i&15];int t=(i>>>5)&3,s=(i>>>7)&31;if(t==0)b=s==0?b:b<<s;else if(t==1)b=s==0?0:b>>>s;else if(t==2)b=s==0?(b<0?-1:0):b>>s;else b=s==0?((c?0x80000000:0)|(b>>>1)):((b>>>s)|(b<<(32-s)));}
  int out=0;boolean wr=true;switch(op){case 0:out=a&b;break;case 1:out=a^b;break;case 2:out=a-b;break;case 4:out=a+b;break;case 10:out=a-b;wr=false;break;case 12:out=a|b;break;case 13:out=b;break;case 14:out=a&~b;break;case 15:out=~b;break;default:throw new IllegalArgumentException("unsupported data opcode "+op);}
  if((i&(1<<20))!=0||!wr){n=out<0;z=out==0;if(op==2||op==10)c=((a&0xffffffffL)>=(b&0xffffffffL));if(op==4)c=((a&0xffffffffL)+(b&0xffffffffL))>0xffffffffL;}
  if(wr){if(rd==15)throw new IllegalArgumentException("PC destination unsupported");r[rd]=out;}}
 private void transfer(int i){boolean pre=(i&(1<<24))!=0,up=(i&(1<<23))!=0,byteOp=(i&(1<<22))!=0,wb=(i&(1<<21))!=0,load=(i&(1<<20))!=0;int rn=(i>>>16)&15,rd=(i>>>12)&15,off=i&4095;if((i&(1<<25))!=0)throw new IllegalArgumentException("register offset unsupported");int base=r[rn],addr=pre?(up?base+off:base-off):base;if(load)r[rd]=byteOp?mem.read8(addr):mem.read32(addr);else{if(byteOp)mem.write8(addr,r[rd]);else mem.write32(addr,r[rd]);}if(!pre||wb)r[rn]=up?base+off:base-off;}
 private void branch(int i,int pc){int off=(i&0xffffff)<<8;off>>=6;if((i&(1<<24))!=0)r[14]=pc+4;r[15]=pc+8+off;}
 private boolean condition(int x){switch(x){case 0:return z;case 1:return !z;case 2:return c;case 3:return !c;case 4:return n;case 5:return !n;case 6:return v;case 7:return !v;case 8:return c&&!z;case 9:return !c||z;case 10:return n==v;case 11:return n!=v;case 12:return !z&&(n==v);case 13:return z||(n!=v);case 14:return true;default:return false;}}
}