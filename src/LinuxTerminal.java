import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;
import java.util.Calendar;

/**
 * NEXUS Linux environment prototype.
 *
 * This is a Java ME shell/front-end prototype, not a Linux kernel, ARM
 * emulator, or native process runner. Commands below are implemented by this
 * MIDlet and do not execute the Buildroot root filesystem.
 */
public final class LinuxTerminal extends Canvas {
    private final NEXUS app;
    private final StringBuffer input = new StringBuffer();
    private final String[] lines = new String[32];
    private int lineCount;
    private int scroll;
    private int lastKey = -1;
    private long lastKeyAt;
    private int multiTapIndex;

    private static final int BG = 0x07110C;
    private static final int GREEN = 0xA7F58A;
    private static final int TEXT = 0xE2F0E3;
    private static final int DIM = 0x79947D;

    private static final String[] MULTITAP = {
        " 0", ".,!?1", "abc2", "def3", "ghi4",
        "jkl5", "mno6", "pqrs7", "tuv8", "wxyz9"
    };

    LinuxTerminal(NEXUS owner) {
        app = owner;
        setFullScreenMode(true);
        println("NEXUS Linux environment");
        println("Java ME shell prototype / RM-635");
        println("ARM Linux runtime: NOT IMPLEMENTED");
        println("Type help for available commands.");
        println("");
    }

    private void println(String text) {
        if (lineCount < lines.length) {
            lines[lineCount++] = text;
        } else {
            for (int i = 1; i < lines.length; i++) lines[i - 1] = lines[i];
            lines[lines.length - 1] = text;
        }
        scroll = 0;
    }

    private void runCommand() {
        String command = input.toString().trim();
        input.setLength(0);
        lastKey = -1;
        if (command.length() == 0) {
            repaint();
            return;
        }
        println("root@nexus:~# " + command);
        String lower = command.toLowerCase();
        if (lower.equals("help")) {
            println("help  uname  pwd  ls  whoami");
            println("free  date  clear  exit");
            println("cat /etc/os-release  echo TEXT");
            println("This prototype does not run ELF binaries.");
        } else if (lower.equals("uname") || lower.equals("uname -a")) {
            println("NEXUS-J2ME 0.1.0 java-me shell");
            println("Target: Nokia 2690 / RM-635");
        } else if (lower.equals("pwd")) {
            println("/root");
        } else if (lower.equals("ls") || lower.equals("ls -la")) {
            println("bin  dev  etc  home  proc  root  tmp  usr");
            println("(virtual directory listing)");
        } else if (lower.equals("whoami")) {
            println("root (simulated shell identity)");
        } else if (lower.equals("free")) {
            println("Memory statistics unavailable.");
            println("CLDC does not expose system RAM metrics.");
        } else if (lower.equals("date")) {
            Calendar c = Calendar.getInstance();
            println(c.getTime().toString());
        } else if (lower.equals("clear")) {
            for (int i = 0; i < lines.length; i++) lines[i] = null;
            lineCount = 0;
        } else if (lower.equals("exit")) {
            app.showHome();
            return;
        } else if (lower.equals("cat /etc/os-release")) {
            println("NAME=NEXUS Linux (prototype)");
            println("ID=nexus");
            println("VERSION=0.1.0-dev");
            println("STATUS=Java ME shell; no kernel");
        } else if (lower.startsWith("echo ")) {
            println(command.substring(5));
        } else if (lower.equals("help")) {
            println("help  uname  pwd  ls  whoami  free  date");
        } else {
            println("sh: command not found: " + command);
            println("This command is not implemented.");
        }
        repaint();
    }

    protected void paint(Graphics g) {
        int w = getWidth();
        int h = getHeight();
        g.setColor(BG);
        g.fillRect(0, 0, w, h);
        g.setFont(Font.getFont(Font.FACE_MONOSPACE,
                Font.STYLE_PLAIN, Font.SIZE_SMALL));
        int lineH = g.getFont().getHeight() + 2;
        g.setColor(GREEN);
        g.drawString("NEXUS / LINUX", 3, 2, Graphics.TOP | Graphics.LEFT);
        g.setColor(DIM);
        g.drawString("J2ME prototype - not native Linux", 3, 2 + lineH,
                Graphics.TOP | Graphics.LEFT);

        int promptY = h - lineH * 3 - 2;
        int visible = (promptY - lineH * 2) / lineH;
        int start = lineCount - visible - scroll;
        if (start < 0) start = 0;
        int y = lineH * 2 + 2;
        g.setColor(TEXT);
        for (int i = start; i < lineCount && y < promptY; i++) {
            String value = lines[i];
            if (value != null) {
                if (value.length() > 38) value = value.substring(0, 38);
                g.drawString(value, 3, y, Graphics.TOP | Graphics.LEFT);
            }
            y += lineH;
        }
        g.setColor(GREEN);
        g.drawString("root@nexus:~#", 3, promptY, Graphics.TOP | Graphics.LEFT);
        String typed = input.toString();
        if (typed.length() > 20) typed = typed.substring(typed.length() - 20);
        g.setColor(TEXT);
        g.drawString(typed + "_", 3, promptY + lineH,
                Graphics.TOP | Graphics.LEFT);

        g.setColor(0x17251E);
        g.fillRect(0, h - 16, w, 16);
        g.setColor(TEXT);
        g.setFont(Font.getFont(Font.FACE_SYSTEM,
                Font.STYLE_PLAIN, Font.SIZE_SMALL));
        g.drawString("RUN", 4, h - 14, Graphics.TOP | Graphics.LEFT);
        g.drawString("EXIT", w - 4, h - 14, Graphics.TOP | Graphics.RIGHT);
    }

    protected void keyPressed(int keyCode) {
        int action = getGameAction(keyCode);
        if (keyCode == -7) {
            app.showHome();
            return;
        }
        if (keyCode == -6 || action == FIRE || keyCode == KEY_NUM5) {
            runCommand();
            return;
        }
        if (keyCode == KEY_STAR) {
            if (input.length() > 0) input.setLength(input.length() - 1);
            lastKey = -1;
            repaint();
            return;
        }
        if (action == UP) {
            if (scroll < lineCount) scroll++;
            repaint();
            return;
        }
        if (action == DOWN) {
            if (scroll > 0) scroll--;
            repaint();
            return;
        }
        if (keyCode >= KEY_NUM0 && keyCode <= KEY_NUM9) {
            int digit = keyCode - KEY_NUM0;
            String group = MULTITAP[digit];
            long now = System.currentTimeMillis();
            if (digit == lastKey && now - lastKeyAt < 1100
                    && input.length() > 0) {
                multiTapIndex = (multiTapIndex + 1) % group.length();
                input.setCharAt(input.length() - 1,
                        group.charAt(multiTapIndex));
            } else if (input.length() < 64) {
                multiTapIndex = 0;
                input.append(group.charAt(0));
            }
            lastKey = digit;
            lastKeyAt = now;
            repaint();
        } else {
            lastKey = -1;
        }
    }
}
