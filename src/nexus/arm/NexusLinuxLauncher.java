package nexus.arm;
import javax.microedition.midlet.MIDlet;
import javax.microedition.lcdui.Display;
import javax.microedition.lcdui.Displayable;

/** Entry point for opening the diagnostic Linux console from a MIDlet menu. */
public final class NexusLinuxLauncher {
 private NexusLinuxLauncher(){}
 public static void open(MIDlet app,Displayable returnScreen) {
  if(app==null)throw new IllegalArgumentException("MIDlet");
  Display.getDisplay(app).setCurrent(new NexusTerminal(app,returnScreen));
 }
}