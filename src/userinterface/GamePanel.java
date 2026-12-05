package userinterface;

import animation.GameConfig;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import javax.swing.JPanel;

/**
 * Bảng vẽ game: chạy vòng lặp 80 FPS, chuyển phím/chuột vào InputManager, vẽ bằng bộ đệm kép.
 * Vòng lặp: cập nhật -> vẽ vào bộ đệm -> yêu cầu hiển thị -> ngủ phần còn lại của 12,5 ms.
 * Panel chạy một Scene (GameManager).
 */
@SuppressWarnings("serial")
public class GamePanel extends JPanel implements Runnable {

    private final InputManager input = new InputManager();
    private final Scene scene;
    private final Object lock = new Object();
    private BufferedImage ready;
    private BufferedImage drawing;
    private Thread thread;
    private volatile boolean running = false;

    public GamePanel(Scene scene) {
        this.scene = scene;
        setPreferredSize(new Dimension(GameConfig.SCREEN_WIDTH, GameConfig.SCREEN_HEIGHT));
        setFocusable(true);
        setDoubleBuffered(false);
        ready = new BufferedImage(GameConfig.SCREEN_WIDTH, GameConfig.SCREEN_HEIGHT, BufferedImage.TYPE_INT_RGB);
        drawing = new BufferedImage(GameConfig.SCREEN_WIDTH, GameConfig.SCREEN_HEIGHT, BufferedImage.TYPE_INT_RGB);

        addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) { input.processKeyPressed(e.getKeyCode()); }
            @Override public void keyReleased(KeyEvent e) { input.processKeyReleased(e.getKeyCode()); }
        });
        MouseAdapter mouse = new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) { input.processMouseMoved(e.getX(), e.getY()); }
            @Override public void mouseDragged(MouseEvent e) { input.processMouseMoved(e.getX(), e.getY()); }
            @Override public void mousePressed(MouseEvent e) { input.processMousePressed(e.getX(), e.getY()); }
            @Override public void mouseReleased(MouseEvent e) { input.processMouseReleased(e.getX(), e.getY()); }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
        // Mất focus thì xóa phím đang giữ, nếu không nhân vật tự chạy khi quay lại
        addFocusListener(new FocusAdapter() {
            @Override public void focusLost(FocusEvent e) { input.clear(); scene.onFocusLost(); }
        });
    }

    public InputManager getInput() { return input; }

    public void startGame() {
        if (thread != null) return;
        running = true;
        thread = new Thread(this, "game-loop");
        thread.start();
        requestFocusInWindow();
    }

    public void stopGame() { running = false; }

    @Override
    public void run() {
        long next = System.nanoTime();
        long fpsStart = System.nanoTime();
        int fpsFrames = 0;
        while (running) {
            scene.update(input);
            input.endFrame();
            if (scene instanceof GameManager gm && gm.isQuitRequested()) { System.exit(0); }

            Graphics2D g = drawing.createGraphics();
            scene.render(g);
            g.dispose();
            synchronized (lock) {
                BufferedImage t = ready; ready = drawing; drawing = t;
            }
            repaint();

            fpsFrames++;
            long now = System.nanoTime();
            if (now - fpsStart >= 1_000_000_000L) {
                scene.setFps(fpsFrames * 1e9 / (now - fpsStart));
                fpsFrames = 0;
                fpsStart = now;
            }

            next += GameConfig.FRAME_NANOS;
            long sleep = next - System.nanoTime();
            if (sleep > 0) {
                try { Thread.sleep(sleep / 1_000_000L, (int) (sleep % 1_000_000L)); }
                catch (InterruptedException e) { return; }
            } else if (sleep < -5 * GameConfig.FRAME_NANOS) {
                next = System.nanoTime(); // trễ quá nhiều thì bỏ qua, không đuổi theo
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        synchronized (lock) {
            g.drawImage(ready, 0, 0, null);
        }
    }
}
