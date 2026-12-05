package gameobject.profile;

import gameobject.data.GameData;
import gameobject.data.GameRules;
import gameobject.type.BossType;
import java.util.HashSet;
import java.util.Properties;
import java.util.Set;

/**
 * HỒ SƠ NGƯỜI CHƠI: dữ liệu giữ lâu dài giữa các màn và được lưu vào file.
 * Khác với Player (đối tượng trong một ván): Player chép level/EXP/vàng từ hồ sơ khi vào ván
 * (Player.loadFrom) và ghi ngược lại khi kết thúc ván (Player.saveTo), kể cả khi chết.
 * Hồ sơ chứa cả các quy tắc mở khóa để giao diện không phải tự tính.
 */
public class PlayerProfile implements Saveable {

    public static final int SAVE_VERSION = 1;

    private int level = 1;
    private int exp = 0;
    private int gold = 0;
    private final SkillTree skillTree = new SkillTree();
    private final WeaponInventory weaponInventory = new WeaponInventory();
    private final StoryProgress storyProgress = new StoryProgress();
    private final Settings settings = new Settings();
    private final Set<Integer> clearedStages = new HashSet<>();
    private final Set<BossType> clearedBosses = new HashSet<>();
    private int endlessBestWave = 0;
    private int endlessBestScore = 0;

    public static PlayerProfile createDefault() { return new PlayerProfile(); }

    // ===== TIẾN TRÌNH =====

    public int getLevel() { return level; }
    public int getExp() { return exp; }
    public int getGold() { return gold; }

    /** Ghi lại tiến trình từ Player cuối ván. */
    public void setProgress(int level, int exp, int gold) {
        this.level = Math.max(1, level);
        this.exp = Math.max(0, exp);
        this.gold = Math.max(0, gold);
    }

    public void addGold(int amount) { gold += Math.max(0, amount); }

    /** Trừ vàng khi mua đồ. Việc kiểm tra đủ tiền do WeaponInventory làm trước nên ở đây chỉ chặn gọi sai. */
    public void spendGold(int amount) {
        if (amount < 0 || amount > gold) {
            throw new IllegalArgumentException("Không thể trừ " + amount + " xu (đang có " + gold + ")");
        }
        gold -= amount;
    }

    public int getAvailableSkillPoints() { return skillTree.getAvailablePoints(level); }

    public SkillTree getSkillTree() { return skillTree; }
    public WeaponInventory getWeaponInventory() { return weaponInventory; }
    public StoryProgress getStoryProgress() { return storyProgress; }
    public Settings getSettings() { return settings; }

    // ===== MỞ KHÓA =====

    /** Màn Cốt truyện n mở khi đã thắng màn n-1 (màn 1 luôn mở). */
    public boolean isStageUnlocked(int stageId) { return stageId <= 1 || clearedStages.contains(stageId - 1); }

    public boolean isStageCleared(int stageId) { return clearedStages.contains(stageId); }

    public void markStageCleared(int stageId) { clearedStages.add(stageId); }

    /** Boss thứ n (theo thứ tự trong BossType) mở khi đã thắng màn Cốt truyện n. */
    public boolean isBossUnlocked(BossType t) { return clearedStages.contains(t.ordinal() + 1); }

    public boolean isBossCleared(BossType t) { return clearedBosses.contains(t); }

    public void markBossCleared(BossType t) { clearedBosses.add(t); }

    public boolean isEndlessUnlocked() {
        GameRules r = GameData.get().rules();
        return r.endlessUnlockedFromStart() || clearedStages.contains(5);
    }

    /** Chiêu cuối R (Thunder Crow) mở sau khi thắng màn thunder_crow_unlock_after_stage. */
    public boolean isThunderCrowUnlocked() {
        return clearedStages.contains(GameData.get().rules().thunderCrowUnlockAfterStage());
    }

    public int getEndlessBestWave() { return endlessBestWave; }
    public int getEndlessBestScore() { return endlessBestScore; }

    /** Cập nhật kỷ lục Vô tận (mỗi kỷ lục tính riêng). */
    public void recordEndless(int wave, int score) {
        endlessBestWave = Math.max(endlessBestWave, wave);
        endlessBestScore = Math.max(endlessBestScore, score);
    }

    // ===== LƯU =====

    @Override
    public void toProperties(Properties p, String prefix) {
        p.setProperty(prefix + "version", String.valueOf(SAVE_VERSION));
        p.setProperty(prefix + "level", String.valueOf(level));
        p.setProperty(prefix + "exp", String.valueOf(exp));
        p.setProperty(prefix + "gold", String.valueOf(gold));
        skillTree.toProperties(p, prefix + "skill.");
        weaponInventory.toProperties(p, prefix + "weapon.");
        storyProgress.toProperties(p, prefix + "story.");
        settings.toProperties(p, prefix + "settings.");
        p.setProperty(prefix + "stage.cleared", Util.join(clearedStages));
        p.setProperty(prefix + "boss.cleared", Util.join(clearedBosses));
        p.setProperty(prefix + "endless.bestWave", String.valueOf(endlessBestWave));
        p.setProperty(prefix + "endless.bestScore", String.valueOf(endlessBestScore));
    }

    @Override
    public void fromProperties(Properties p, String prefix) {
        level = Math.max(1, Util.intOf(p, prefix + "level", 1));
        exp = Math.max(0, Util.intOf(p, prefix + "exp", 0));
        gold = Math.max(0, Util.intOf(p, prefix + "gold", 0));
        skillTree.fromProperties(p, prefix + "skill.");
        weaponInventory.fromProperties(p, prefix + "weapon.");
        storyProgress.fromProperties(p, prefix + "story.");
        settings.fromProperties(p, prefix + "settings.");
        clearedStages.clear();
        clearedStages.addAll(Util.intListOf(p, prefix + "stage.cleared"));
        clearedBosses.clear();
        clearedBosses.addAll(Util.enumListOf(p, prefix + "boss.cleared", BossType.class));
        endlessBestWave = Math.max(0, Util.intOf(p, prefix + "endless.bestWave", 0));
        endlessBestScore = Math.max(0, Util.intOf(p, prefix + "endless.bestScore", 0));
    }
}
