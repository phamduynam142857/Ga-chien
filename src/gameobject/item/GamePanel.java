package userinterface;

import gameobject.item.Coin;
import gameobject.item.Item;
import gameobject.item.ItemFactory;
import gameobject.item.Paddy;
import gameobject.Player;
import gameobject.item.RedWorm;
import gameobject.item.Star;
import gameobject.item.StrawShield;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;
import javax.swing.JPanel;

public class GamePanel extends JPanel implements Runnable, KeyListener {

    public static final int FPS = 80;

    // ===== PHẦN CÓ SẴN =====
    private Thread thread;
    private volatile boolean isRunning;
    private InputManager inputManager = new InputManager();

    // ===== PHẦN BỔ SUNG =====
    private List<Item> items = new CopyOnWriteArrayList<>();
    private Player player = new Player(480, 500);
    private volatile boolean paused = false;

    // --- chỉ để TEST item, xóa khi ghép với phần quái ---
    private Random random = new Random();
    private int spawnTimer = 0;

    public GamePanel() {
        setFocusable(true);
        addKeyListener(this);   // panel tự nghe phím của chính nó
    }

    // ===================== VẼ =====================
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Nền xanh như bản gốc
        g2.setColor(Color.blue);
        g2.fillRect(0, 0, GameFrame.SCREEN_WIDTH, GameFrame.SCREEN_HEIGHT);

        for (Item it : items) it.render(g2);
        player.render(g2);

        drawHUD(g2);

        if (paused) {
            g2.setColor(new Color(0, 0, 0, 150));
            g2.fillRect(0, 0, GameFrame.SCREEN_WIDTH, GameFrame.SCREEN_HEIGHT);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 48));
            g2.drawString("TAM DUNG", 380, 310);
        }
    }

    private void drawHUD(Graphics2D g2) {
        g2.setFont(new Font("Arial", Font.BOLD, 16));

        // Thanh máu
        g2.setColor(Color.WHITE);
        g2.drawString("HP: " + player.getHp() + "/" + player.getMaxHp(), 20, 25);
        g2.setColor(Color.DARK_GRAY);
        g2.fillRect(20, 32, 200, 12);
        g2.setColor(Color.GREEN);
        g2.fillRect(20, 32, (int) (200f * player.getHp() / player.getMaxHp()), 12);
        g2.setColor(Color.WHITE);
        g2.drawRect(20, 32, 200, 12);

        // Chỉ số
        g2.drawString("Vang: " + player.getGold(), 20, 68);
        g2.drawString("Cap dan: " + player.getWeaponLevel(), 20, 90);
        if (player.getShieldTimer() > 0) {
            g2.setColor(Color.CYAN);
            g2.drawString("Khien: " + seconds(player.getShieldTimer()) + "s", 20, 112);
        }
        if (player.getFireBoostTimer() > 0) {
            g2.setColor(Color.ORANGE);
            g2.drawString("Toc do ban x2: " + seconds(player.getFireBoostTimer()) + "s", 20, 134);
        }

        // Thông báo vừa nhặt gì
        if (player.getEventTimer() > 0) {
            g2.setColor(Color.YELLOW);
            g2.setFont(new Font("Arial", Font.BOLD, 22));
            g2.drawString(player.getLastEvent(), 400, 40);
        }

        // Hướng dẫn phím
        g2.setFont(new Font("Arial", Font.PLAIN, 13));
        g2.setColor(Color.WHITE);
        g2.drawString("WASD/Mui ten: di chuyen | 1-5: tha item (1 Xu, 2 Thoc, 3 Sau do, 4 Khien, 5 Sao)"
                + " | K: mat mau | P/Esc: tam dung", 20, GameFrame.SCREEN_HEIGHT - 15);
    }

    private String seconds(int frames) {
        return String.format("%.1f", frames / (double) FPS);
    }

    // ===================== LOGIC =====================
    public void startGame() {
        if (this.thread == null) {
            this.isRunning = true;
            this.thread = new Thread(this);
            this.thread.start();
        }
    }

    private void updateGame() {
        if (inputManager.consumePause()) paused = !paused;

        // Đọc các phím "bấm 1 lần" (đọc cả khi đang pause để không bị dồn lại)
        int spawn = inputManager.consumeSpawn();
        boolean damage = inputManager.consumeDamage();

        if (paused) return;

        if (spawn > 0) spawnItemAbovePlayer(spawn);
        if (damage) player.takeDamage(15);

        // Di chuyển người chơi
        int dx = (inputManager.isRight() ? 1 : 0) - (inputManager.isLeft() ? 1 : 0);
        int dy = (inputManager.isDown() ? 1 : 0) - (inputManager.isUp() ? 1 : 0);
        player.move(dx, dy);
        player.update();

        // Item rơi + kiểm tra nhặt
        for (Item it : items) {
            it.update();
            if (it.checkPlayerCollision(player)) {
                it.collect(player);
            }
        }
        items.removeIf(it -> !it.isAlive());

        // TEST: tự thả item ngẫu nhiên mỗi ~1.5 giây
        spawnTimer++;
        if (spawnTimer >= 120) {
            spawnTimer = 0;
            spawnItem(random.nextInt(5) + 1, 50 + random.nextInt(900), 0);
        }
    }

    /** Thả item ngay phía trên đầu người chơi để test nhanh. */
    private void spawnItemAbovePlayer(int type) {
        spawnItem(type, player.getCenterX(), player.getY() - 150);
    }

    private void spawnItem(int type, float x, float y) {
        switch (type) {
            case 1 -> items.add(new Coin(x, y));
            case 2 -> items.add(new Paddy(x, y));
            case 3 -> items.add(new RedWorm(x, y));
            case 4 -> items.add(new StrawShield(x, y));
            default -> items.add(new Star(x, y));
        }
    }

    /** Gọi khi một con quái chết: onEnemyKilled(enemy.getCenterX(), enemy.getCenterY()); */
    public void onEnemyKilled(float x, float y) {
        Item drop = ItemFactory.createRandom(x, y);
        if (drop != null) items.add(drop);
    }

    // ===================== VÒNG LẶP GAME =====================
    @Override
    public void run() {
        long period = 1000000000L / FPS;
        long beginTime = System.nanoTime();

        while (this.isRunning) {
            updateGame();
            repaint();

            long deltaTime = System.nanoTime() - beginTime;
            long sleepTime = period - deltaTime;

            try {
                if (sleepTime > 0L) {
                    Thread.sleep(sleepTime / 1000000L);
                } else {
                    Thread.sleep(period / 2000000L);
                }
            } catch (InterruptedException e) {
            }
            beginTime = System.nanoTime();
        }
    }

    // ===================== PHÍM (giữ như cũ) =====================
    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void keyPressed(KeyEvent e) {
        this.inputManager.processKeyPressed(e.getKeyCode());
    }

    @Override
    public void keyReleased(KeyEvent e) {
        this.inputManager.processKeyReleased(e.getKeyCode());
    }
}
