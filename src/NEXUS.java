import javax.microedition.midlet.MIDlet;
import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Display;
import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;
import javax.microedition.rms.RecordStore;
import java.util.Calendar;

/**
 * NEXUS Vision: Android 15-inspired Java ME launcher shell.
 * Target: CLDC 1.1 / MIDP 2.0, including 128x160 Nokia 2690.
 * Phone services are never simulated: unsupported modules say so clearly.
 */
public final class NEXUS extends MIDlet {
    private NexusCanvas canvas;

    public void startApp() {
        if (canvas == null) canvas = new NexusCanvas(this);
        Display.getDisplay(this).setCurrent(canvas);
        canvas.startClock();
    }

    public void pauseApp() {
        if (canvas != null) canvas.stopClock();
    }

    public void destroyApp(boolean unconditional) {
        if (canvas != null) canvas.stopClock();
    }

    void exitApp() {
        destroyApp(false);
        notifyDestroyed();
    }

    private static final class NexusCanvas extends Canvas implements Runnable {
        private final NEXUS app;
        private final String[] labels = {
            "Phone", "Messages", "Contacts", "Gallery", "Music", "Tools",
            "Calendar", "Settings"
        };
        private int selected;
        private int page;
        private boolean locked = true;
        private boolean settings;
        private boolean lightTheme;
        private boolean running;
        private Thread clockThread;
        private String time = "--:--";
        private String date = "";

        private int bg, surface, tile, primary, accent, text, muted, status;

        NexusCanvas(NEXUS owner) {
            app = owner;
            setFullScreenMode(true);
            loadSettings();
            applyTheme();
            updateTime();
        }

        private void loadSettings() {
            try {
                RecordStore rs = RecordStore.openRecordStore("nexus-settings", true);
                if (rs.getNumRecords() > 0) {
                    byte[] data = rs.getRecord(1);
                    lightTheme = data != null && data.length > 0 && data[0] == 1;
                }
                rs.closeRecordStore();
            } catch (Exception e) { lightTheme = false; }
        }

        private void saveSettings() {
            try {
                RecordStore rs = RecordStore.openRecordStore("nexus-settings", true);
                byte[] data = new byte[] { (byte)(lightTheme ? 1 : 0) };
                if (rs.getNumRecords() > 0) rs.setRecord(1, data, 0, data.length);
                else rs.addRecord(data, 0, data.length);
                rs.closeRecordStore();
            } catch (Exception e) { }
        }

        private void applyTheme() {
            if (lightTheme) {
                bg = 0xF4F1FA; surface = 0xE9E2F2; tile = 0xE3D9F0;
                primary = 0x6750A4; accent = 0x7D63B8;
                text = 0x1D1A24; muted = 0x625B71; status = 0xE9E2F2;
            } else {
                bg = 0x14121A; surface = 0x211F28; tile = 0x302B3B;
                primary = 0xD0BCFF; accent = 0xB69DF8;
                text = 0xF1ECF7; muted = 0xC9C1D5; status = 0x211F28;
            }
        }

        void startClock() {
            if (running) return;
            running = true;
            clockThread = new Thread(this);
            clockThread.start();
        }

        void stopClock() {
            running = false;
            if (clockThread != null) clockThread.interrupt();
            clockThread = null;
        }

        public void run() {
            while (running) {
                updateTime();
                repaint();
                try { Thread.sleep(15000); }
                catch (InterruptedException e) { }
            }
        }

        private void updateTime() {
            Calendar c = Calendar.getInstance();
            int h = c.get(Calendar.HOUR_OF_DAY);
            int m = c.get(Calendar.MINUTE);
            time = (h < 10 ? "0" : "") + h + ":" +
                   (m < 10 ? "0" : "") + m;
            String[] days = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
            String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
                               "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
            date = days[c.get(Calendar.DAY_OF_WEEK) - 1] + ", " +
                   months[c.get(Calendar.MONTH)] + " " + c.get(Calendar.DAY_OF_MONTH);
        }

        protected void paint(Graphics g) {
            int w = getWidth(), h = getHeight();
            g.setColor(bg);
            g.fillRect(0, 0, w, h);
            drawWallpaper(g, w, h);
            if (locked) drawLockScreen(g, w, h);
            else if (settings) drawSettings(g, w, h);
            else if (page == 1) drawModuleNotice(g, w, h);
            else drawHome(g, w, h);
            drawSoftkeys(g, w, h);
        }

        private void drawWallpaper(Graphics g, int w, int h) {
            g.setColor(surface);
            g.fillArc(w / 2, -w / 3, w, w, 0, 360);
            g.setColor(tile);
            g.fillArc(-w / 2, h / 2, w + 24, w + 24, 0, 360);
        }

        private void drawStatusBar(Graphics g, int w) {
            g.setColor(status);
            g.fillRect(0, 0, w, 11);
            g.setColor(text);
            g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_BOLD, Font.SIZE_SMALL));
            g.drawString(time, 4, 0, Graphics.TOP | Graphics.LEFT);
            g.setColor(muted);
            g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_SMALL));
            g.drawString("NEXUS", w - 4, 0, Graphics.TOP | Graphics.RIGHT);
        }

        private void drawLockScreen(Graphics g, int w, int h) {
            drawStatusBar(g, w);
            g.setColor(text);
            g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_SMALL));
            g.drawString(date, w / 2, h / 4, Graphics.TOP | Graphics.HCENTER);
            g.setColor(primary);
            g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_BOLD, Font.SIZE_LARGE));
            g.drawString(time, w / 2, h / 3, Graphics.TOP | Graphics.HCENTER);
            g.setColor(text);
            g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
            g.drawString("NEXUS", w / 2, h / 2 + 8, Graphics.TOP | Graphics.HCENTER);
            g.setColor(accent);
            g.fillRoundRect(w / 2 - 19, h * 2 / 3, 38, 22, 12, 12);
            g.setColor(bg);
            g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_BOLD, Font.SIZE_SMALL));
            g.drawString("OPEN", w / 2, h * 2 / 3 + 5, Graphics.TOP | Graphics.HCENTER);
        }

        private void drawHome(Graphics g, int w, int h) {
            drawStatusBar(g, w);
            g.setColor(text);
            g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
            g.drawString("Good day", 7, 17, Graphics.TOP | Graphics.LEFT);
            g.setColor(muted);
            g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_SMALL));
            g.drawString(date, 7, 32, Graphics.TOP | Graphics.LEFT);

            int cols = 3, gap = 3, left = 5, top = 45;
            int cw = (w - left * 2 - gap * (cols - 1)) / cols;
            int ch = (h - top - 23 - gap * 2) / 3;
            if (ch > 30) ch = 30;
            for (int i = 0; i < labels.length; i++) {
                int x = left + (i % cols) * (cw + gap);
                int y = top + (i / cols) * (ch + gap);
                g.setColor(i == selected ? primary : tile);
                g.fillRoundRect(x, y, cw, ch, 9, 9);
                g.setColor(i == selected ? bg : accent);
                drawAppGlyph(g, i, x + cw / 2, y + 11);
                g.setColor(i == selected ? bg : text);
                g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_SMALL));
                g.drawString(labels[i], x + cw / 2, y + ch - 12,
                             Graphics.TOP | Graphics.HCENTER);
            }
        }

        private void drawAppGlyph(Graphics g, int type, int x, int y) {
            if (type == 0) {
                g.drawArc(x - 5, y - 5, 10, 10, 45, 270);
                g.drawLine(x - 3, y + 3, x + 3, y - 3);
            } else if (type == 1) {
                g.drawRoundRect(x - 6, y - 5, 12, 9, 4, 4);
                g.drawLine(x - 2, y + 4, x - 4, y + 7);
            } else if (type == 2) {
                g.drawArc(x - 5, y - 5, 10, 10, 0, 360);
                g.fillArc(x - 1, y - 1, 2, 2, 0, 360);
            } else if (type == 3) {
                g.drawRoundRect(x - 6, y - 5, 12, 10, 3, 3);
                g.drawLine(x - 4, y + 2, x + 4, y + 2);
            } else if (type == 4) {
                g.drawArc(x - 4, y - 6, 8, 12, 270, 180);
                g.drawLine(x + 4, y - 6, x + 4, y + 4);
            } else if (type == 5) {
                g.drawArc(x - 6, y - 6, 12, 12, 0, 360);
                g.drawLine(x - 4, y, x + 4, y);
                g.drawLine(x, y - 4, x, y + 4);
            } else if (type == 6) {
                g.drawRoundRect(x - 6, y - 6, 12, 12, 2, 2);
                g.drawLine(x - 3, y - 2, x + 3, y - 2);
                g.drawLine(x - 3, y + 1, x + 3, y + 1);
            } else {
                g.drawArc(x - 6, y - 6, 12, 12, 0, 360);
                g.fillArc(x - 2, y - 2, 4, 4, 0, 360);
            }
        }

        private void drawSettings(Graphics g, int w, int h) {
            drawStatusBar(g, w);
            g.setColor(text);
            g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
            g.drawString("Settings", 7, 19, Graphics.TOP | Graphics.LEFT);
            g.setColor(tile);
            g.fillRoundRect(6, 44, w - 12, 37, 8, 8);
            g.setColor(text);
            g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_SMALL));
            g.drawString("Appearance", 12, 49, Graphics.TOP | Graphics.LEFT);
            g.setColor(primary);
            g.drawString(lightTheme ? "Light theme  [ON]" : "Dark theme  [ON]",
                         12, 64, Graphics.TOP | Graphics.LEFT);
            g.setColor(tile);
            g.fillRoundRect(6, 88, w - 12, 37, 8, 8);
            g.setColor(text);
            g.drawString("About NEXUS", 12, 94, Graphics.TOP | Graphics.LEFT);
            g.setColor(muted);
            g.drawString("Java ME • MIDP 2.0", 12, 109, Graphics.TOP | Graphics.LEFT);
            g.drawString("Select Appearance to switch theme.", 7, 135,
                         Graphics.TOP | Graphics.LEFT);
        }

        private void drawModuleNotice(Graphics g, int w, int h) {
            drawStatusBar(g, w);
            g.setColor(primary);
            g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
            g.drawString(labels[selected], w / 2, 35, Graphics.TOP | Graphics.HCENTER);
            g.setColor(text);
            g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_SMALL));
            g.drawString("Service unavailable", w / 2, 61, Graphics.TOP | Graphics.HCENTER);
            g.drawString("in this Java ME build.", w / 2, 74, Graphics.TOP | Graphics.HCENTER);
            g.setColor(muted);
            g.drawString("No sample data is fabricated.", w / 2, 99,
                         Graphics.TOP | Graphics.HCENTER);
        }

        private void drawSoftkeys(Graphics g, int w, int h) {
            g.setColor(status);
            g.fillRect(0, h - 17, w, 17);
            g.setColor(text);
            g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_SMALL));
            String left = locked ? "OPEN" : (settings || page == 1 ? "BACK" : "SELECT");
            String right = locked ? "" : (settings || page == 1 ? "HOME" : "EXIT");
            g.drawString(left, 5, h - 14, Graphics.TOP | Graphics.LEFT);
            g.drawString(right, w - 5, h - 14, Graphics.TOP | Graphics.RIGHT);
        }

        protected void keyPressed(int keyCode) {
            int action = getGameAction(keyCode);
            if (locked) {
                if (keyCode == -6 || action == FIRE || keyCode == KEY_NUM5) {
                    locked = false;
                    repaint();
                }
                return;
            }
            if (keyCode == -7) {
                if (settings || page == 1) { settings = false; page = 0; }
                else app.exitApp();
                repaint();
                return;
            }
            if (keyCode == -6 || action == FIRE || keyCode == KEY_NUM5) {
                if (settings) {
                    if (selected == 0 || selected == 7) {
                        lightTheme = !lightTheme;
                        saveSettings();
                        applyTheme();
                    }
                } else if (page == 1) {
                    page = 0;
                } else if (selected == 7) {
                    settings = true;
                } else {
                    page = 1;
                }
                repaint();
                return;
            }
            if (settings) {
                if (action == UP || action == DOWN) selected = selected == 7 ? 0 : 7;
                repaint();
                return;
            }
            if (page == 1) return;
            int cols = 3;
            if (action == LEFT && selected % cols > 0) selected--;
            else if (action == RIGHT && selected % cols < cols - 1
                    && selected + 1 < labels.length) selected++;
            else if (action == UP && selected >= cols) selected -= cols;
            else if (action == DOWN && selected + cols < labels.length) selected += cols;
            else if (keyCode >= KEY_NUM1 && keyCode <= KEY_NUM8)
                selected = keyCode - KEY_NUM1;
            repaint();
        }
    }
}
