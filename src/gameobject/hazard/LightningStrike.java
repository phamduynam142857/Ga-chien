package gameobject.hazard;

import animation.GameConfig;
import gameobject.Player;
import gameobject.type.HazardEffect;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Random;

/** SÉT: cột dọc từ trên xuống rộng WIDTH px. Báo trước bằng vạch nhấp nháy, rồi đánh trong vài frame và gây sát thương MỘT lần. */
public class LightningStrike extends Hazard {

    public static final int WIDTH = 40;

    private final int damage;
    private boolean hasHit = false;
    private final int[] zigzag = new int[9];

    public LightningStrike(float centerX, int damage, int telegraphFrames, int activeFrames) {
        super(centerX - WIDTH / 2f, 0, WIDTH, GameConfig.SCREEN_HEIGHT, HazardEffect.DAMAGE, telegraphFrames, activeFrames);
        this.damage = damage;
        Random r = new Random((long) centerX * 31 + damage);
        for (int i = 0; i < zigzag.length; i++) zigzag[i] = r.nextInt(17) - 8;
    }

    @Override
    public int applyTo(Player p) {
        if (hasHit) return 0;
        hasHit = true;
        return damage;
    }

    @Override
    public boolean isOverlay() { return true; }

    public int getDamage() { return damage; }

    @Override
    protected void drawTelegraph(Graphics2D g, float progress) {
        float pulse = 0.35f + 0.4f * (float) Math.abs(Math.sin(getStateTimer() * (0.12 + 0.3 * progress)));
        int cx = Math.round(x + width / 2f);
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.10f + 0.18f * progress));
        g.setColor(new Color(255, 240, 120));
        g.fillRect(Math.round(x), 0, width, height);
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, pulse));
        g.setColor(new Color(255, 225, 90));
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1f, new float[]{12f, 9f}, 0f));
        g.drawLine(cx, 0, cx, height);
        g.setComposite(AlphaComposite.SrcOver);
        g.setColor(new Color(255, 225, 90));
        g.fillPolygon(new int[]{cx - 12, cx + 12, cx}, new int[]{8, 8, 30}, 3);
    }

    @Override
    protected void drawActive(Graphics2D g, float alpha) {
        float a = Math.max(0f, Math.min(1f, alpha));
        int cx = Math.round(x + width / 2f);
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.55f * a));
        g.setColor(new Color(255, 245, 160));
        g.fillRect(Math.round(x), 0, width, height);
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, a));
        int[] xs = new int[zigzag.length + 1], ys = new int[zigzag.length + 1];
        for (int i = 0; i <= zigzag.length; i++) {
            xs[i] = cx + (i < zigzag.length ? zigzag[i] : 0);
            ys[i] = Math.round(i * (height / (float) zigzag.length));
        }
        g.setStroke(new BasicStroke(9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(255, 230, 90));
        g.drawPolyline(xs, ys, xs.length);
        g.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(Color.WHITE);
        g.drawPolyline(xs, ys, xs.length);
    }
}
