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
 * GÀ ROBOT: quái cơ giới, tanker / pháo đài bay (120 HP, có thanh máu).
 * Quỹ đạo: bay xuống chốt tại độ cao targetY rồi tuần tra ngang qua lại.
 * Tấn công: bắn đạn kép (FAN, 2 viên) liên tục mỗi 90 frame.
 */
public class RobotChicken extends Enemy {

    private float targetY;
    private boolean reachedTargetY = false;
    private int patrolDirection = 1;

    public RobotChicken(float x) {
        this(x, -55);
    }

    public RobotChicken(float x, float y) {
        this(x, y, 80.0f);
    }

    public RobotChicken(float x, float y, float targetY) {
        // width=55, height=55, speed=1.5, hp=120, damage=25, exp=40, gold=25
        super(x, y, 55, 55, 1.5f, 120, 25, 40, 25);
        this.targetY = targetY;
        this.showHealthBar = true;
        this.dropTable = new ItemFactory.DropTable(100)
                .add(ItemType.COIN, 70)
                .add(ItemType.STRAW_SHIELD, 30)
                .add(ItemType.RED_WORM, 25);

        Weapon gun = new Weapon(WeaponType.POPCORN, false);
        gun.setFirePattern(FirePattern.FAN);
        gun.setBulletCount(2);
        gun.setDamage(10);
        gun.setFireRate(90f);
        gun.setProjectileSpeed(5f);
        setWeapon(gun);
    }

    @Override
    protected void move() {
        if (!reachedTargetY) {
            y += speed;
            if (y >= targetY) {
                y = targetY;
                reachedTargetY = true;
            }
        } else {
            x += patrolDirection * speed;
            if (x <= 20) {
                x = 20;
                patrolDirection = 1;
            } else if (x + width >= GameConfig.SCREEN_WIDTH - 20) {
                x = GameConfig.SCREEN_WIDTH - 20 - width;
                patrolDirection = -1;
            }
        }
    }

    /** Bị đẩy lùi thì bay lại về điểm chốt rồi tiếp tục tuần tra. */
    @Override
    public void knockback(float pixels) {
        super.knockback(pixels);
        reachedTargetY = false;
    }

    @Override
    protected void drawPlaceholder(Graphics g) {
        g.setColor(new Color(110, 115, 125));
        g.fillRoundRect((int) x, (int) y, width, height, 10, 10);
    }

    public float getTargetY() { return targetY; }
    public void setTargetY(float targetY) { this.targetY = targetY; }
    public boolean isReachedTargetY() { return reachedTargetY; }
    public int getPatrolDirection() { return patrolDirection; }
    public void setPatrolDirection(int patrolDirection) { this.patrolDirection = patrolDirection; }
}
