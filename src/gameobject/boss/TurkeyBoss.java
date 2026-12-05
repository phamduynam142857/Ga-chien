package gameobject.boss;

import gameobject.type.BossMode;
import gameobject.type.BossType;
import java.util.List;

/** BÁC GÀ TÂY KHỔNG LỒ (boss màn 1, "Sư phụ Cựa Sắt"): đi ngang chậm, bắn chùm quạt. Đấu Boss: nửa sau gọi thêm Gà tẩy não hộ tống. */
public class TurkeyBoss extends Boss {

    private static final float SPEED = 1.6f;

    public TurkeyBoss(BossContext ctx, BossMode mode, List<BossPhase> phases) {
        super(BossType.BOSS_TURKEY, ctx, mode, phases, startX(BossType.BOSS_TURKEY, 1f), startY(BossType.BOSS_TURKEY, 1f), 1f,
                SPEED, hpOf(BossType.BOSS_TURKEY, ctx), false);
    }

    @Override
    protected void moveBoss() { patrol(speed, 0); }
}
