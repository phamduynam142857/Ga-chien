package gameobject.manager;

import gameobject.type.BossType;
import gameobject.type.GameMode;

/** Kết quả một ván, gửi cho ResultScreen / GameOverScreen và cho RewardSystem chốt vào hồ sơ. */
public class StageResult {

    public boolean won;
    public GameMode mode;
    public int stageId;
    public BossType bossType;
    public String stageName = "";
    public int score;
    public int expGained;
    public int goldGained;
    public int kills;
    public int wavesCleared;
    public int cycle = 1;
    public boolean firstClear;
    public float rewardMultiplier = 1f;
    public int levelBefore;
    public int levelAfter;
    /** Màn mới vừa mở khóa nhờ lần thắng này (0 nếu không có). */
    public int newlyUnlockedStage;
}
