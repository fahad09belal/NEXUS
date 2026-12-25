import javax.microedition.midlet.MIDlet;
import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Display;
import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;
import java.util.Calendar;

/**
 * NEXUS: Android 15-inspired visual shell for Nokia keypad phones.
 * UI only: unavailable phone services are identified honestly, never simulated.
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
            "Phone", "Messages", "Gallery", "Music", "Tools", "Settings"
        };
        private int selected;
        private boolean locked = true;
        private boolean info;
        private volatile boolean running;
        private Thread clockThread;
        private String time = "--:--";
        private String date = "";

        private static final int BG = 0x071B12;
        private static final int DEEP = 0x0D2A1B;
        private static final int GREEN = 0x8FE36A;
        private static final int LIME = 0xC5F69B;
        private static final int WHITE = 0xF4F8EF;
        private static final int MUTED = 0xB3C5AE;
        private static final int TILE = 0x193B28;

        NexusCanvas(NEXUS owner) {
            app = owner;
            setFullScreenMode(true);
            updateTime();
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
                   months[c.get(Calendar.MONTH)] + " " +
                   c.get(Calendar.DAY_OF_MONTH);
        }

        protected void paint(Graphics g) {
            int w = getWidth();
            int h = getHeight();
            g.setColor(BG);
            g.fillRect(0, 0, w, h);
            drawWallpaper(g, w, h);
            if (locked) drawLockScreen(g, w, h);
            else if (info) drawModuleNotice(g, w, h);
            else drawHome(g, w, h);
            drawSoftkeys(g, w, h);
        }

        private void drawWallpaper(Graphics g, int w, int h) {
            g.setColor(DEEP);
            g.fillArc(w / 3, 12, w + 35, w + 35, 0, 360);
            g.setColor(0x174A28);
            g.fillArc(-w / 2, h / 5, w + 35, w + 35, 0, 360);
            g.setColor(0x286D31);
            g.fillArc(w / 5, h / 2, w + 40, w + 40, 0, 360);
            g.setColor(0x438D38);
            g.fillArc(-w / 3, h * 2 / 3, w + 45, w + 45, 0, 360);
            g.setColor(GREEN);
            g.fillArc(w / 3, h - 34, w, w / 2, 0, 360);
        }

        private void drawLockScreen(Graphics g, int w, int h) {
            g.setColor(WHITE);
            g.setFont(Font.getFont(Font.FACE_SYSTEM,
                    Font.STYLE_PLAIN, Font.SIZE_SMALL));
            g.drawString(date, 7, 7, Graphics.TOP | Graphics.LEFT);
            g.setColor(LIME);
            g.setFont(Font.getFont(Font.FACE_SYSTEM,
                    Font.STYLE_BOLD, Font.SIZE_LARGE));
            g.drawString(time, w / 2, h / 4, Graphics.TOP | Graphics.HCENTER);

            g.setColor(WHITE);
            g.setFont(Font.getFont(Font.FACE_SYSTEM,
                    Font.STYLE_PLAIN, Font.SIZE_SMALL));
            g.drawString("NEXUS", w / 2, h / 2 + 12,
                    Graphics.TOP | Graphics.HCENTER);

            int d = w < 150 ? 27 : 34;
            g.setColor(0x263C32);
            g.fillRoundRect((w - d) / 2, h * 2 / 3, d, d, d, d);
            g.setColor(LIME);
            g.drawArc((w - 12) / 2, h * 2 / 3 + 7, 12, 12, 35, 290);
            g.drawArc((w - 7) / 2, h * 2 / 3 + 10, 7, 7, 20, 320);
            g.fillArc((w - 3) / 2, h * 2 / 3 + 13, 3, 3, 0, 360);
        }

        private void drawHome(Graphics g, int w, int h) {
            g.setColor(WHITE);
            g.setFont(Font.getFont(Font.FACE_SYSTEM,
                    Font.STYLE_BOLD, Font.SIZE_LARGE));
            g.drawString(time, 7, 5, Graphics.TOP | Graphics.LEFT);
            g.setColor(MUTED);
            g.setFont(Font.getFont(Font.FACE_SYSTEM,
                    Font.STYLE_PLAIN, Font.SIZE_SMALL));
            g.drawString(date, 8, 22, Graphics.TOP | Graphics.LEFT);

            int cols = 3;
            int gap = 3;
            int left = 5;
            int top = 43;
            int cw = (w - left * 2 - gap * 2) / cols;
            int ch = (h - top - 24 - gap) / 2;
            if (ch > 43) ch = 43;

            for (int i = 0; i < labels.length; i++) {
                int x = left + (i % cols) * (cw + gap);
                int y = top + (i / cols) * (ch + gap);
                g.setColor(i == selected ? 0xA9E986 : TILE);
                g.fillRoundRect(x, y, cw, ch, 8, 8);
                g.setColor(i == selected ? BG : LIME);
                int cx = x + cw / 2;
                int cy = y + 11;
                drawAppGlyph(g, i, cx, cy);
                g.setFont(Font.getFont(Font.FACE_SYSTEM,
                        Font.STYLE_PLAIN, Font.SIZE_SMALL));
                g.drawString(labels[i], cx, y + ch - 14,
                        Graphics.TOP | Graphics.HCENTER);
            }
            g.setColor(WHITE);
            g.fillArc(w / 2 - 2, h - 22, 4, 4, 0, 360);
        }

        private void drawAppGlyph(Graphics g, int type, int x, int y) {
            if (type == 0) {
                g.drawArc(x - 5, y - 5, 10, 10, 45, 270);
                g.drawLine(x - 3, y + 3, x + 3, y - 3);
            } else if (type == 1) {
                g.drawRoundRect(x - 6, y - 5, 12, 9, 4, 4);
                g.drawLine(x - 2, y + 4, x - 4, y + 7);
            } else if (type == 2) {
                g.drawRoundRect(x - 6, y - 6, 12, 12, 3, 3);
                g.drawArc(x - 3, y - 3, 6, 6, 0, 360);
            } else if (type == 3) {
                g.drawArc(x - 4, y - 6, 8, 12, 270, 180);
                g.drawLine(x + 4, y - 6, x + 4, y + 4);
            } else if (type == 4) {
                g.drawArc(x - 6, y - 6, 12, 12, 0, 360);
                g.drawLine(x - 4, y, x + 4, y);
                g.drawLine(x, y - 4, x, y + 4);
            } else {
                g.drawArc(x - 6, y - 6, 12, 12, 0, 360);
                g.fillArc(x - 2, y - 2, 4, 4, 0, 360);
            }
        }

        private void drawModuleNotice(Graphics g, int w, int h) {
            g.setColor(LIME);
            g.setFont(Font.getFont(Font.FACE_SYSTEM,
                    Font.STYLE_BOLD, Font.SIZE_MEDIUM));
            g.drawString(labels[selected], w / 2, 38,
                    Graphics.TOP | Graphics.HCENTER);
            g.setColor(WHITE);
            g.setFont(Font.getFont(Font.FACE_SYSTEM,
                    Font.STYLE_PLAIN, Font.SIZE_SMALL));
            if (selected == 4) {
                g.drawString("ARM9 target profile", w / 2, 65,
                        Graphics.TOP | Graphics.HCENTER);
                g.drawString("ELF32 inspector ready", w / 2, 78,
                        Graphics.TOP | Graphics.HCENTER);
                g.setColor(MUTED);
                g.drawString("Native backend required", w / 2, 103,
                        Graphics.TOP | Graphics.HCENTER);
            } else {
                g.drawString("Module not available", w / 2, 65,
                        Graphics.TOP | Graphics.HCENTER);
                g.drawString("on this build yet.", w / 2, 78,
                        Graphics.TOP | Graphics.HCENTER);
                g.setColor(MUTED);
                g.drawString("No demo data is shown.", w / 2, 103,
                        Graphics.TOP | Graphics.HCENTER);
            }
        }

        private void drawSoftkeys(Graphics g, int w, int h) {
            g.setColor(0x17251E);
            g.fillRect(0, h - 17, w, 17);
            g.setColor(WHITE);
            g.setFont(Font.getFont(Font.FACE_SYSTEM,
                    Font.STYLE_PLAIN, Font.SIZE_SMALL));
            String left = locked ? "UNLOCK" : (info ? "BACK" : "OPEN");
            String right = locked ? "" : (info ? "HOME" : "EXIT");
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
                if (info) info = false;
                else app.exitApp();
                repaint();
                return;
            }
            if (keyCode == -6 || action == FIRE || keyCode == KEY_NUM5) {
                if (info) info = false;
                else info = true;
                repaint();
                return;
            }
            if (info) return;

            int cols = 3;
            if (action == LEFT && selected % cols > 0) selected--;
            else if (action == RIGHT && selected % cols < cols - 1
                    && selected + 1 < labels.length) selected++;
            else if (action == UP && selected >= cols) selected -= cols;
            else if (action == DOWN && selected + cols < labels.length)
                selected += cols;
            else if (keyCode >= KEY_NUM1 && keyCode <= KEY_NUM6)
                selected = keyCode - KEY_NUM1;
            repaint();
        }
    }
}
