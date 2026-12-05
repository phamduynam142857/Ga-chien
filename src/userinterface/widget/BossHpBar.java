package userinterface.widget;

import animation.GameConfig;
import java.awt.Color;
import java.awt.Graphics2D;

/** Thanh máu boss dài ở giữa phía trên màn hình, kèm tên boss. */
public final class BossHpBar {

    private BossHpBar() { }

    public static void render(Graphics2D g, String name, float ratio) {
        int w = 380, x = (GameConfig.SCREEN_WIDTH - w) / 2, y = 60;
        Theme.panel(g, x - 8, y - 22, w + 16, 40);
        Theme.centered(g, name, GameConfig.SCREEN_WIDTH / 2, y - 6, Theme.TEXT, 13, true);
        Theme.bar(g, x, y, w, 12, ratio, new Color(220, 60, 60), new Color(60, 15, 15));
    }
}
