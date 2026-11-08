package gameobject.enemy;

import animation.GameConfig;
import gameobject.FirePattern;
import gameobject.Weapon;
import gameobject.WeaponType;
import gameobject.item.ItemFactory;
import gameobject.item.ItemType;

import java.awt.Color;
import java.awt.Graphics;

/**
 * LÍNH ƯNG: quái sát thủ trên không, nhanh nhưng máu mỏng (35 HP).
 * Quỹ đạo: các cung tròn/elip nối tiếp, bổ nhào từ góc trên màn hình, tâm cung tịnh tiến đều xuống dưới.
 * Tấn công: bắn loạt lông vũ tỏa quạt (FAN, 3 viên) mỗi 100 frame.
 */
public class Eagle extends Enemy {

    private float arcCenterX;
    private float arcCenterY;
    private float radiusX;
    private float radiusY;
    private float angle = 0.0f;
    private float angularSpeed = 0.045f;
    private int sweepDirection;        // +1: trái sang phải, -1: phải sang trái
    private float verticalDrift = 1.8f;

    public Eagle(float startX) {
        this(startX, -36);
    }

    /** Xuất phát từ góc trên trái thì lượn sang phải; từ góc trên phải thì lượn sang trái. */
    public Eagle(float startX, float startY) {
        this(startX, startY, 140.0f, 100.0f, startX < GameConfig.SCREEN_WIDTH / 2f ? 1 : -1);
    }

    public Eagle(float startX, float startY, float radiusX, float radiusY, int sweepDirection) {
        // width=50, height=36, speed=4 (hiện chưa dùng: quỹ đạo tính theo angularSpeed/verticalDrift),
        // hp=35, damage=20, exp=30, gold=18
        super(startX, startY, 50, 36, 4.0f, 35, 20, 30, 18);
        this.radiusX = radiusX;
        this.radiusY = radiusY;
        this.sweepDirection = (sweepDirection >= 0) ? 1 : -1;
        this.arcCenterX = (this.sweepDirection == 1) ? (startX + radiusX) : (startX - radiusX);
        this.arcCenterY = startY;
        this.dropTable = new ItemFactory.DropTable(60)
                .add(ItemType.STAR, 35)
                .add(ItemType.COIN, 40);

        Weapon gun = new Weapon(WeaponType.POPCORN, false);
        gun.setFirePattern(FirePattern.FAN);
        gun.setBulletCount(3);
        gun.setDamage(8);
        gun.setFireRate(100f);
        gun.setProjectileSpeed(5f);
        setWeapon(gun);
    }

    @Override
    protected void move() {
        angle += angularSpeed;

        if (sweepDirection == 1) {
            x = arcCenterX - radiusX * (float) Math.cos(angle);
        } else {
            x = arcCenterX + radiusX * (float) Math.cos(angle);
        }
        y = arcCenterY + radiusY * (float) Math.sin(angle);

        arcCenterY += verticalDrift;

        // Hết một cung thì nối sang cung kế tiếp theo chiều ngược lại
        if (angle >= Math.PI) {
            angle = 0.0f;
            sweepDirection = -sweepDirection;
            arcCenterX = (sweepDirection == 1) ? (x + radiusX) : (x - radiusX);
        }
    }

    /** Vị trí tính theo tâm cung nên phải dịch tâm cung mới đẩy lùi được. */
    @Override
    public void knockback(float pixels) {
        arcCenterY = Math.max(arcCenterY - pixels, -height / 2f);
    }

    @Override
    protected void drawPlaceholder(Graphics g) {
        g.setColor(new Color(139, 69, 19));
        g.fillOval((int) x, (int) y, width, height);
    }

    public float getRadiusX() { return radiusX; }
    public void setRadiusX(float radiusX) { this.radiusX = radiusX; }
    public float getRadiusY() { return radiusY; }
    public void setRadiusY(float radiusY) { this.radiusY = radiusY; }
    public float getAngle() { return angle; }
    public void setAngle(float angle) { this.angle = angle; }
    public float getAngularSpeed() { return angularSpeed; }
    public void setAngularSpeed(float angularSpeed) { this.angularSpeed = angularSpeed; }
    public int getSweepDirection() { return sweepDirection; }
    public void setSweepDirection(int sweepDirection) { this.sweepDirection = sweepDirection; }
}
