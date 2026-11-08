package gameobject;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

/**
 * TIẾNG GÁY THẦN SẤM: sóng âm lan từ tâm người chơi ra ngoài, tiêu diệt kẻ địch diện rộng.
 *  - Bán kính tăng đều tới MAX_RADIUS trong DURATION_FRAMES frame.
 *  - Mỗi kẻ địch bị vòng sóng quét tới chỉ nhận sát thương ĐÚNG MỘT LẦN (hitTargets).
 *  - Sát thương cố định DAMAGE; boss chịu BOSS_DAMAGE_RATIO và không bị đẩy lùi.
 *  - Xóa đạn của quái trong vùng sóng.
 *  - Việc áp sát thương lên quái do CollisionManager xử lý (qua affects() / markHit()).
 */
public class ThunderCrow extends SpecialSkill {

    public static final int COOLDOWN_FRAMES = 1200;      // 15 giây ở 80 FPS
    public static final int DURATION_FRAMES = 50;        // sóng lan trong khoảng 0,6 giây
    public static final float MAX_RADIUS = 700f;
    public static final int DAMAGE = 80;
    public static final float BOSS_DAMAGE_RATIO = 0.25f;
    public static final float KNOCKBACK_PIXELS = 30f;

    private float centerX, centerY;
    private float radius;
    private int elapsed;
    private final Set<GameObject> hitTargets = Collections.newSetFromMap(new IdentityHashMap<>());

    public ThunderCrow() {
        super("Tiếng Gáy Thần Sấm", COOLDOWN_FRAMES);
    }

    @Override
    protected void onActivate() {
        elapsed = 0;
        radius = 0;
        hitTargets.clear();
        followOwner();
    }

    @Override
    protected void onUpdate() {
        elapsed++;
        radius = MAX_RADIUS * elapsed / DURATION_FRAMES;
        followOwner();
        if (elapsed >= DURATION_FRAMES) finish();
    }

    private void followOwner() {
        if (owner != null) {
            centerX = owner.getCenterX();
            centerY = owner.getCenterY();
        }
    }

    /** true nếu sóng đang chạy, đã lan tới mục tiêu và mục tiêu chưa bị trúng. */
    public boolean affects(GameObject target) {
        return isActive() && !hitTargets.contains(target) && contains(target.getCenterX(), target.getCenterY());
    }

    /** true nếu điểm (px, py) nằm trong vòng sóng hiện tại. */
    public boolean contains(float px, float py) {
        float dx = px - centerX;
        float dy = py - centerY;
        return dx * dx + dy * dy <= radius * radius;
    }

    public void markHit(GameObject target) { hitTargets.add(target); }

    public float getRadius() { return radius; }

    @Override
    public float getCenterX() { return centerX; }

    @Override
    public float getCenterY() { return centerY; }

    @Override
    public Rectangle getBounds() {
        int r = (int) radius;
        return new Rectangle((int) centerX - r, (int) centerY - r, 2 * r, 2 * r);
    }

    /** Vẽ 3 vòng sóng đồng tâm mờ dần. TODO: thay bằng sprite/animation khi có ảnh. */
    @Override
    public void render(Graphics g) {
        if (!isActive()) return;
        if (drawSprite(g)) return;

        Graphics2D g2 = (Graphics2D) g.create();
        float fade = 1f - (float) elapsed / DURATION_FRAMES;

        g2.setComposite(AlphaComposite.SrcOver.derive(Math.max(0f, 0.12f * fade)));
        g2.setColor(new Color(255, 240, 120));
        g2.fillOval((int) (centerX - radius), (int) (centerY - radius), (int) (2 * radius), (int) (2 * radius));

        g2.setColor(new Color(255, 225, 60));
        float[] scales = {1f, 0.85f, 0.7f};
        float[] widths = {8f, 5f, 3f};
        for (int i = 0; i < scales.length; i++) {
            float r = radius * scales[i];
            g2.setComposite(AlphaComposite.SrcOver.derive(Math.max(0f, fade * (1f - 0.25f * i))));
            g2.setStroke(new BasicStroke(widths[i]));
            g2.drawOval((int) (centerX - r), (int) (centerY - r), (int) (2 * r), (int) (2 * r));
        }
        g2.dispose();
    }
}
