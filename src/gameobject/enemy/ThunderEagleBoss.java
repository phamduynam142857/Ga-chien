package gameobject.enemy;

import gameobject.FirePattern;

import java.awt.Color;

/**
 * TƯỚNG ƯNG SẤM (Boss 4).
 * Rất nhanh; bắn nhắm liên thanh (đạn nhanh) kèm loạt quạt 5 viên.
 * Nổi điên (còn 50% máu): đi nhanh hơn và bắn nhanh hơn.
 */
public class ThunderEagleBoss extends Boss {

    // ===== CHỈ SỐ (giá trị tạm) =====
    private static final int WIDTH = 130;
    private static final int HEIGHT = 100;
    private static final float SPEED = 2.8f;
    private static final float ARENA_Y = 40;
    private static final int HP = 1600;
    private static final int DAMAGE = 40;
    private static final int REWARD_EXP = 500;
    private static final int REWARD_GOLD = 250;

    public ThunderEagleBoss(float startX) {
        super(startX, WIDTH, HEIGHT, SPEED, HP, DAMAGE, REWARD_EXP, REWARD_GOLD, ARENA_Y);
        bodyColor = new Color(70, 70, 180);

        // Vũ khí chính: nhắm liên thanh, 30 frame/lần, đạn nhanh (6)
        setWeapon(createGun(FirePattern.AIMED, 1, 12, 30f, 6f));
        // Vũ khí phụ: quạt 5 viên, 100 frame/lần
        addWeapon(createGun(FirePattern.FAN, 5, 8, 100f, 4f), 0);
    }

    @Override
    protected void moveInArena() {
        patrolX(speed);
    }
}
