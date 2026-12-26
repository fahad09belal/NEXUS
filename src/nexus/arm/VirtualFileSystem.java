package nexus.arm;
import java.util.Hashtable;import java.util.Vector;
/** In-memory sandbox filesystem; paths cannot escape the guest namespace. */
public final class VirtualFileSystem {
 private final Hashtable files=new Hashtable();
 public VirtualFileSystem(){mkdir("/");mkdir("/bin");mkdir("/dev");mkdir("/etc");mkdir("/proc");mkdir("/tmp");mkdir("/root");}
 public synchronized void mkdir(String p){files.put(normal(p),new byte[0]);}
 public synchronized void put(String p,byte[] b){if(b==null)throw new IllegalArgumentException();String k=normal(p);parent(k);byte[] c=new byte[b.length];System.arraycopy(b,0,c,0,b.length);files.put(k,c);}
 public synchronized byte[] read(String p){byte[] b=(byte[])files.get(normal(p));if(b==null)throw new IllegalArgumentException("ENOENT");byte[] c=new byte[b.length];System.arraycopy(b,0,c,0,b.length);return c;}
 public synchronized boolean exists(String p){return files.containsKey(normal(p));}
 public synchronized String[] list(String p){String k=normal(p),pre=k.equals("/")?"/":k+"/";Vector v=new Vector();java.util.Enumeration e=files.keys();while(e.hasMoreElements()){String q=(String)e.nextElement();if(q.startsWith(pre)&&q.indexOf('/',pre.length())<0)v.addElement(q.substring(pre.length()));}String[] a=new String[v.size()];v.copyInto(a);return a;}
 private void parent(String p){int n=p.lastIndexOf('/');String q=n==0?"/":p.substring(0,n);if(!files.containsKey(q))throw new IllegalArgumentException("ENOENT parent");}
 private String normal(String p){if(p==null||p.length()==0)throw new IllegalArgumentException("path");String s=p.startsWith("/")?p:"/"+p;StringBuffer clean=new StringBuffer();boolean slash=false;for(int i=0;i<s.length();i++){char ch=s.charAt(i);if(ch=='/'){if(!slash)clean.append(ch);slash=true;}else{clean.append(ch);slash=false;}}s=clean.toString();if(s.indexOf("/../")>=0||s.endsWith("/..")||s.indexOf("/./")>=0)throw new IllegalArgumentException("unsafe path");if(s.length()>1&&s.endsWith("/"))s=s.substring(0,s.length()-1);return s;}
}