package animation.fx;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;

/** Vụ nổ: vòng tròn cam nở ra đến bán kính radius rồi mờ dần. Dùng tạm cho Trứng Nổ và Đạn Nổ cho tới khi có sprite. */
public class ExplosionEffect extends Effect {

    private final float cx, cy, radius;

    public ExplosionEffect(float cx, float cy, float radius) {
        super(18);
        this.cx = cx;
        this.cy = cy;
        this.radius = radius;
    }

    @Override
    public void render(Graphics2D g) {
        float p = progress();
        float r = radius * (0.25f + 0.75f * p);
        Graphics2D g2 = (Graphics2D) g.create();
        int d = Math.round(r * 2);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, 0.75f * (1f - p))));
        g2.setColor(new Color(255, 140, 30));
        g2.fillOval(Math.round(cx - r), Math.round(cy - r), d, d);
        float ri = r * (0.62f - 0.3f * p);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, 0.95f * (1f - p * p))));
        g2.setColor(new Color(255, 240, 150));
        g2.fillOval(Math.round(cx - ri), Math.round(cy - ri), Math.round(ri * 2), Math.round(ri * 2));
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, 1f - p)));
        g2.setColor(new Color(190, 60, 20));
        g2.setStroke(new BasicStroke(3.5f));
        g2.drawOval(Math.round(cx - r), Math.round(cy - r), d, d);
        g2.setColor(new Color(255, 235, 140));
        for (int i = 0; i < 8; i++) {                       // mảnh văng ra theo tám hướng
            double a = Math.PI / 4 * i + 0.4;
            float sx = cx + (float) Math.cos(a) * r * 1.15f, sy = cy + (float) Math.sin(a) * r * 1.15f;
            int s2 = Math.max(1, Math.round(4f * (1f - p)));
            g2.fillRect(Math.round(sx) - s2, Math.round(sy) - s2, s2 * 2, s2 * 2);
        }
        g2.dispose();
    }
}
