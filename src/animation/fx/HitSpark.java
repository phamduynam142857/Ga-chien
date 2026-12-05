package animation.fx;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;

/** Tia lửa nhỏ khi đạn trúng quái. */
public class HitSpark extends Effect {

    private final float x, y;
    private final Color color;

    public HitSpark(float x, float y, Color color) {
        super(8);
        this.x = x;
        this.y = y;
        this.color = color;
    }

    @Override
    public void render(Graphics2D g) {
        float p = progress();
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, 1f - p)));
        g2.setColor(color);
        float len = 4 + 10 * p;
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4;
            int x1 = Math.round(x + (float) Math.cos(a) * len * 0.4f);
            int y1 = Math.round(y + (float) Math.sin(a) * len * 0.4f);
            int x2 = Math.round(x + (float) Math.cos(a) * len);
            int y2 = Math.round(y + (float) Math.sin(a) * len);
            g2.drawLine(x1, y1, x2, y2);
        }
        g2.dispose();
    }
}
