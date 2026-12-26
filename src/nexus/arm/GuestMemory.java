package nexus.arm;
public final class GuestMemory {
 private final byte[] data;
 public GuestMemory(int bytes){if(bytes<=0)throw new IllegalArgumentException("RAM size");data=new byte[bytes];}
 public int size(){return data.length;}
 public int read8(int a){check(a,1);return data[a]&255;}
 public int read32(int a){return read8(a)|(read8(a+1)<<8)|(read8(a+2)<<16)|(read8(a+3)<<24);}
 public void write8(int a,int v){check(a,1);data[a]=(byte)v;}
 public void write32(int a,int v){write8(a,v);write8(a+1,v>>>8);write8(a+2,v>>>16);write8(a+3,v>>>24);}
 public void copyIn(int a,byte[] s,int o,int n){if(s==null||o<0||n<0||o>s.length-n)throw new IllegalArgumentException("source range");check(a,n);System.arraycopy(s,o,data,a,n);}
 public void zero(int a,int n){check(a,n);for(int i=0;i<n;i++)data[a+i]=0;}
 private void check(int a,int n){if(a<0||n<0||a>data.length-n)throw new IndexOutOfBoundsException("guest address");}
}