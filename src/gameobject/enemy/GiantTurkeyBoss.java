package gameobject.enemy;

import gameobject.FirePattern;

import java.awt.Color;

/**
 * BÁC GÀ TÂY KHỔNG LỒ (Boss 1, dễ nhất).
 * To, chậm; đi ngang qua lại và bắn loạt đạn tỏa quạt 5 viên xuống dưới.
 * Nổi điên (còn 50% máu): đi nhanh hơn, bắn nhanh hơn và quạt đạn lên 7 viên.
 */
public class GiantTurkeyBoss extends Boss {

    // ===== CHỈ SỐ (giá trị tạm) =====
    private static final int WIDTH = 140;
    private static final int HEIGHT = 110;
    private static final float SPEED = 1.2f;
    private static final float ARENA_Y = 40;
    private static final int HP = 600;
    private static final int DAMAGE = 30;        // sát thương khi va chạm Player
    private static final int REWARD_EXP = 200;
    private static final int REWARD_GOLD = 100;

    /** Xuất hiện ở mép trên tại x (EnemyFactory gọi). */
    public GiantTurkeyBoss(float startX) {
        super(startX, WIDTH, HEIGHT, SPEED, HP, DAMAGE, REWARD_EXP, REWARD_GOLD, ARENA_Y);
        bodyColor = new Color(139, 90, 43);

        // Vũ khí chính: quạt 5 viên, sát thương 10, 90 frame/lần, đạn tốc độ 4
        setWeapon(createGun(FirePattern.FAN, 5, 10, 90f, 4f));
    }

    @Override
    protected void moveInArena() {
        patrolX(speed);
    }

    @Override
    protected void onEnrage() {
        super.onEnrage();
        getWeapon().setBulletCount(7);   // nổi điên: quạt đạn dày hơn
    }
}
