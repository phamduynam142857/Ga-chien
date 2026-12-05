package userinterface.widget;

import animation.GameConfig;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;

/** Tên wave phóng to ở giữa màn hình khoảng 1,5 giây (mờ vào, giữ, mờ ra), rồi chỉ còn nhãn nhỏ ở HUD. */
public class WaveTitleEffect {

    private static final int DURATION = 120;

    private int timer = DURATION;
    private String text = "";
    private boolean boss = false;

    public void start(String text, boolean boss) {
        this.text = text;
        this.boss = boss;
        this.timer = 0;
    }

    public void update() { if (timer < DURATION) timer++; }

    public boolean isActive() { return timer < DURATION; }

    public void render(Graphics2D g) {
        if (!isActive()) return;
        float alpha = timer < 15 ? timer / 15f : timer > DURATION - 30 ? (DURATION - timer) / 30f : 1f;
        float scale = 1f + 0.25f * (1f - Math.min(1f, timer / 20f));          // phóng nhẹ lúc xuất hiện
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, Math.min(1f, alpha))));
        Theme.outlined(g2, text, GameConfig.SCREEN_WIDTH / 2, 250, boss ? Theme.RED : Color.WHITE, Math.round(54 * scale));
        g2.dispose();
    }
}
