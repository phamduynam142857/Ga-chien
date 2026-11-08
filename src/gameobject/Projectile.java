package gameobject;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

/**
 * ĐẠN (của người chơi hoặc của quái). Bay theo vector hướng đã chuẩn hóa (dirX, dirY) với tốc độ speed;
 * ra khỏi màn hình thì tự hủy. Hành vi đặc biệt (nổ, xuyên, tự dẫn) do ProjectileBehavior quy định,
 * và được CollisionManager xử lý khi va chạm.
 */
public class Projectile extends GameObject {

    private static final int BULLET_WIDTH = 8;
    private static final int BULLET_HEIGHT = 16;
    private static final float HOMING_TURN_RATE = 0.08f;   // mức bẻ hướng mỗi frame của đạn tự dẫn

    private final int damage;
    private float dirX, dirY;
    private final boolean isPlayerProjectile;
    private final ProjectileBehavior behavior;

    /** Các đối tượng đã trúng (cho đạn xuyên: mỗi mục tiêu chỉ trúng 1 lần). */
    private final Set<GameObject> hitTargets = Collections.newSetFromMap(new IdentityHashMap<>());

    public Projectile(float x, float y, int damage, float speed,
                      float dirX, float dirY, boolean isPlayerProjectile) {
        this(x, y, damage, speed, dirX, dirY, isPlayerProjectile, ProjectileBehavior.NORMAL);
    }

    public Projectile(float x, float y, int damage, float speed,
                      float dirX, float dirY, boolean isPlayerProjectile, ProjectileBehavior behavior) {
        // (x, y) là ĐẦU NÒNG vũ khí: đuôi đạn chạm đầu nòng, thân đạn bay ra phía trước theo hướng bắn
        super(x + dirX * (BULLET_HEIGHT / 2f) - BULLET_WIDTH / 2f,
              y + dirY * (BULLET_HEIGHT / 2f) - BULLET_HEIGHT / 2f,
              BULLET_WIDTH, BULLET_HEIGHT, speed);
        this.damage = damage;
        this.dirX = dirX;
        this.dirY = dirY;
        this.isPlayerProjectile = isPlayerProjectile;
        this.behavior = behavior;
    }

    @Override
    public void update() {
        if (!isAlive) return;
        x += dirX * speed;
        y += dirY * speed;
        updateAnimation();
        if (isOutOfScreen()) destroy();
    }

    /** Vẽ viên đạn xoay theo hướng bay. */
    @Override
    public void render(Graphics g) {
        if (!isAlive) return;
        Graphics2D g2 = (Graphics2D) g.create();
        // Hình gốc là chữ nhật đứng (hướng lên = -90°), nên xoay thêm 90° cho khớp hướng bay
        g2.rotate(Math.atan2(dirY, dirX) + Math.PI / 2, getCenterX(), getCenterY());
        if (!drawSprite(g2)) {
            g2.setColor(isPlayerProjectile ? Color.YELLOW : Color.RED);
            g2.fillRect((int) x, (int) y, width, height);
        }
        g2.dispose();
    }

    /** Bẻ hướng bay dần về điểm (targetX, targetY): dùng cho đạn HOMING. */
    public void steerToward(float targetX, float targetY) {
        float dx = targetX - getCenterX();
        float dy = targetY - getCenterY();
        float len = (float) Math.hypot(dx, dy);
        if (len == 0) return;
        dirX += (dx / len - dirX) * HOMING_TURN_RATE;
        dirY += (dy / len - dirY) * HOMING_TURN_RATE;
        float norm = (float) Math.hypot(dirX, dirY);
        if (norm > 0) {
            dirX /= norm;
            dirY /= norm;
        }
    }

    public boolean hasHit(GameObject target) { return hitTargets.contains(target); }
    public void registerHit(GameObject target) { hitTargets.add(target); }

    public int getDamage() { return damage; }
    public boolean isPlayerProjectile() { return isPlayerProjectile; }
    public ProjectileBehavior getBehavior() { return behavior; }
}
