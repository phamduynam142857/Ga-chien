package gameobject.boss;

import animation.GameConfig;
import gameobject.data.GameData;
import gameobject.data.BossPhaseDef;
import gameobject.manager.WaveSpawner;
import gameobject.type.BossMode;
import gameobject.type.BossType;
import gameobject.type.EnemyType;
import java.util.ArrayList;
import java.util.List;

/**
 * Nhà máy tạo kiểu tấn công từ khóa trong boss_phases.csv (cột patterns). Khóa không tồn tại thì báo lỗi ngay
 * (IllegalArgumentException) để gõ sai trong CSV bị phát hiện sớm. Khóa chỉ là "dữ liệu" mà không cần pattern
 * (MOVE_HORIZONTAL, SPAWN_FIRST_G, CHAIN_*) trả null.
 */
public final class AttackPatternFactory {

    private AttackPatternFactory() { }

    public static AttackPattern create(String key, BossPhase ph, Boss boss, BossContext ctx) {
        switch (key) {
            case "MOVE_HORIZONTAL", "SPAWN_FIRST_G", "CHAIN_2_ROBOT", "CHAIN_2_SOLDIER_DUCK", "CHAIN_2_BRAINWASHED":
                return null;
            case "VOLLEY":
                return new VolleyPattern(boss, ctx, ph.intParam("volley", boss.getVolleyCount()), Math.max(40, boss.getFireCooldownFrames()), 70);
            case "VOLLEY_OCCASIONAL":
                return new VolleyPattern(boss, ctx, ph.intParam("volley", boss.getVolleyCount()), ph.intParam("volley_interval_frames", 240), 140);
            case "FAST_SHOT":
                return new AimedShotPattern(boss, ctx, Math.max(10, boss.getFireCooldownFrames()), 40);
            case "SPAWN_ESCORT": {
                List<EnemyType> list = WaveSpawner.parseComposition(ph.param("escort") == null ? "2G" : ph.param("escort").replace("x", ""));
                return new SpawnMinionsPattern(boss, ctx, list.get(0), list.size(), 900, list.size() + 2, 30);
            }
            case "SPAWN_G_OCCASIONAL":
                return new SpawnMinionsPattern(boss, ctx, EnemyType.BRAINWASHED_CHICKEN, 1, 600, 2, 300);
            case "LOTUS_RANDOM":
                return new LotusPattern(boss, ctx, ph.intParam("lotus_max", 3), ph.hasParam("lotus_small"));
            case "SPLIT_2_CAPTAIN":
                return new SplitPattern(boss, ctx, ph.intParam("captain_hits", 15),
                        chainSteps(boss.getBossType(), boss.getMode(), ctx.getDifficulty().ordinal()));
            case "WIND_ZONE":
                return new WindZonePattern(boss, ctx, 420);
            case "LIGHTNING_COLUMN":
                return new LightningColumnPattern(boss, ctx, GameConfig.secondsToFrames(ph.floatParam("telegraph_sec", 1.5f)));
            case "OFFSCREEN_DASH":
                return new DashPattern(boss, ctx, -1, GameConfig.secondsToFrames(ph.floatParam("dash_telegraph_sec", 1.0f)), 420, 300);
            case "DASH_PHASE":
                return new DashPattern(boss, ctx, ph.intParam("dash_count", 3), GameConfig.secondsToFrames(1.0f), 200, 160);
            case "DAMAGE_ZONES":
                return new DamageZonesPattern(boss, ctx, DamageZonesPattern.maxZonesFor(ph.param("zone_density")));
            case "STATIONARY":
                return new StationaryPattern(boss, ctx);
            default:
                throw new IllegalArgumentException("Kiểu tấn công không có trong code: '" + key + "' (boss_phases.csv)");
        }
    }

    /** Chuỗi quái nhỏ sau khi hạ 2 captain, đọc từ các dòng CHAIN_2_* của boss_phases.csv (chỉ có ở Đấu Boss). */
    public static List<ChainStep> chainSteps(BossType type, BossMode mode, int difficultyIndex) {
        List<ChainStep> out = new ArrayList<>();
        for (BossPhaseDef p : GameData.get().phasesFor(type, mode)) {
            for (String key : p.patterns()) {
                EnemyType et = switch (key) {
                    case "CHAIN_2_ROBOT" -> EnemyType.ROBOT_CHICKEN;
                    case "CHAIN_2_SOLDIER_DUCK" -> EnemyType.SOLDIER_DUCK;
                    case "CHAIN_2_BRAINWASHED" -> EnemyType.BRAINWASHED_CHICKEN;
                    default -> null;
                };
                if (et == null) continue;
                String hits = p.param("hits", difficultyIndex);
                out.add(new ChainStep(et, 2, hits == null || hits.isEmpty() ? 1 : Integer.parseInt(hits.trim())));
            }
        }
        return out;
    }
}
