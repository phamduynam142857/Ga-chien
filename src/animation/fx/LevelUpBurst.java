package animation.fx;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;

/** Lên cấp: vòng sáng vàng nở ra quanh người chơi cùng các tia lấp lánh bay lên. Chỉ để hiển thị. */
public class LevelUpBurst extends Effect {

    private static final int SPARKS = 10;
    private final float cx, cy;

    public LevelUpBurst(float cx, float cy) {
        super(50);
        this.cx = cx;
        this.cy = cy;
    }

    @Override
    public void render(Graphics2D g) {
        float p = progress();
        float ease = 1f - (1f - p) * (1f - p);
        float r = 14f + 58f * ease;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, 1f - p)));
        g2.setColor(new Color(255, 225, 90));
        g2.setStroke(new BasicStroke(3.5f * (1f - p) + 1f));
        g2.drawOval(Math.round(cx - r), Math.round(cy - r), Math.round(2 * r), Math.round(2 * r));
        g2.setColor(new Color(255, 245, 190));
        for (int i = 0; i < SPARKS; i++) {
            double a = 2 * Math.PI * i / SPARKS + p * 1.2;
            float sx = cx + (float) Math.cos(a) * r * 0.85f;
            float sy = cy + (float) Math.sin(a) * r * 0.85f - p * 26f;
            int s = Math.max(1, Math.round(5f * (1f - p)));
            g2.drawLine(Math.round(sx) - s, Math.round(sy), Math.round(sx) + s, Math.round(sy));
            g2.drawLine(Math.round(sx), Math.round(sy) - s, Math.round(sx), Math.round(sy) + s);
        }
        g2.dispose();
    }
}
