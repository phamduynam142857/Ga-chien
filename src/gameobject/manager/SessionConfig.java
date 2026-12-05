package gameobject.manager;

import gameobject.profile.PlayerProfile;
import gameobject.type.BossType;
import gameobject.type.Difficulty;
import gameobject.type.GameMode;

/** Cấu hình của một ván: chế độ, màn hoặc boss, độ khó (lấy từ Options của hồ sơ) và hồ sơ người chơi. */
public class SessionConfig {

    public final GameMode mode;
    public final int stageId;
    public final BossType bossType;
    public final Difficulty difficulty;
    public final PlayerProfile profile;

    public SessionConfig(GameMode mode, int stageId, BossType bossType, Difficulty difficulty, PlayerProfile profile) {
        this.mode = mode;
        this.stageId = stageId;
        this.bossType = bossType;
        this.difficulty = difficulty;
        this.profile = profile;
    }

    public static SessionConfig story(PlayerProfile p, int stageId) {
        return new SessionConfig(GameMode.STORY, stageId, null, p.getSettings().getDifficulty(), p);
    }

    public static SessionConfig boss(PlayerProfile p, BossType boss) {
        return new SessionConfig(GameMode.BOSS, 0, boss, p.getSettings().getDifficulty(), p);
    }

    public static SessionConfig endless(PlayerProfile p) {
        return new SessionConfig(GameMode.ENDLESS, 0, null, p.getSettings().getDifficulty(), p);
    }
}
