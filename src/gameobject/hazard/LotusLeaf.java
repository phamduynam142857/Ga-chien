package gameobject.hazard;

import gameobject.type.HazardEffect;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;

/** LÁ SEN (boss Vịt Đầu Đàn tạo ra): chặn đạn của người chơi trong lúc ACTIVE; đạn của quái bay xuyên qua. Có bản nhỏ cho captain. */
public class LotusLeaf extends Hazard {

    public static final int BIG_W = 92, BIG_H = 70, SMALL_W = 56, SMALL_H = 44;
    public static final int TELEGRAPH_FRAMES = 20;

    public LotusLeaf(float x, float y, boolean small, int lifeFrames) {
        super(x, y, small ? SMALL_W : BIG_W, small ? SMALL_H : BIG_H, HazardEffect.BLOCK_BULLETS, TELEGRAPH_FRAMES, lifeFrames);
    }

    @Override
    public boolean blocksBullets() { return isActive(); }

    @Override
    protected void drawTelegraph(Graphics2D g, float progress) {
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.25f + 0.45f * progress));
        g.setColor(new Color(110, 200, 120));
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{6f, 5f}, 0f));
        g.draw(new Ellipse2D.Float(x, y, width, height));
    }

    @Override
    protected void drawActive(Graphics2D g, float alpha) {
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, Math.min(1f, alpha)) * 0.95f));
        g.setColor(new Color(40, 120, 60));
        g.fill(new Ellipse2D.Float(x - 2, y - 2, width + 4, height + 4));
        g.setColor(new Color(70, 170, 85));
        g.fill(new Ellipse2D.Float(x, y, width, height));
        g.setColor(new Color(105, 200, 115));
        g.fill(new Ellipse2D.Float(x + width * 0.12f, y + height * 0.12f, width * 0.76f, height * 0.7f));
        // gân lá tỏa ra từ giữa
        g.setColor(new Color(40, 120, 60, 200));
        g.setStroke(new BasicStroke(1.5f));
        float cx = x + width / 2f, cy = y + height / 2f;
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4 + 0.3;
            g.drawLine(Math.round(cx), Math.round(cy), Math.round(cx + (float) Math.cos(a) * width * 0.46f), Math.round(cy + (float) Math.sin(a) * height * 0.46f));
        }
        // khía nước ở mép
        g.setColor(new Color(20, 70, 110, 220));
        g.fill(new Arc2D.Float(x + width * 0.55f, y + height * 0.35f, width * 0.5f, height * 0.5f, 150, 60, Arc2D.PIE));
    }
}
