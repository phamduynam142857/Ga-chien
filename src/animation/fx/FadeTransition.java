package animation.fx;

import animation.GameConfig;
import java.awt.Color;
import java.awt.Graphics2D;

/** Mờ dần: fadeIn = true thì từ đen sáng lên, ngược lại tối dần. Dùng khi đổi giao diện. */
public class FadeTransition extends Effect {

    private final boolean fadeIn;

    public FadeTransition(boolean fadeIn, int frames) {
        super(frames);
        this.fadeIn = fadeIn;
    }

    @Override
    public void render(Graphics2D g) {
        float p = progress();
        float alpha = fadeIn ? 1f - p : p;
        g.setColor(new Color(0, 0, 0, Math.round(255 * Math.max(0f, Math.min(1f, alpha)))));
        g.fillRect(0, 0, GameConfig.SCREEN_WIDTH, GameConfig.SCREEN_HEIGHT);
    }
}
