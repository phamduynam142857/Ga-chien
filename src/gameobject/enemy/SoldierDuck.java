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
 * VỊT LÍNH: quái cơ động.
 * Quỹ đạo: zigzag ngang, chạm mép thì đổi hướng và hạ thấp một nấc.
 * Tấn công: định kỳ (120 frame) bắn đạn nhắm vào người chơi.
 */
public class SoldierDuck extends Enemy {

    private int directionX;
    private float horizontalSpeed;

    public SoldierDuck(float x) {
        this(x, -45);
    }

    public SoldierDuck(float x, float y) {
        this(x, y, 1, 3.0f);
    }

    public SoldierDuck(float x, float y, int directionX, float horizontalSpeed) {
        // width=45, height=45, speed=1.8 (tốc độ hạ độ cao), hp=50, damage=15, exp=20, gold=12
        super(x, y, 45, 45, 1.8f, 50, 15, 20, 12);
        this.directionX = directionX;
        this.horizontalSpeed = horizontalSpeed;
        this.dropTable = new ItemFactory.DropTable(50)
                .add(ItemType.COIN, 40)
                .add(ItemType.PADDY, 20);

        Weapon gun = new Weapon(WeaponType.POPCORN, false);
        gun.setFirePattern(FirePattern.AIMED);
        gun.setDamage(8);
        gun.setFireRate(120f);
        gun.setProjectileSpeed(4f);
        setWeapon(gun);
    }

    @Override
    protected void move() {
        x += directionX * horizontalSpeed;
        y += speed * 0.6f;

        if (x <= 10) {
            x = 10;
            directionX = 1;
            y += 20;
        } else if (x + width >= GameConfig.SCREEN_WIDTH - 10) {
            x = GameConfig.SCREEN_WIDTH - 10 - width;
            directionX = -1;
            y += 20;
        }
    }

    @Override
    protected void drawPlaceholder(Graphics g) {
        g.setColor(new Color(255, 215, 0));
        g.fillOval((int) x, (int) y, width, height);
    }

    public int getDirectionX() { return directionX; }
    public void setDirectionX(int directionX) { this.directionX = directionX; }
    public float getHorizontalSpeed() { return horizontalSpeed; }
    public void setHorizontalSpeed(float horizontalSpeed) { this.horizontalSpeed = horizontalSpeed; }
}
