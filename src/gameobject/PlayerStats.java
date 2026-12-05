package gameobject;

import gameobject.data.GameData;
import gameobject.data.SkillDef;
import gameobject.profile.SkillTree;
import gameobject.type.SkillType;

/**
 * Các chỉ số thưởng từ Cây kỹ năng, tính lại mỗi khi học kỹ năng (Player.refreshStats).
 * Số liệu nằm trong skills.csv. Mặc định mọi thứ tắt (0 / false).
 */
public class PlayerStats {

    public int critChancePct = 0;
    public int fireRateBonusPct = 0;
    public int dodgeChancePct = 0;
    /** Số kẻ địch tối đa một viên đạn xuyên trúng (0 hoặc 1 = không xuyên). */
    public int pierceCount = 0;
    public int blastRadius = 0;
    public float blastDamageRatio = 0f;
    public int regenAmount = 0;
    public int regenIntervalFrames = 0;
    public float magnetRadius = 0f;
    public boolean hasDash = false;
    public int dashDistance = 0;
    public int dashInvincibleFrames = 0;
    public int dashCooldownFrames = 0;
    public int skillShieldFrames = 0;
    public int skillShieldIntervalFrames = 0;

    public static PlayerStats from(SkillTree tree) {
        PlayerStats s = new PlayerStats();
        GameData gd = GameData.get();

        int rank = tree.getRank(SkillType.POWER_PIERCE);
        if (rank > 0) s.pierceCount = Math.round(gd.skill(SkillType.POWER_PIERCE).value("pierce_count", rank));

        rank = tree.getRank(SkillType.POWER_EXPLODE);
        if (rank > 0) {
            SkillDef d = gd.skill(SkillType.POWER_EXPLODE);
            s.blastRadius = Math.round(d.value("blast_radius", rank));
            s.blastDamageRatio = d.value("blast_damage_ratio", rank);
        }

        // crit_chance_pct, fire_rate_bonus_pct, dodge_chance_pct là mức tăng MỖI CẤP nên nhân với cấp
        rank = tree.getRank(SkillType.POWER_CRIT);
        if (rank > 0) s.critChancePct = Math.round(gd.skill(SkillType.POWER_CRIT).value("crit_chance_pct", rank) * rank);

        rank = tree.getRank(SkillType.WIND_FIRERATE);
        if (rank > 0) s.fireRateBonusPct = Math.round(gd.skill(SkillType.WIND_FIRERATE).value("fire_rate_bonus_pct", rank) * rank);

        rank = tree.getRank(SkillType.WIND_DODGE);
        if (rank > 0) s.dodgeChancePct = Math.round(gd.skill(SkillType.WIND_DODGE).value("dodge_chance_pct", rank) * rank);

        rank = tree.getRank(SkillType.WIND_DASH);
        if (rank > 0) {
            SkillDef d = gd.skill(SkillType.WIND_DASH);
            s.hasDash = true;
            s.dashDistance = Math.round(d.value("dash_distance", rank));
            s.dashInvincibleFrames = Math.max(1, Math.round(d.value("invincible_frames", rank)));
            s.dashCooldownFrames = Math.round(d.value("cooldown_frames", rank));
        }

        rank = tree.getRank(SkillType.GOLD_REGEN);
        if (rank > 0) {
            SkillDef d = gd.skill(SkillType.GOLD_REGEN);
            s.regenAmount = Math.round(d.value("heal_amount", rank));
            s.regenIntervalFrames = Math.max(1, Math.round(d.value("heal_interval_frames", rank)));
        }

        rank = tree.getRank(SkillType.GOLD_SHIELD);
        if (rank > 0) {
            SkillDef d = gd.skill(SkillType.GOLD_SHIELD);
            s.skillShieldFrames = Math.round(d.value("shield_frames", rank));
            s.skillShieldIntervalFrames = Math.round(d.value("interval_frames", rank));
        }

        rank = tree.getRank(SkillType.GOLD_MAGNET);
        if (rank > 0) s.magnetRadius = gd.skill(SkillType.GOLD_MAGNET).value("magnet_radius", rank);

        return s;
    }
}
