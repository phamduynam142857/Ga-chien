package gameobject.boss;

import gameobject.data.BossPhaseDef;
import gameobject.data.GameData;
import gameobject.type.BossMode;
import gameobject.type.BossType;
import java.util.ArrayList;
import java.util.List;

/**
 * Nhà máy tạo boss: dựng danh sách giai đoạn từ boss_phases.csv theo chế độ (STORY nhẹ, BOSS_MODE đầy đủ) và độ khó.
 * Dòng "sự kiện" (khoảng máu hp_from <= hp_to, ví dụ mở màn bằng Gà tẩy não hay các bước chuỗi quái) không phải giai đoạn
 * nên bị bỏ qua ở đây; chúng được xử lý riêng (DuckCaptainBoss, AttackPatternFactory.chainSteps).
 */
public final class BossFactory {

    private BossFactory() { }

    public static List<BossPhase> phasesOf(BossType type, BossMode mode, int difficultyIndex) {
        List<BossPhase> out = new ArrayList<>();
        for (BossPhaseDef d : GameData.get().phasesFor(type, mode)) {
            if (d.hpFromPct() <= d.hpToPct()) continue;
            out.add(new BossPhase(d, difficultyIndex));
        }
        return out;
    }

    /** Tạo boss (chưa thêm vào ván). Gọi spawnEncounterMember rồi onSpawned() sau đó. */
    public static Boss create(BossType type, BossMode mode, BossContext ctx) {
        List<BossPhase> phases = phasesOf(type, mode, ctx.getDifficulty().ordinal());
        return switch (type) {
            case BOSS_TURKEY -> new TurkeyBoss(ctx, mode, phases);
            case BOSS_DUCK_CAPTAIN -> DuckCaptainBoss.createMain(ctx, mode, phases);
            case BOSS_MIMI -> new MimiBoss(ctx, mode, phases);
            case BOSS_THUNDER_EAGLE -> new ThunderEagleBoss(ctx, mode, phases);
            case BOSS_SKY_EAGLE -> new SkyEagleBoss(ctx, mode, phases);
        };
    }
}
