package gameobject.boss;

import animation.GameConfig;
import java.util.List;

/**
 * TÁCH ĐÔI (SPLIT_2_CAPTAIN của Vịt Đầu Đàn): khi máu xuống dưới 50%, boss chính biến mất và tách thành 2 captain nhỏ hơn
 * (máu = captain_hits x 10 mỗi con). Đấu Boss còn xếp hàng chuỗi quái nhỏ (Gà Robot, Vịt lính, Gà tẩy não) sinh ra sau khi hạ hết nhóm trước.
 * Boss chính không bị "hạ": không có thưởng riêng, thưởng tính cả trận khi hạ hết mọi thành viên.
 */
public class SplitPattern extends AttackPattern {

    private final int captainHits;
    private final List<ChainStep> chain;

    public SplitPattern(Boss boss, BossContext ctx, int captainHits, List<ChainStep> chain) {
        super(boss, ctx);
        this.captainHits = Math.max(1, captainHits);
        this.chain = chain;
    }

    @Override
    protected void onStart() {
        float cy = boss.getY();
        for (int i = 0; i < 2; i++) {
            int dir = i == 0 ? -1 : 1;
            float cx = boss.getCenterX() + dir * 90;
            Boss c = DuckCaptainBoss.createCaptain(ctx, boss.getMode(), captainHits, cx, cy, dir);
            ctx.spawnEncounterMember(c);
        }
        if (!chain.isEmpty()) ctx.queueChain(chain);
        ctx.retireMember(boss);
        boss.destroy();
        ctx.shake(30);
    }

    @Override
    protected void onUpdate() { }

    public int getCaptainHits() { return captainHits; }

    public int getChainLength() { return chain.size(); }

    static float clampX(float x, int w) { return Math.max(20, Math.min(GameConfig.SCREEN_WIDTH - 20 - w, x)); }
}
