package gameobject;

import gameobject.enemy.Enemy;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Random;
import java.util.Set;

/**
 * QUẠ SẤM (phím R, mở sau khi thắng màn 2): một vòng sấm tỏa ra từ người chơi tới bán kính MAX_RADIUS trong DURATION frame.
 * Mọi quái nằm trong vòng bị trừ DAMAGE máu MỘT lần và bị đẩy lùi KNOCKBACK px (boss chỉ chịu BOSS_DAMAGE_RATIO của sát thương);
 * mọi đạn của quái nằm trong vòng bị xóa. Hồi COOLDOWN frame. Việc trừ máu, xóa đạn do CollisionManager làm; lớp này giữ trạng thái vòng.
 */
public class ThunderCrow extends SpecialSkill {

    public static final int COOLDOWN = 1200;
    public static final int DURATION = 50;
    public static final float MAX_RADIUS = 700f;
    public static final int DAMAGE = 80;
    public static final float BOSS_DAMAGE_RATIO = 0.25f;
    public static final float KNOCKBACK = 30f;

    private int activeTimer = 0;
    private float cx, cy;
    private final Set<Enemy> alreadyHit = Collections.newSetFromMap(new IdentityHashMap<>());
    private final Random random = new Random();

    public ThunderCrow() { super(COOLDOWN); }

    @Override
    public String getName() { return "Quạ Sấm"; }

    @Override
    public boolean isActive() { return activeTimer > 0; }

    @Override
    protected void onActivate(Player owner) {
        activeTimer = DURATION;
        cx = owner.getCenterX();
        cy = owner.getCenterY();
        alreadyHit.clear();
    }

    @Override
    protected void onUpdate() { if (activeTimer > 0) activeTimer--; }

    /** Bán kính vòng hiện tại (0 khi không tác dụng). */
    public float getRadius() { return isActive() ? MAX_RADIUS * (DURATION - activeTimer) / (float) DURATION : 0f; }

    public float getCenterX() { return cx; }
    public float getCenterY() { return cy; }

    /** Điểm (px, py) có nằm trong vòng không. */
    public boolean contains(float px, float py) {
        float r = getRadius();
        float dx = px - cx, dy = py - cy;
        return isActive() && dx * dx + dy * dy <= r * r;
    }

    /** Quái này có bị vòng chạm tới và chưa bị trúng lần nào không. */
    public boolean affects(Enemy e) {
        return isActive() && !alreadyHit.contains(e) && contains(e.getCenterX(), e.getCenterY());
    }

    public void markHit(Enemy e) { alreadyHit.add(e); }

    /** Sát thương lên quái này: boss chỉ chịu một phần. */
    public int damageFor(Enemy e) {
        return e.isBoss() ? Math.max(1, Math.round(DAMAGE * BOSS_DAMAGE_RATIO)) : DAMAGE;
    }

    @Override
    public void render(Graphics2D g) {
        if (!isActive()) return;
        float p = (DURATION - activeTimer) / (float) DURATION;
        float r = getRadius();
        Graphics2D g2 = (Graphics2D) g.create();
        float fade = 1f - p * p;
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.14f * fade));
        g2.setColor(new Color(150, 190, 255));
        g2.fill(new Ellipse2D.Float(cx - r, cy - r, 2 * r, 2 * r));
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.95f * fade));
        g2.setStroke(new BasicStroke(10f));
        g2.setColor(new Color(110, 150, 255));
        g2.draw(new Ellipse2D.Float(cx - r, cy - r, 2 * r, 2 * r));
        g2.setStroke(new BasicStroke(4f));
        g2.setColor(new Color(235, 245, 255));
        g2.draw(new Ellipse2D.Float(cx - r, cy - r, 2 * r, 2 * r));
        // tia sét ngắn quanh mép vòng
        g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(255, 245, 160));
        for (int i = 0; i < 18; i++) {
            double a = i * Math.PI / 9 + p * 2.0 + random.nextDouble() * 0.15;
            float len = 22 + random.nextInt(26);
            int x1 = Math.round(cx + (float) Math.cos(a) * (r - 6)), y1 = Math.round(cy + (float) Math.sin(a) * (r - 6));
            int x2 = Math.round(cx + (float) Math.cos(a + 0.05) * (r + len)), y2 = Math.round(cy + (float) Math.sin(a + 0.05) * (r + len));
            g2.drawLine(x1, y1, (x1 + x2) / 2 + random.nextInt(9) - 4, (y1 + y2) / 2 + random.nextInt(9) - 4);
            g2.drawLine((x1 + x2) / 2, (y1 + y2) / 2, x2, y2);
        }
        g2.dispose();
    }
}
