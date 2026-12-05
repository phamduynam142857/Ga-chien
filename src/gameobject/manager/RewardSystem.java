package gameobject.manager;

import gameobject.data.DifficultyDef;
import gameobject.data.GameData;
import gameobject.data.GameRules;
import gameobject.profile.PlayerProfile;
import gameobject.type.GameMode;

/**
 * Hệ số thưởng của ván (rewardMultiplier), áp cho EXP, giá trị Coin lúc nhặt và bonus_gold; KHÔNG áp cho điểm.
 *   rewardMultiplier = độ khó.reward_mult x (0,5 nếu màn/boss đã thắng rồi) x (1 + 0,2 x (chu kỳ - 1) cho Vô tận)
 * settle() chốt kết quả ván vào hồ sơ: đánh dấu màn/boss đã thắng (mở màn kế, boss kế), kỷ lục Vô tận.
 * Level, EXP, vàng đã được Player.saveTo(profile) ghi trước đó.
 */
public final class RewardSystem {

    private RewardSystem() { }

    /** Chốt kết quả ván vào hồ sơ. Gọi SAU Player.saveTo và SAU GameSession.buildResult (buildResult cần biết đây có phải lần thắng đầu). */
    public static void settle(StageResult r, PlayerProfile profile) {
        if (r.mode == GameMode.ENDLESS) {
            profile.recordEndless(r.wavesCleared, r.score);      // Vô tận không có thắng: chết thì ghi kỷ lục
            return;
        }
        if (!r.won) return;
        if (r.mode == GameMode.STORY) profile.markStageCleared(r.stageId);
        else if (r.mode == GameMode.BOSS && r.bossType != null) profile.markBossCleared(r.bossType);
    }

    public static float computeRewardMultiplier(SessionConfig c, PlayerProfile profile, int cycle) {
        GameRules rules = GameData.get().rules();
        DifficultyDef diff = GameData.get().difficulty(c.difficulty);
        float mult = diff.rewardMult();
        if (c.mode == GameMode.STORY && profile.isStageCleared(c.stageId)) mult *= rules.replayRewardMult();
        if (c.mode == GameMode.BOSS && c.bossType != null && profile.isBossCleared(c.bossType)) mult *= rules.replayRewardMult();
        if (c.mode == GameMode.ENDLESS) mult *= 1f + rules.endlessRewardPerCycle() * Math.max(0, cycle - 1);
        return mult;
    }
}
