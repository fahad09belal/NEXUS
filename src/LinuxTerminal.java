import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Display;
import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;
import java.util.Date;

/**
 * NEXUS MicroShell: a small command interpreter hosted by Java ME.
 *
 * This is deliberately not described as a Linux kernel. CLDC/MIDP does not
 * expose process creation, mmap, block devices, or a Linux syscall interface.
 * Commands are implemented in Java and run inside the MIDlet sandbox.
 */
public final class LinuxTerminal extends Canvas {
    private final NEXUS owner;
    private final String[] history = new String[80];
    private int historyCount;
    private int scroll;
    private String input = "";
    private String status = "NEXUS MicroShell";
    private boolean closed;
    private int lastTapKey = -1;
    private long lastTapTime;
    private int tapIndex;

    private static final int BG = 0x06110C;
    private static final int GREEN = 0x9BE879;
    private static final int WHITE = 0xE8F2E7;
    private static final int MUTED = 0x8DA58F;

    public LinuxTerminal(NEXUS midlet) {
        owner = midlet;
        setFullScreenMode(true);
        add("NEXUS MicroShell v0.1");
        add("Java ME sandbox; commands are built in.");
        add("Type help for available commands.");
        add("");
    }

    private void add(String line) {
        if (historyCount < history.length) {
            history[historyCount++] = line;
        } else {
            int i;
            for (i = 1; i < history.length; i++) history[i - 1] = history[i];
            history[history.length - 1] = line;
        }
        scroll = 0;
    }

    private void println(String line) {
        add(line);
    }

    private void execute() {
        String command = input.trim();
        input = "";
        add("nexus:~$ " + command);
        if (command.length() == 0) return;

        if (command.equals("help")) {
            println("help       show commands");
            println("uname -a   show system identity");
            println("ls         list virtual directories");
            println("pwd        show current directory");
            println("whoami     show current user");
            println("date       show phone date/time");
            println("free       show MIDlet memory estimate");
            println("ps         show MIDlet task");
            println("cat /etc/os-release");
            println("echo TEXT  print text");
            println("clear      clear terminal");
            println("exit       return to NEXUS home");
        } else if (command.equals("uname") || command.equals("uname -a")) {
            println("NEXUS nexus-j2me 0.1 JavaME/CLDC-1.1");
            println("Hosted environment: Nokia Series 40 MIDP 2.0");
            println("This is not a native Linux kernel.");
        } else if (command.equals("pwd")) {
            println("/home/user");
        } else if (command.equals("whoami")) {
            println("user");
        } else if (command.equals("ls") || command.equals("ls -la")) {
            println("bin  dev  etc  home  proc  tmp");
            println("These are virtual shell paths, not phone files.");
        } else if (command.equals("date")) {
            println(new Date().toString());
        } else if (command.equals("free")) {
            println("Native memory statistics unavailable in CLDC.");
            println("Use the handset's Java application manager.");
        } else if (command.equals("ps")) {
            println("PID  NAME");
            println("1    NEXUS-MIDlet");
            println("No external processes can be launched.");
        } else if (command.equals("cat /etc/os-release")) {
            println("NAME=NEXUS MicroShell");
            println("ID=nexus-j2me");
            println("VERSION=0.1");
            println("PRETTY_NAME=NEXUS Java ME sandbox");
        } else if (command.equals("clear")) {
            historyCount = 0;
            scroll = 0;
        } else if (command.equals("exit")) {
            closeTerminal();
        } else if (command.equals("reboot")) {
            println("A MIDlet cannot reboot the handset.");
            println("Use exit to return to the phone menu.");
        } else if (command.startsWith("echo ")) {
            println(command.substring(5));
        } else if (command.equals("cd") || command.startsWith("cd ")) {
            println("Directory navigation is not implemented yet.");
        } else {
            println("sh: command not found: " + command);
            println("Type help for built-in commands.");
        }
    }

    private void closeTerminal() {
        if (closed) return;
        closed = true;
        Display.getDisplay(owner).setCurrent(owner.getHomeCanvas());
    }

    protected void paint(Graphics g) {
        int w = getWidth();
        int h = getHeight();
        int lineH = Font.getDefaultFont().getHeight() + 2;
        int visible = (h - 34) / lineH;
        int start = historyCount - visible - scroll;
        if (start < 0) start = 0;

        g.setColor(BG);
        g.fillRect(0, 0, w, h);
        g.setFont(Font.getDefaultFont());
        int y = 3;
        int i;
        for (i = start; i < historyCount && y < h - 30; i++) {
            String s = history[i];
            if (s == null) continue;
            if (s.startsWith("nexus:~$")) g.setColor(GREEN);
            else g.setColor(WHITE);
            g.drawString(s, 3, y, Graphics.TOP | Graphics.LEFT);
            y += lineH;
        }

        g.setColor(0x183222);
        g.fillRect(0, h - 27, w, 27);
        g.setColor(GREEN);
        String prompt = ">$ " + input;
        int max = w / (Font.getDefaultFont().charWidth('W') + 1);
        if (prompt.length() > max && max > 3)
            prompt = prompt.substring(prompt.length() - max);
        g.drawString(prompt, 3, h - 24, Graphics.TOP | Graphics.LEFT);
        g.setColor(MUTED);
        g.drawString("OK: run  #: exit  *: backspace",
                3, h - 11, Graphics.TOP | Graphics.LEFT);
    }

    protected void keyPressed(int keyCode) {
        if (keyCode == KEY_POUND || keyCode == -7) {
            closeTerminal();
            return;
        }
        if (keyCode == KEY_STAR) {
            if (input.length() > 0) input = input.substring(0, input.length() - 1);
            lastTapKey = -1;
            repaint();
            return;
        }
        int action = getGameAction(keyCode);
        if (action == UP) {
            if (scroll < historyCount) scroll++;
            repaint();
            return;
        }
        if (action == DOWN) {
            if (scroll > 0) scroll--;
            repaint();
            return;
        }
        if (action == FIRE || keyCode == -6 || keyCode == KEY_NUM5) {
            execute();
            repaint();
            return;
        }
        if (keyCode == -8) {
            if (input.length() > 0)
                input = input.substring(0, input.length() - 1);
            repaint();
            return;
        }
        if (keyCode >= KEY_NUM0 && keyCode <= KEY_NUM9) {
            int digit = keyCode - KEY_NUM0;
            String[] keys = { " ", ".,!?1", "abc2", "def3", "ghi4",
                              "jkl5", "mno6", "pqrs7", "tuv8", "wxyz9" };
            String group = keys[digit];
            long now = System.currentTimeMillis();
            if (digit == lastTapKey && now - lastTapTime < 1000
                    && input.length() > 0) {
                tapIndex = (tapIndex + 1) % group.length();
                input = input.substring(0, input.length() - 1)
                        + group.charAt(tapIndex);
            } else if (input.length() < 70) {
                tapIndex = 0;
                input += group.charAt(0);
            }
            lastTapKey = digit;
            lastTapTime = now;
            repaint();
            return;
        }
        lastTapKey = -1;
    }
}
