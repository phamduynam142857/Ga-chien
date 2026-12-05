package gameobject.data;

import java.util.Properties;

/**
 * Hằng số chung đọc từ rules.properties. Thiếu khóa thì dùng giá trị mặc định ghi ở đây,
 * nên game vẫn chạy được khi file thiếu một dòng.
 */
public class GameRules {

    private final Properties p;

    public GameRules(Properties p) { this.p = p == null ? new Properties() : p; }

    private int i(String k, int def) {
        String v = p.getProperty(k);
        if (v == null) return def;
        try { return Integer.parseInt(v.trim()); } catch (NumberFormatException e) { return def; }
    }

    private float f(String k, float def) {
        String v = p.getProperty(k);
        if (v == null) return def;
        try { return Float.parseFloat(v.trim()); } catch (NumberFormatException e) { return def; }
    }

    private boolean b(String k, boolean def) {
        String v = p.getProperty(k);
        return v == null ? def : Boolean.parseBoolean(v.trim());
    }

    private String s(String k, String def) { return p.getProperty(k, def).trim(); }

    public int fps() { return i("fps", 80); }
    public int maxEnemiesOnScreen() { return i("max_enemies_on_screen", 20); }
    public int contactCooldownFrames() { return i("contact_cooldown_frames", 40); }
    public float playerSpeed() { return f("player_speed", 5.0f); }
    public float playerHitboxRatio() { return f("player_hitbox_ratio", 0.75f); }
    public int playerInvincibleAfterHitFrames() { return i("player_invincible_after_hit_frames", 60); }
    public int maxPlayerLevel() { return i("max_player_level", 30); }
    public int skillPointEveryLevels() { return i("skill_point_every_levels", 3); }
    public int maxMatchWeaponLevel() { return i("max_match_weapon_level", 5); }
    public int maxWeaponUpgradeLevel() { return i("max_weapon_upgrade_level", 10); }
    public float replayRewardMult() { return f("replay_reward_mult", 0.5f); }

    public float endlessHpPerCycle() { return f("endless_hp_per_cycle", 0.30f); }
    public float endlessDamagePerCycle() { return f("endless_damage_per_cycle", 0.15f); }
    public float endlessSpeedPerCycle() { return f("endless_speed_per_cycle", 0.08f); }
    public float endlessSpeedCap() { return f("endless_speed_cap", 1.40f); }
    public float endlessRewardPerCycle() { return f("endless_reward_per_cycle", 0.20f); }
    /** Hệ số nền của quái thường trong Vô Tận (chu kỳ 1), tương tự hệ số theo màn của Cốt truyện. */
    public float endlessEnemyHpMult() { return f("endless_enemy_hp_mult", 1.0f); }
    public float endlessEnemyDamageMult() { return f("endless_enemy_damage_mult", 1.0f); }
    public int endlessEscortHalfPct() { return i("endless_escort_half_pct", 50); }
    public int endingForgiveMinCourage() { return i("ending_forgive_min_courage", 2); }
    public boolean endlessUnlockedFromStart() { return b("endless_unlocked_from_start", true); }

    public int pityAfterNoDrop() { return i("pity_after_no_drop", 15); }
    public float lowHpRatio() { return f("low_hp_ratio", 0.40f); }
    public int lowHpPaddyWeightMult() { return i("low_hp_paddy_weight_mult", 2); }
    public int maxShieldPerWave() { return i("max_shield_per_wave", 1); }
    public int starOverflowExp() { return i("star_overflow_exp", 50); }
    public int starOverflowGold() { return i("star_overflow_gold", 5); }
    public int starOverflowExpChancePct() { return i("star_overflow_exp_chance_pct", 50); }

    public int bossWarningSeconds() { return i("boss_warning_seconds", 3); }
    public int bossDefeatMagnetDelayFrames() { return i("boss_defeat_magnet_delay_frames", 80); }
    public int waveBreakFrames() { return i("wave_break_frames", 120); }
    public int resultAutoShopSeconds() { return i("result_auto_shop_seconds", 3); }
    public int screenShakeFrames() { return i("screen_shake_frames", 40); }
    public int thunderCrowUnlockAfterStage() { return i("thunder_crow_unlock_after_stage", 2); }

    public String saveDir() { return s("save_dir", ".ga_chien"); }
    public String saveFile() { return s("save_file", "save.properties"); }
}
