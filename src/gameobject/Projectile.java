package gameobject;

import animation.Animator;
import gameobject.type.ProjectileBehavior;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.HashSet;
import java.util.Set;

/**
 * Lớp ĐẠN. Bay theo hướng (dirX, dirY) đã chuẩn hóa với tốc độ speed (px/frame); ra khỏi màn hình thì tự hủy.
 * Sprite gốc quay sang PHẢI nên khi vẽ xoay theo góc bay (atan2), không cộng thêm 90 độ.
 * Kích thước lấy từ sprite. Đạn quái dùng sprite nhuộm đỏ (tạm).
 *
 * Xuyên: pierceLeft là số lần còn được đi xuyên qua; mỗi lần trúng gọi consumePierce(), trả true thì đạn bay tiếp.
 * Lệnh gọi lại va chạm (CollisionManager) do tầng manager làm ở bước sau.
 */
public class Projectile extends GameObject {

    private static final float HITBOX_RATIO = 0.75f;

    private final int damage;
    private float dirX, dirY;
    private final boolean isPlayerProjectile;

    private ProjectileBehavior behavior = ProjectileBehavior.NORMAL;
    private int pierceLeft = 0;
    private int blastRadius = 0;
    private float blastDamageRatio = 0f;
    private float turnRateRad = 0f;
    private boolean critical = false;
    private final Set<GameObject> hitTargets = new HashSet<>();

    /**
     * @param muzzleX, muzzleY điểm đầu nòng: đuôi đạn chạm đúng điểm này, thân đạn bay ra phía trước
     */
    public Projectile(float muzzleX, float muzzleY, int damage, float speed, float dirX, float dirY,
                      boolean isPlayerProjectile, String spriteId) {
        super(0, 0, 1, 1, speed);
        this.animator = isPlayerProjectile ? Animator.forSprite(spriteId) : Animator.forSpriteTintedRed(spriteId);
        this.width = Math.max(1, animator.getWidth());
        this.height = Math.max(1, animator.getHeight());
        this.damage = damage;
        this.dirX = dirX;
        this.dirY = dirY;
        this.isPlayerProjectile = isPlayerProjectile;
        float cx = muzzleX + dirX * (width / 2f);
        float cy = muzzleY + dirY * (width / 2f);
        this.x = cx - width / 2f;
        this.y = cy - height / 2f;
    }

    @Override
    public void update() {
        if (!isAlive) return;
        updateAnimation();
        x += dirX * speed;
        y += dirY * speed;
        if (isOutOfScreen()) destroy();
    }

    @Override
    public void render(Graphics g) {
        BufferedImage frame = animator == null ? null : animator.getCurrentFrame();
        Graphics2D g2 = (Graphics2D) g.create();
        if (frame != null) {
            g2.rotate(Math.atan2(dirY, dirX), getCenterX(), getCenterY());
            g2.drawImage(frame, Math.round(x), Math.round(y), null);
        } else {
            g2.setColor(isPlayerProjectile ? Color.YELLOW : Color.RED);
            g2.fillRect(Math.round(x), Math.round(y), width, height);
        }
        g2.dispose();
    }

    /** Vùng va chạm: hình chữ nhật của sprite sau khi xoay theo hướng bay, thu nhỏ còn 75%. */
    @Override
    public Rectangle getBounds() {
        double a = Math.atan2(dirY, dirX);
        double c = Math.abs(Math.cos(a)), s = Math.abs(Math.sin(a));
        double w = (width * c + height * s) * HITBOX_RATIO;
        double h = (width * s + height * c) * HITBOX_RATIO;
        return new Rectangle((int) Math.round(getCenterX() - w / 2), (int) Math.round(getCenterY() - h / 2),
                Math.max(1, (int) Math.round(w)), Math.max(1, (int) Math.round(h)));
    }

    /** Bẻ hướng dần về điểm (tx, ty), tối đa turnRate radian mỗi frame. Chỉ có tác dụng với đạn có turnRate > 0 (tên lửa). */
    public void steerToward(float tx, float ty) {
        if (turnRateRad <= 0f) return;
        double desired = Math.atan2(ty - getCenterY(), tx - getCenterX());
        double current = Math.atan2(dirY, dirX);
        double diff = desired - current;
        while (diff > Math.PI) diff -= 2 * Math.PI;
        while (diff < -Math.PI) diff += 2 * Math.PI;
        diff = Math.max(-turnRateRad, Math.min(turnRateRad, diff));
        dirX = (float) Math.cos(current + diff);
        dirY = (float) Math.sin(current + diff);
    }

    public boolean hasHit(GameObject t) { return hitTargets.contains(t); }

    public void registerHit(GameObject t) { hitTargets.add(t); }

    /** Gọi mỗi lần trúng một mục tiêu. Trả true nếu đạn còn xuyên được và bay tiếp, false nếu đạn phải bị hủy. */
    public boolean consumePierce() {
        if (pierceLeft > 0) {
            pierceLeft--;
            return true;
        }
        return false;
    }

    // ===== CẤU HÌNH (Weapon đặt sau khi tạo) =====

    public void setBehavior(ProjectileBehavior b) { this.behavior = b; }
    public void setPierceLeft(int n) { this.pierceLeft = Math.max(0, n); }
    public void setBlast(int radius, float damageRatio) { this.blastRadius = radius; this.blastDamageRatio = damageRatio; }
    public void setTurnRateRad(float rad) { this.turnRateRad = rad; }
    public void setCritical(boolean c) { this.critical = c; }

    public int getDamage() { return damage; }
    public boolean isPlayerProjectile() { return isPlayerProjectile; }
    public ProjectileBehavior getBehavior() { return behavior; }
    public int getBlastRadius() { return blastRadius; }
    public float getBlastDamageRatio() { return blastDamageRatio; }
    public boolean isCritical() { return critical; }
    public float getDirX() { return dirX; }
    public float getDirY() { return dirY; }
}
