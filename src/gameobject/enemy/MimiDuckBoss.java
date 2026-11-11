package gameobject.enemy;

import gameobject.FirePattern;

import java.awt.Color;

/**
 * VỊT MIMI (Boss 3).
 * Vừa đi ngang vừa nhấp nhô lên xuống; bắn VÒNG TRÒN 12 viên (đạn chậm, phải né kỹ) kèm đạn nhắm vào người chơi.
 * Nổi điên (còn 50% máu): đi nhanh hơn, bắn nhanh hơn và vòng đạn lên 16 viên.
 */
public class MimiDuckBoss extends Boss {

    // ===== CHỈ SỐ (giá trị tạm) =====
    private static final int WIDTH = 120;
    private static final int HEIGHT = 100;
    private static final float SPEED = 2.0f;
    private static final float ARENA_Y = 70;
    private static final float BOB_AMPLITUDE = 35;   // biên độ nhấp nhô dọc (px)
    private static final float BOB_FREQUENCY = 0.04f; // càng lớn nhấp nhô càng nhanh
    private static final int HP = 1200;
    private static final int DAMAGE = 35;
    private static final int REWARD_EXP = 400;
    private static final int REWARD_GOLD = 200;

    public MimiDuckBoss(float startX) {
        super(startX, WIDTH, HEIGHT, SPEED, HP, DAMAGE, REWARD_EXP, REWARD_GOLD, ARENA_Y);
        bodyColor = new Color(255, 105, 180);

        // Vũ khí chính: vòng tròn 12 viên, 130 frame/lần, đạn chậm (3)
        setWeapon(createGun(FirePattern.CIRCLE, 12, 8, 130f, 3f));
        // Vũ khí phụ: nhắm vào người chơi, 60 frame/lần
        addWeapon(createGun(FirePattern.AIMED, 1, 10, 60f, 5f), 0);
    }

    @Override
    protected void moveInArena() {
        patrolX(speed);
        bobY(ARENA_Y, BOB_AMPLITUDE, BOB_FREQUENCY);
    }

    @Override
    protected void onEnrage() {
        super.onEnrage();
        getWeapon().setBulletCount(16);   // nổi điên: vòng đạn dày hơn
    }
}
