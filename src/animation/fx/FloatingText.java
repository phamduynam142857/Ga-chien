package animation.fx;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

/** Chữ bay lên rồi mờ dần (số sát thương, "+10", "LEVEL UP!"). */
public class FloatingText extends Effect {

    private static final Font FONT = new Font("SansSerif", Font.BOLD, 14);

    private final String text;
    private final float x;
    private float y;
    private final Color color;

    public FloatingText(String text, float x, float y, Color color) {
        super(45);
        this.text = text;
        this.x = x;
        this.y = y;
        this.color = color;
    }

    @Override
    public void update() {
        super.update();
        y -= 0.6f;
    }

    @Override
    public void render(Graphics2D g) {
        Graphics2D g2 = (Graphics2D) g.create();
        float alpha = progress() < 0.6f ? 1f : Math.max(0f, 1f - (progress() - 0.6f) / 0.4f);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        g2.setFont(FONT);
        int w = g2.getFontMetrics().stringWidth(text);
        g2.setColor(Color.BLACK);
        g2.drawString(text, Math.round(x - w / 2f) + 1, Math.round(y) + 1);
        g2.setColor(color);
        g2.drawString(text, Math.round(x - w / 2f), Math.round(y));
        g2.dispose();
    }
}
