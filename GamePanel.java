//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by Fernflower decompiler)
//

package userinterface;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import javax.swing.JPanel;

public class GamePanel extends JPanel implements Runnable, KeyListener {
    private Thread thread;
    private boolean isRunning;
    private InputManager inputManager = new InputManager();

    public GamePanel() {
    }

    public void paint(Graphics g) {
        g.setColor(Color.blue);
        g.fillRect(0, 0, 1000, 600);
    }

    public void startGame() {
        if (this.thread == null) {
            this.isRunning = true;
            this.thread = new Thread(this);
            this.thread.start();
        }

    }

    public void run() {
        long FPS = 80L;
        long period = 1000000000L / FPS;
        int a = 1;

        for(long beginTime = System.nanoTime(); this.isRunning; beginTime = System.nanoTime()) {
            long deltaTime = System.nanoTime() - beginTime;
            long sleepTime = period - deltaTime;

            try {
                if (sleepTime > 0L) {
                    Thread.sleep(sleepTime / 1000000L);
                } else {
                    Thread.sleep(period / 2000000L);
                }
            } catch (InterruptedException var13) {
            }
        }

    }

    public void keyTyped(KeyEvent e) {
    }

    public void keyPressed(KeyEvent e) {
        this.inputManager.processKeyPressed(e.getKeyCode());
    }

    public void keyReleased(KeyEvent e) {
        this.inputManager.processKeyReleased(e.getKeyCode());
    }
}
