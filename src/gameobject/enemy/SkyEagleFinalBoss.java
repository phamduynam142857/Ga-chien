package gameobject.enemy;

import gameobject.FirePattern;

import java.awt.Color;

/**
 * THIÊN ƯNG (Final Boss, khó nhất).
 * Nhiều máu nhất, to nhất; dùng cả 3 kiểu bắn cùng lúc: vòng tròn 16 viên, quạt 5 viên và nhắm vào người chơi.
 * Vừa đi ngang vừa nhấp nhô. Nổi điên (còn 50% máu): đi nhanh hơn, bắn nhanh hơn và vòng đạn lên 20 viên.
 */
public class SkyEagleFinalBoss extends Boss {

    // ===== CHỈ SỐ (giá trị tạm) =====
    private static final int WIDTH = 170;
    private static final int HEIGHT = 130;
    private static final float SPEED = 2.4f;
    private static final float ARENA_Y = 50;
    private static final float BOB_AMPLITUDE = 25;
    private static final float BOB_FREQUENCY = 0.03f;
    private static final int HP = 2500;
    private static final int DAMAGE = 50;
    private static final int REWARD_EXP = 1000;
    private static final int REWARD_GOLD = 500;

    public SkyEagleFinalBoss(float startX) {
        super(startX, WIDTH, HEIGHT, SPEED, HP, DAMAGE, REWARD_EXP, REWARD_GOLD, ARENA_Y);
        bodyColor = new Color(20, 20, 60);

        // Vũ khí chính: vòng tròn 16 viên, 110 frame/lần, đạn chậm (3,5)
        setWeapon(createGun(FirePattern.CIRCLE, 16, 8, 110f, 3.5f));
        // Vũ khí phụ 1: quạt 5 viên, 80 frame/lần
        addWeapon(createGun(FirePattern.FAN, 5, 10, 80f, 4.5f), 0);
        // Vũ khí phụ 2: nhắm vào người chơi, 45 frame/lần, đạn nhanh (6)
        addWeapon(createGun(FirePattern.AIMED, 1, 12, 45f, 6f), 0);
    }

    @Override
    protected void moveInArena() {
        patrolX(speed);
        bobY(ARENA_Y, BOB_AMPLITUDE, BOB_FREQUENCY);
    }

    @Override
    protected void onEnrage() {
        super.onEnrage();
        getWeapon().setBulletCount(20);   // nổi điên: vòng đạn dày hơn
    }
}
