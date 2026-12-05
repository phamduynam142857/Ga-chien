package gameobject.hazard;

import gameobject.Player;
import gameobject.type.HazardEffect;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;

/** VÙNG LÀM CHẬM (màn 2, Ao Sen): người chơi đứng trong vùng bị nhân tốc độ với hệ số (mặc định 0,6). */
public class SlowZone extends Hazard {

    private final float speedFactor;

    public SlowZone(float x, float y, int w, int h, float speedFactor, int telegraphFrames, int durationFrames) {
        super(x, y, w, h, HazardEffect.SLOW, telegraphFrames, durationFrames);
        this.speedFactor = speedFactor;
    }

    @Override
    public int applyTo(Player p) {
        p.setSpeedMultiplier(speedFactor);
        return 0;
    }

    public float getSpeedFactor() { return speedFactor; }

    @Override
    protected void drawTelegraph(Graphics2D g, float progress) {
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.25f + 0.5f * progress));
        g.setColor(new Color(130, 210, 255));
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{7f, 6f}, 0f));
        g.draw(new Ellipse2D.Float(x, y, width, height));
    }

    @Override
    protected void drawActive(Graphics2D g, float alpha) {
        float a = Math.max(0f, Math.min(1f, alpha));
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.38f * a));
        g.setColor(new Color(40, 120, 190));
        g.fill(new Ellipse2D.Float(x, y, width, height));
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.8f * a));
        g.setStroke(new BasicStroke(2f));
        g.setColor(new Color(170, 230, 255));
        g.draw(new Ellipse2D.Float(x, y, width, height));
        // gợn sóng lan ra từ giữa
        float t = (getStateTimer() % 60) / 60f;
        for (int i = 0; i < 2; i++) {
            float k = (t + i * 0.5f) % 1f;
            float w = width * (0.3f + 0.65f * k), h = height * (0.3f + 0.65f * k);
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.55f * a * (1f - k)));
            g.draw(new Ellipse2D.Float(x + (width - w) / 2f, y + (height - h) / 2f, w, h));
        }
    }
}
