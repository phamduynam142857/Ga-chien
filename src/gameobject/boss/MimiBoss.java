package gameobject.boss;

import gameobject.type.BossMode;
import gameobject.type.BossType;
import java.util.List;

/** VỊT MIMI (boss màn 3): lượn ngang nhanh, nhấp nhô lên xuống, bắn nhắm thẳng người chơi với đạn nhanh và thỉnh thoảng nhả chùm quạt. */
public class MimiBoss extends Boss {

    private static final float SPEED = 3.0f;
    private static final float BOB = 24f;

    public MimiBoss(BossContext ctx, BossMode mode, List<BossPhase> phases) {
        super(BossType.BOSS_MIMI, ctx, mode, phases, startX(BossType.BOSS_MIMI, 1f), startY(BossType.BOSS_MIMI, 1f), 1f,
                SPEED, hpOf(BossType.BOSS_MIMI, ctx), false);
    }

    @Override
    protected void moveBoss() { patrol(speed, BOB); }
}
