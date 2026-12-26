package nexus.arm;

import javax.microedition.lcdui.Form;
import javax.microedition.lcdui.TextField;
import javax.microedition.lcdui.StringItem;
import javax.microedition.lcdui.Command;
import javax.microedition.lcdui.CommandListener;
import javax.microedition.lcdui.Displayable;
import javax.microedition.lcdui.Display;
import javax.microedition.midlet.MIDlet;

/**
 * Diagnostic console for the NEXUS ARM/Linux runtime prototype.
 * It intentionally reports unavailable features instead of pretending to
 * provide a complete Linux shell or kernel.
 */
public final class NexusTerminal extends Form implements CommandListener {
 private final MIDlet app;
 private final Displayable home;
 private final TextField input;
 private final StringItem output;
 private final Command run=new Command("Run",Command.OK,1);
 private final Command back=new Command("Back",Command.BACK,2);

 public NexusTerminal(MIDlet owner) {
  this(owner,null);
 }

 public NexusTerminal(MIDlet owner,Displayable returnScreen) {
  super("NEXUS Linux console");
  if(owner==null) throw new IllegalArgumentException("MIDlet");
  app=owner;
  home=returnScreen;
  append(new StringItem(null,"ARM Linux runtime prototype\nGuest execution is not ready.\n"));
  output=new StringItem("Console","Available diagnostics: help, status, uname, exit\n");
  append(output);
  input=new TextField("Command","help",48,TextField.ANY);
  append(input);
  addCommand(run);
  addCommand(back);
  setCommandListener(this);
 }

 public void commandAction(Command c,Displayable d) {
  if(c==back) {
   if(home!=null) Display.getDisplay(app).setCurrent(home);
   return;
  }
  String cmd=input.getString().trim();
  String result;
  if("help".equals(cmd)) {
   result="help  show commands\nstatus  runtime readiness\nuname  show guest target\nexit  close console\n";
  } else if("status".equals(cmd)) {
   result="CPU: partial ARM-state interpreter\nRAM: bounded guest memory\nELF: ARM ET_EXEC loader prototype\nVFS: in-memory only\nSyscalls: exit/write subset\nUserspace: not executable yet\nKernel: not included\n";
  } else if("uname".equals(cmd)) {
   result="NEXUS guest target: ARM Linux EABI (prototype)\n";
  } else if("exit".equals(cmd)) {
   if(home!=null) Display.getDisplay(app).setCurrent(home);
   return;
  } else {
   result="Command unavailable. This diagnostic console is not a Linux shell.\n";
  }
  output.setText(output.getText()+"> "+cmd+"\n"+result);
  input.setString("");
 }
}
