package gameobject.boss;

import animation.GameConfig;
import gameobject.data.BossPhaseDef;
import gameobject.data.GameData;
import gameobject.enemy.Enemy;
import gameobject.type.BossMode;
import gameobject.type.BossType;
import gameobject.type.EnemyType;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * VỊT ĐẦU ĐÀN (boss màn 2). Chỉ xuất hiện sau khi hạ 1 Gà tẩy não. Nửa đầu: bắn quạt và dựng lá sen chắn đạn.
 * Dưới 50% máu tách đôi thành 2 captain nhỏ (kích thước 0,6, lá sen nhỏ). Đấu Boss: hạ 2 captain thì sinh chuỗi quái nhỏ
 * (2 Gà Robot, 2 Vịt lính, 2 Gà tẩy não), hạ hết mới thắng.
 */
public class DuckCaptainBoss extends Boss {

    public static final float CAPTAIN_SCALE = 0.6f;
    private static final float SPEED = 2.0f;

    private final boolean mainBoss;
    private Enemy guard;
    private boolean waitingForGuard;

    private DuckCaptainBoss(BossContext ctx, BossMode mode, List<BossPhase> phases, float x, float y, float drawScale,
                            int hp, boolean mainBoss) {
        super(BossType.BOSS_DUCK_CAPTAIN, ctx, mode, phases, x, y, drawScale, SPEED, hp, !mainBoss);
        this.mainBoss = mainBoss;
    }

    /** Boss chính: máu theo số hit của độ khó, bay vào sân sau khi hạ Gà tẩy não mở màn. */
    public static DuckCaptainBoss createMain(BossContext ctx, BossMode mode, List<BossPhase> phases) {
        BossType t = BossType.BOSS_DUCK_CAPTAIN;
        return new DuckCaptainBoss(ctx, mode, phases, startX(t, 1f), startY(t, 1f), 1f, hpOf(t, ctx), true);
    }

    /**
     * Captain nhỏ sau khi tách: ở ngay chỗ boss chính (đã trong màn hình), một con bay sang trái, một con sang phải.
     * Chỉ có một giai đoạn: bắn quạt (ít tia hơn) và dựng lá sen nhỏ.
     */
    public static DuckCaptainBoss createCaptain(BossContext ctx, BossMode mode, int hits, float centerX, float y, int dir) {
        BossType t = BossType.BOSS_DUCK_CAPTAIN;
        int w = Math.round(baseW(t) * CAPTAIN_SCALE);
        float x = SplitPattern.clampX(centerX - w / 2f, w);
        int volley = Math.max(3, GameData.get().boss(t).getVolley(ctx.getDifficulty()) - 2);
        Map<String, String> params = new LinkedHashMap<>();
        params.put("volley", String.valueOf(volley));
        params.put("lotus_small", "");
        params.put("lotus_max", "2");
        BossPhaseDef def = new BossPhaseDef(t, "BOTH", 1, 100, 0, List.of("VOLLEY", "LOTUS_RANDOM"), params);
        DuckCaptainBoss c = new DuckCaptainBoss(ctx, mode, List.of(new BossPhase(def, ctx.getDifficulty().ordinal())),
                x, y, CAPTAIN_SCALE, Math.max(1, Math.round(Math.max(1, hits) * gameobject.data.BossDef.HP_PER_HIT * cycleHpFactor(ctx))), false);
        c.skipEntering();
        c.setRestY(Boss.REST_Y + 28);            // thấp hơn một chút để thanh máu captain không bị bảng HUD góc trái che
        c.patrolDir = dir >= 0 ? 1 : -1;
        return c;
    }

    @Override
    public void onSpawned() {
        if (!mainBoss) return;
        guard = ctx.spawnMinion(EnemyType.BRAINWASHED_CHICKEN, 200 + (float) (Math.random() * 560));
        waitingForGuard = true;
    }

    /** Đứng ngoài màn hình cho tới khi Gà tẩy não mở màn bị hạ (hoặc bay khỏi màn). */
    @Override
    protected boolean isHeld() {
        if (waitingForGuard && (guard == null || !guard.isAlive())) waitingForGuard = false;
        return waitingForGuard;
    }

    @Override
    protected void moveBoss() { patrol(speed, 0); }

    public boolean isMainBoss() { return mainBoss; }
    public boolean isWaitingForGuard() { return waitingForGuard; }
    public Enemy getGuard() { return guard; }
}
