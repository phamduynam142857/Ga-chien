package userinterface;

import animation.GameConfig;
import gameobject.Player;
import gameobject.Projectile;
import gameobject.SpecialSkill;
import gameobject.WeaponInventory;
import gameobject.enemy.Enemy;
import gameobject.enemy.EnemyFactory;
import gameobject.enemy.EnemyType;
import gameobject.item.Item;
import gameobject.manager.CollisionManager;
import gameobject.manager.GameState;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * MÀN HÌNH CHƠI: chứa vòng lặp game (80 FPS) và vẽ mọi thứ.
 * Mỗi frame: đọc phím -> update mọi đối tượng -> CollisionManager -> dọn đối tượng chết -> repaint.
 *
 * Luồng game cập nhật còn luồng giao diện (EDT) vẽ, nên cả hai cùng khóa bằng `lock` khi chạm vào danh sách đối tượng.
 * TODO: thay spawnTestEnemies() bằng StageManager (đợt quái, boss); thêm màn hình Menu / Shop.
 */
public class GamePanel extends JPanel implements Runnable, KeyListener {

    private static final Font HUD_FONT = new Font("Arial", Font.BOLD, 14);
    private static final Font TITLE_FONT = new Font("Arial", Font.BOLD, 40);
    private static final int TEST_SPAWN_INTERVAL = 90;   // frame giữa 2 lần sinh quái thử

    private final InputManager inputManager = new InputManager();
    private final CollisionManager collisionManager = new CollisionManager();
    private final Object lock = new Object();
    private final Random random = new Random();

    private Thread thread;
    private volatile boolean isRunning;
    private GameState state = GameState.PLAYING;

    private WeaponInventory weaponInventory;
    private Player player;
    private final List<Enemy> enemies = new ArrayList<>();
    private final List<Projectile> projectiles = new ArrayList<>();
    private final List<Item> items = new ArrayList<>();
    private int frameCount = 0;

    public GamePanel() {
        setPreferredSize(new Dimension(GameConfig.SCREEN_WIDTH, GameConfig.SCREEN_HEIGHT));
        setBackground(new Color(30, 60, 110));
        setFocusable(true);
        addKeyListener(this);
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                inputManager.clear();
            }
        });
        resetGame();
    }

    // ===== KHỞI TẠO / VÒNG LẶP =====

    /** Bắt đầu (hoặc chơi lại) một màn: tạo Player mới với vũ khí đã chọn trong kho. */
    private void resetGame() {
        synchronized (lock) {
            weaponInventory = new WeaponInventory();
            player = new Player(GameConfig.SCREEN_WIDTH / 2f - 20, GameConfig.SCREEN_HEIGHT - 100, 40, 40, 4f);
            player.setWeapon(weaponInventory.createSelectedWeapon());
            enemies.clear();
            projectiles.clear();
            items.clear();
            frameCount = 0;
            state = GameState.PLAYING;
        }
    }

    public void startGame() {
        if (thread == null) {
            isRunning = true;
            thread = new Thread(this, "game-loop");
            thread.start();
            requestFocusInWindow();
        }
    }

    @Override
    public void run() {
        long nextFrame = System.nanoTime();
        while (isRunning) {
            synchronized (lock) {
                update();
            }
            repaint();

            nextFrame += GameConfig.FRAME_NANOS;
            long sleepNanos = nextFrame - System.nanoTime();
            if (sleepNanos > 0) {
                try {
                    Thread.sleep(sleepNanos / 1_000_000L, (int) (sleepNanos % 1_000_000L));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            } else if (sleepNanos < -5 * GameConfig.FRAME_NANOS) {
                nextFrame = System.nanoTime();   // trễ quá nhiều: bỏ qua, không đuổi bù
            }
        }
    }

    // ===== CẬP NHẬT =====

    private void update() {
        if (inputManager.consumePausePressed()) {
            if (state == GameState.PLAYING) state = GameState.PAUSED;
            else if (state == GameState.PAUSED) state = GameState.PLAYING;
        }

        if (state == GameState.GAME_OVER) {
            if (inputManager.consumeConfirmPressed()) resetGame();
            return;
        }
        if (state != GameState.PLAYING) {
            inputManager.consumeSkillPressed();   // bỏ phím bấm khi đang tạm dừng
            return;
        }

        frameCount++;

        player.setMovement(inputManager.getMoveX(), inputManager.getMoveY());
        if (inputManager.consumeSkillPressed()) player.useSpecialSkill();
        player.update();
        projectiles.addAll(player.pollProjectiles());

        spawnTestEnemies();
        for (Enemy e : enemies) {
            e.update();
            projectiles.addAll(e.pollProjectiles());
        }
        for (Projectile p : projectiles) p.update();
        for (Item item : items) item.update();

        collisionManager.checkAll(player, enemies, projectiles, items);

        enemies.removeIf(e -> !e.isAlive());
        projectiles.removeIf(p -> !p.isAlive());
        items.removeIf(i -> !i.isAlive());

        if (!player.isAlive()) state = GameState.GAME_OVER;
    }

    /** Sinh quái ngẫu nhiên để thử game. TODO: thay bằng StageManager. */
    private void spawnTestEnemies() {
        if (frameCount % TEST_SPAWN_INTERVAL != 0) return;
        EnemyType[] types = EnemyType.values();
        EnemyType type = types[random.nextInt(types.length)];
        float x = 20 + random.nextInt(GameConfig.SCREEN_WIDTH - 120);
        enemies.add(EnemyFactory.create(type, x, player));
    }

    // ===== VẼ =====

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        synchronized (lock) {
            for (Item item : items) item.render(g2);
            for (Enemy e : enemies) e.render(g2);
            for (Projectile p : projectiles) p.render(g2);
            player.render(g2);
            drawHud(g2);
            if (state == GameState.PAUSED) drawOverlay(g2, "TẠM DỪNG", "Nhấn P hoặc Esc để tiếp tục");
            if (state == GameState.GAME_OVER) {
                drawOverlay(g2, "GAME OVER", "Điểm: " + player.getScore() + "   |   Nhấn Enter để chơi lại");
            }
        }
    }

    private void drawHud(Graphics2D g) {
        g.setFont(HUD_FONT);
        g.setColor(Color.WHITE);
        g.drawString("HP " + player.getHp() + "/" + player.getMaxHp(), 10, 18);
        g.drawString("Lv " + player.getLevel() + "  EXP " + player.getExp() + "/" + player.getMaxExp(), 130, 18);
        g.drawString("Xu " + player.getGold(), 300, 18);
        g.drawString("Điểm " + player.getScore(), 380, 18);
        if (player.getWeapon() != null) {
            g.drawString(player.getWeapon().getName() + " Lv" + player.getWeapon().getLevel(), 500, 18);
        }

        // Thanh hồi chiêu kỹ năng đặc biệt
        SpecialSkill skill = player.getSpecialSkill();
        int barX = GameConfig.SCREEN_WIDTH - 230;
        int barW = 140;
        g.setColor(Color.DARK_GRAY);
        g.fillRect(barX, 6, barW, 12);
        g.setColor(skill.isReady() ? Color.YELLOW : Color.ORANGE);
        g.fillRect(barX, 6, (int) (barW * (1f - skill.getCooldownRatio())), 12);
        g.setColor(Color.WHITE);
        g.drawString(skill.isReady() ? "SPACE" : "...", barX + barW + 8, 18);
    }

    private void drawOverlay(Graphics2D g, String title, String subtitle) {
        g.setColor(new Color(0, 0, 0, 140));
        g.fillRect(0, 0, GameConfig.SCREEN_WIDTH, GameConfig.SCREEN_HEIGHT);
        g.setColor(Color.WHITE);
        g.setFont(TITLE_FONT);
        FontMetrics fm = g.getFontMetrics();
        g.drawString(title, (GameConfig.SCREEN_WIDTH - fm.stringWidth(title)) / 2, GameConfig.SCREEN_HEIGHT / 2 - 10);
        g.setFont(HUD_FONT);
        fm = g.getFontMetrics();
        g.drawString(subtitle, (GameConfig.SCREEN_WIDTH - fm.stringWidth(subtitle)) / 2, GameConfig.SCREEN_HEIGHT / 2 + 25);
    }

    // ===== BÀN PHÍM =====

    @Override
    public void keyTyped(KeyEvent e) { }

    @Override
    public void keyPressed(KeyEvent e) {
        inputManager.processKeyPressed(e.getKeyCode());
    }

    @Override
    public void keyReleased(KeyEvent e) {
        inputManager.processKeyReleased(e.getKeyCode());
    }
}
