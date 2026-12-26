package nexus.arm;
/** Bounds-checked ELF32 LE ARM ET_EXEC PT_LOAD loader. */
public final class Elf32Loader {
 public static final class Image{public final int entry;Image(int e){entry=e;}}
 private Elf32Loader(){}
 public static Image load(byte[] b,GuestMemory m){if(b==null||b.length<52)throw new IllegalArgumentException("short ELF");if((b[0]&255)!=127||b[1]!='E'||b[2]!='L'||b[3]!='F'||b[4]!=1||b[5]!=1)throw new IllegalArgumentException("ELF32 LE required");if(u16(b,16)!=2||u16(b,18)!=40)throw new IllegalArgumentException("ARM ET_EXEC required");int entry=i32(b,24),off=i32(b,28),size=u16(b,42),num=u16(b,44);if(size<32||off<0||num>64||off>b.length-size*num)throw new IllegalArgumentException("bad PHDR table");boolean ok=false;for(int n=0;n<num;n++){int p=off+n*size;if(i32(b,p)!=1)continue;int f=i32(b,p+4),v=i32(b,p+8),fs=i32(b,p+16),ms=i32(b,p+20);if(f<0||fs<0||ms<fs||f>b.length-fs)throw new IllegalArgumentException("bad PT_LOAD");m.copyIn(v,b,f,fs);if(ms>fs)m.zero(v+fs,ms-fs);ok=true;}if(!ok||entry<0||entry>=m.size())throw new IllegalArgumentException("no loadable segment/entry");return new Image(entry);}
 private static int u16(byte[]b,int p){return(b[p]&255)|((b[p+1]&255)<<8);}private static int i32(byte[]b,int p){return(b[p]&255)|((b[p+1]&255)<<8)|((b[p+2]&255)<<16)|(b[p+3]<<24);}
}