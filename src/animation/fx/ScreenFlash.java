package animation.fx;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;

/** Chớp sáng trắng toàn màn hình rồi mờ dần (khi boss đổi giai đoạn). */
public class ScreenFlash extends Effect {

    private static final float PEAK_ALPHA = 0.7f;

    public ScreenFlash(int frames) { super(frames); }

    @Override
    public void render(Graphics2D g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, PEAK_ALPHA * (1f - progress())));
        g2.setColor(Color.WHITE);
        g2.fillRect(-40, -40, animation.GameConfig.SCREEN_WIDTH + 80, animation.GameConfig.SCREEN_HEIGHT + 80);
        g2.dispose();
    }
}
