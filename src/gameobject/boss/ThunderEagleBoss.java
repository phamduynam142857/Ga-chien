package gameobject.boss;

import gameobject.type.BossMode;
import gameobject.type.BossType;
import java.util.List;

/** TƯỚNG ƯNG SẤM (boss màn 4): không bắn đạn thường; điều khiển gió, giáng cột sét. Đấu Boss: thỉnh thoảng lướt ra khỏi màn hình rồi lao ngang. */
public class ThunderEagleBoss extends Boss {

    private static final float SPEED = 2.6f;
    private static final float BOB = 18f;

    public ThunderEagleBoss(BossContext ctx, BossMode mode, List<BossPhase> phases) {
        super(BossType.BOSS_THUNDER_EAGLE, ctx, mode, phases, startX(BossType.BOSS_THUNDER_EAGLE, 1f), startY(BossType.BOSS_THUNDER_EAGLE, 1f), 1f,
                SPEED, hpOf(BossType.BOSS_THUNDER_EAGLE, ctx), false);
    }

    @Override
    protected void moveBoss() { patrol(speed, BOB); }
}
