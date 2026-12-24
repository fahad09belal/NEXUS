import javax.microedition.midlet.MIDlet;
import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Display;
import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;
import java.util.Calendar;

/** NEXUS: adaptive retro-modern launcher shell for Nokia keypad phones. */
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
            "PHONE", "MESSAGES", "GALLERY", "MUSIC",
            "TOOLS", "SETTINGS", "ABOUT"
        };
        private int selected;
        private boolean info;
        private volatile boolean running;
        private Thread clockThread;
        private String time = "--:--";

        private static final int BG = 0x071522;
        private static final int PANEL = 0x10283A;
        private static final int CYAN = 0x36C5E8;
        private static final int WHITE = 0xEAF7FF;
        private static final int MUTED = 0x91A9B8;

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
        }

        protected void paint(Graphics g) {
            int w = getWidth();
            int h = getHeight();
            g.setColor(BG);
            g.fillRect(0, 0, w, h);
            drawHeader(g, w);
            if (info) drawInfo(g, w, h);
            else drawGrid(g, w, h);
            drawFooter(g, w, h);
        }

        private void drawHeader(Graphics g, int w) {
            g.setColor(PANEL);
            g.fillRect(0, 0, w, 20);
            g.setColor(CYAN);
            g.fillRect(0, 19, w, 1);
            g.setColor(WHITE);
            g.setFont(Font.getFont(Font.FACE_SYSTEM,
                    Font.STYLE_BOLD, Font.SIZE_SMALL));
            g.drawString("NEXUS", 5, 3, Graphics.TOP | Graphics.LEFT);
            g.setFont(Font.getFont(Font.FACE_SYSTEM,
                    Font.STYLE_PLAIN, Font.SIZE_SMALL));
            g.drawString(time, w - 5, 3, Graphics.TOP | Graphics.RIGHT);
        }

        private void drawGrid(Graphics g, int w, int h) {
            g.setColor(WHITE);
            g.setFont(Font.getFont(Font.FACE_SYSTEM,
                    Font.STYLE_BOLD, Font.SIZE_SMALL));
            g.drawString("APPLICATIONS", 5, 24,
                    Graphics.TOP | Graphics.LEFT);
            g.setColor(MUTED);
            g.setFont(Font.getFont(Font.FACE_SYSTEM,
                    Font.STYLE_PLAIN, Font.SIZE_SMALL));
            g.drawString("Choose an app", 5, 36,
                    Graphics.TOP | Graphics.LEFT);

            int cols = w >= 190 ? 3 : 2;
            int gap = 4;
            int left = 5;
            int top = 51;
            int usableBottom = h - 25;
            int rows = (labels.length + cols - 1) / cols;
            int cw = (w - left * 2 - gap * (cols - 1)) / cols;
            int ch = (usableBottom - top - gap * (rows - 1)) / rows;
            if (ch > 39) ch = 39;
            if (ch < 20) ch = 20;

            for (int i = 0; i < labels.length; i++) {
                int x = left + (i % cols) * (cw + gap);
                int y = top + (i / cols) * (ch + gap);
                g.setColor(i == selected ? CYAN : PANEL);
                g.fillRoundRect(x, y, cw, ch, 5, 5);
                g.setColor(i == selected ? BG : CYAN);
                int d = 8;
                g.fillArc(x + (cw - d) / 2, y + 3, d, d, 0, 360);
                g.setColor(i == selected ? BG : WHITE);
                g.setFont(Font.getFont(Font.FACE_SYSTEM,
                        Font.STYLE_BOLD, Font.SIZE_SMALL));
                g.drawString(labels[i], x + cw / 2,
                        y + (ch > 27 ? 17 : 12),
                        Graphics.TOP | Graphics.HCENTER);
            }
        }

        private void drawInfo(Graphics g, int w, int h) {
            g.setColor(CYAN);
            g.fillRoundRect(8, 35, w - 16, 32, 6, 6);
            g.setColor(BG);
            g.setFont(Font.getFont(Font.FACE_SYSTEM,
                    Font.STYLE_BOLD, Font.SIZE_SMALL));
            g.drawString(labels[selected], w / 2, 45,
                    Graphics.TOP | Graphics.HCENTER);
            g.setColor(WHITE);
            g.setFont(Font.getFont(Font.FACE_SYSTEM,
                    Font.STYLE_PLAIN, Font.SIZE_SMALL));
            g.drawString("NEXUS launcher", w / 2, 82,
                    Graphics.TOP | Graphics.HCENTER);
            g.setColor(MUTED);
            g.drawString("MIDP 2.0 / CLDC 1.1", w / 2, 99,
                    Graphics.TOP | Graphics.HCENTER);
            g.drawString(w + " x " + h, w / 2, 116,
                    Graphics.TOP | Graphics.HCENTER);
        }

        private void drawFooter(Graphics g, int w, int h) {
            g.setColor(PANEL);
            g.fillRect(0, h - 18, w, 18);
            g.setColor(CYAN);
            g.fillRect(0, h - 18, w, 1);
            g.setColor(WHITE);
            g.setFont(Font.getFont(Font.FACE_SYSTEM,
                    Font.STYLE_PLAIN, Font.SIZE_SMALL));
            g.drawString(info ? "BACK" : "OPEN", 5, h - 15,
                    Graphics.TOP | Graphics.LEFT);
            g.drawString(info ? "HOME" : "EXIT", w - 5, h - 15,
                    Graphics.TOP | Graphics.RIGHT);
        }

        protected void keyPressed(int keyCode) {
            int action = getGameAction(keyCode);

            if (keyCode == -7) {
                if (info) info = false;
                else app.exitApp();
                repaint();
                return;
            }
            if (keyCode == -6 || action == FIRE || keyCode == KEY_NUM5) {
                info = !info;
                repaint();
                return;
            }
            if (info) return;

            int cols = getWidth() >= 190 ? 3 : 2;
            if (action == LEFT && selected % cols > 0) selected--;
            else if (action == RIGHT && selected % cols < cols - 1
                    && selected + 1 < labels.length) selected++;
            else if (action == UP && selected >= cols) selected -= cols;
            else if (action == DOWN && selected + cols < labels.length)
                selected += cols;
            else if (keyCode >= KEY_NUM1 && keyCode <= KEY_NUM7)
                selected = keyCode - KEY_NUM1;

            repaint();
        }
    }
}
