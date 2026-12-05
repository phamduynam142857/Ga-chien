package userinterface.widget;

import animation.GameConfig;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Dải cảnh báo boss: băng đỏ nhấp nháy phủ toàn chiều ngang, cao 80 px, nằm giữa màn hình (y từ 260 đến 340),
 * viền sọc chéo đen-vàng ở mép trên/dưới, chữ WARNING lớn và tên boss nhỏ bên dưới.
 */
public class BossWarningBanner {

    private static final int Y = 260, H = 80;

    private int timer = 0;
    private int duration = 0;
    private String bossName = "";

    public void start(String bossName, int frames) {
        this.bossName = bossName;
        this.duration = frames;
        this.timer = 0;
    }

    public void update() { if (timer < duration) timer++; }

    public boolean isActive() { return timer < duration; }

    public void render(Graphics2D g) {
        if (!isActive()) return;
        Graphics2D g2 = (Graphics2D) g.create();
        float pulse = 0.65f + 0.25f * (float) Math.sin(timer * 0.25);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, pulse));
        g2.setColor(new Color(200, 20, 20));
        g2.fillRect(0, Y, GameConfig.SCREEN_WIDTH, H);
        g2.setComposite(AlphaComposite.SrcOver);
        stripes(g2, Y - 8);
        stripes(g2, Y + H);
        Theme.outlined(g2, "WARNING", GameConfig.SCREEN_WIDTH / 2, Y + 44, new Color(255, 240, 120), 44);
        Theme.centered(g2, bossName, GameConfig.SCREEN_WIDTH / 2, Y + 68, Color.WHITE, 16, true);
        g2.dispose();
    }

    /** Dải sọc chéo đen-vàng cao 8 px, trôi chậm theo thời gian. */
    private void stripes(Graphics2D g, int y) {
        int offset = (timer / 2) % 24;
        g.setClip(0, y, GameConfig.SCREEN_WIDTH, 8);
        for (int x = -24 + offset; x < GameConfig.SCREEN_WIDTH + 24; x += 24) {
            g.setColor(new Color(250, 205, 40));
            g.fillPolygon(new int[]{x, x + 12, x + 20, x + 8}, new int[]{y + 8, y + 8, y, y}, 4);
            g.setColor(Color.BLACK);
            g.fillPolygon(new int[]{x + 12, x + 24, x + 32, x + 20}, new int[]{y + 8, y + 8, y, y}, 4);
        }
        g.setClip(null);
    }
}
