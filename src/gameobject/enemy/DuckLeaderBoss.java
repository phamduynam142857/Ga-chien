package gameobject.enemy;

import gameobject.FirePattern;

import java.awt.Color;

/**
 * VỊT ĐẦU ĐÀN (Boss 2).
 * Nhanh hơn Boss 1; bắn NHẮM vào người chơi liên tục, kèm thêm loạt quạt 3 viên thưa hơn.
 * Nổi điên (còn 50% máu): đi nhanh hơn và cả hai kiểu bắn đều nhanh hơn.
 */
public class DuckLeaderBoss extends Boss {

    // ===== CHỈ SỐ (giá trị tạm) =====
    private static final int WIDTH = 130;
    private static final int HEIGHT = 100;
    private static final float SPEED = 1.6f;
    private static final float ARENA_Y = 40;
    private static final int HP = 900;
    private static final int DAMAGE = 30;
    private static final int REWARD_EXP = 300;
    private static final int REWARD_GOLD = 150;

    public DuckLeaderBoss(float startX) {
        super(startX, WIDTH, HEIGHT, SPEED, HP, DAMAGE, REWARD_EXP, REWARD_GOLD, ARENA_Y);
        bodyColor = new Color(30, 100, 30);

        // Vũ khí chính: nhắm vào người chơi, 50 frame/lần
        setWeapon(createGun(FirePattern.AIMED, 1, 10, 50f, 5f));
        // Vũ khí phụ: quạt 3 viên, 120 frame/lần
        addWeapon(createGun(FirePattern.FAN, 3, 8, 120f, 4f), 0);
    }

    @Override
    protected void moveInArena() {
        patrolX(speed);
    }
}
