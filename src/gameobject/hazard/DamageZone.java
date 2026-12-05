package gameobject.hazard;

import gameobject.Player;
import gameobject.type.HazardEffect;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;

/** VÙNG SÁT THƯƠNG (Thiên Ưng giai đoạn cuối): vùng đỏ, người chơi đứng trong đó bị mất máu cứ mỗi TICK_FRAMES frame. */
public class DamageZone extends Hazard {

    public static final int SIZE = 110;
    public static final int TICK_FRAMES = 20;

    private final int damage;
    private int tick = 0;

    public DamageZone(float x, float y, int damage, int telegraphFrames, int durationFrames) {
        super(x, y, SIZE, SIZE, HazardEffect.DAMAGE, telegraphFrames, durationFrames);
        this.damage = damage;
    }

    @Override
    public int applyTo(Player p) {
        if (tick > 0) return 0;
        tick = TICK_FRAMES;
        return damage;
    }

    @Override
    protected void onActiveTick() { if (tick > 0) tick--; }

    public int getDamage() { return damage; }

    @Override
    protected void drawTelegraph(Graphics2D g, float progress) {
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.12f + 0.2f * progress));
        g.setColor(new Color(255, 60, 50));
        g.fillRect(Math.round(x), Math.round(y), width, height);
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.4f + 0.45f * progress));
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1f, new float[]{9f, 7f}, 0f));
        g.drawRect(Math.round(x), Math.round(y), width, height);
    }

    @Override
    protected void drawActive(Graphics2D g, float alpha) {
        float a = Math.max(0f, Math.min(1f, alpha));
        float pulse = 0.78f + 0.22f * (float) Math.sin(getStateTimer() * 0.18);
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.42f * a * pulse));
        g.setColor(new Color(220, 30, 30));
        g.fillRect(Math.round(x), Math.round(y), width, height);
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.9f * a));
        g.setStroke(new BasicStroke(3f));
        g.setColor(new Color(255, 120, 100));
        g.drawRect(Math.round(x), Math.round(y), width, height);
        g.setStroke(new BasicStroke(2f));
        g.setColor(new Color(255, 190, 170));
        for (int i = -height; i < width; i += 22) {          // sọc chéo cảnh báo
            g.setClip(Math.round(x), Math.round(y), width, height);
            g.drawLine(Math.round(x) + i, Math.round(y) + height, Math.round(x) + i + height, Math.round(y));
        }
        g.setClip(null);
    }
}
