package gameobject.boss;

import gameobject.type.BossMode;
import gameobject.type.BossType;
import java.util.List;

/** THIÊN ƯNG (boss cuối, màn 5): 3 giai đoạn. Chùm đạn quạt, rồi thêm lướt xuyên màn hình, cuối cùng đứng yên và dựng vùng sát thương. */
public class SkyEagleBoss extends Boss {

    private static final float SPEED = 2.2f;

    public SkyEagleBoss(BossContext ctx, BossMode mode, List<BossPhase> phases) {
        super(BossType.BOSS_SKY_EAGLE, ctx, mode, phases, startX(BossType.BOSS_SKY_EAGLE, 1f), startY(BossType.BOSS_SKY_EAGLE, 1f), 1f,
                SPEED, hpOf(BossType.BOSS_SKY_EAGLE, ctx), false);
    }

    @Override
    protected void moveBoss() { patrol(speed, 0); }
}
