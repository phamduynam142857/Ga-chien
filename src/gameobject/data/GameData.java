package gameobject.data;

import gameobject.type.BossMode;
import gameobject.type.BossType;
import gameobject.type.Difficulty;
import gameobject.type.EnemyType;
import gameobject.type.ItemType;
import gameobject.type.SkillType;
import gameobject.type.WeaponType;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Kho dữ liệu của cả game (Singleton), nạp từ res/data. Mọi con số cân bằng nằm trong CSV,
 * code chỉ đọc qua lớp này nên đổi số liệu không cần sửa code.
 * Gọi GameData.get().load() một lần lúc Loading.
 */
public class GameData {

    private static final GameData INSTANCE = new GameData();

    final Map<WeaponType, WeaponDef> weapons = new EnumMap<>(WeaponType.class);
    final Map<EnemyType, EnemyDef> enemies = new EnumMap<>(EnemyType.class);
    final Map<ItemType, ItemDef> items = new EnumMap<>(ItemType.class);
    final Map<EnemyType, DropTable> enemyDrops = new EnumMap<>(EnemyType.class);
    final Map<BossType, BossDef> bosses = new EnumMap<>(BossType.class);
    final List<BossPhaseDef> bossPhases = new ArrayList<>();
    final Map<BossType, BossRewardDef> bossRewards = new EnumMap<>(BossType.class);
    final List<StageDef> stages = new ArrayList<>();
    final Map<Integer, DialogueScript> dialogues = new HashMap<>();
    DialogueScript endingScript;
    final List<StageEffectDef> stageEffects = new ArrayList<>();
    final Map<SkillType, SkillDef> skills = new EnumMap<>(SkillType.class);
    final List<LevelDef> levels = new ArrayList<>();
    final Map<Difficulty, DifficultyDef> difficulties = new EnumMap<>(Difficulty.class);
    final List<EndlessWaveDef> endlessWaves = new ArrayList<>();
    final List<EndlessDropRule> endlessDrops = new ArrayList<>();
    final Map<String, String> piDialogue = new HashMap<>();
    GameRules rules = new GameRules(null);
    boolean loaded = false;

    private GameData() { }

    public static GameData get() { return INSTANCE; }

    public boolean isLoaded() { return loaded; }

    /** Nạp toàn bộ file. Ném GameDataException nếu file thiếu hoặc sai định dạng. */
    public synchronized void load() {
        GameDataLoader.loadAll(this);
        loaded = true;
    }

    /** Kiểm tra tham chiếu chéo giữa các file (sprite id, boss id...). Trả danh sách lỗi, rỗng nghĩa là ổn. */
    public List<String> validate() { return GameDataLoader.validate(this); }

    // ===== TRUY VẤN =====

    public WeaponDef weapon(WeaponType t) { return require(weapons.get(t), "weapons.csv", t); }
    public EnemyDef enemy(EnemyType t) { return require(enemies.get(t), "enemies.csv", t); }
    public ItemDef item(ItemType t) { return require(items.get(t), "items.csv", t); }
    public BossDef boss(BossType t) { return require(bosses.get(t), "bosses.csv", t); }
    public BossRewardDef bossReward(BossType t) { return require(bossRewards.get(t), "boss_rewards.csv", t); }
    public SkillDef skill(SkillType t) { return require(skills.get(t), "skills.csv", t); }
    public DifficultyDef difficulty(Difficulty d) { return require(difficulties.get(d), "difficulty.csv", d); }

    /** Bảng rơi của quái. Quái không có dòng nào trong enemy_drops.csv thì trả bảng rỗng. */
    public DropTable dropTable(EnemyType t) { return enemyDrops.getOrDefault(t, new DropTable()); }

    /** Các giai đoạn của boss áp dụng cho chế độ m, theo thứ tự số phase. */
    public List<BossPhaseDef> phasesFor(BossType t, BossMode m) {
        List<BossPhaseDef> out = new ArrayList<>();
        for (BossPhaseDef p : bossPhases) {
            if (p.bossType() == t && p.appliesTo(m)) out.add(p);
        }
        out.sort(Comparator.comparingInt(BossPhaseDef::phase));
        return out;
    }

    public StageDef stage(int id) {
        for (StageDef s : stages) if (s.stageId() == id) return s;
        throw new GameDataException("Không có màn " + id + " trong stages.csv");
    }

    public List<StageDef> stages() { return List.copyOf(stages); }

    public List<StageEffectDef> stageEffects(int stageId) {
        List<StageEffectDef> out = new ArrayList<>();
        for (StageEffectDef e : stageEffects) if (e.stageId() == stageId) out.add(e);
        return out;
    }

    /** Thông tin cấp độ (1..maxPlayerLevel). Cấp ngoài khoảng được kẹp vào khoảng hợp lệ. */
    public LevelDef level(int lv) {
        int idx = Math.max(1, Math.min(lv, levels.size())) - 1;
        return levels.get(idx);
    }

    public int maxLevel() { return levels.size(); }

    public EndlessWaveDef endlessWave(int wave) {
        for (EndlessWaveDef w : endlessWaves) if (w.wave() == wave) return w;
        throw new GameDataException("Không có wave " + wave + " trong endless_waves.csv");
    }

    public List<EndlessWaveDef> endlessWaves() { return List.copyOf(endlessWaves); }
    public List<EndlessDropRule> endlessDrops() { return List.copyOf(endlessDrops); }
    public List<SkillDef> allSkills() { return List.copyOf(skills.values()); }
    /** Hội thoại của màn (story_stageN.txt), hoặc null nếu màn chưa có file thoại. */
    public DialogueScript dialogue(int stageId) { return dialogues.get(stageId); }

    /** Lời kết cho ba kết thúc (story_ending.txt), hoặc null nếu chưa có file. */
    public DialogueScript endingScript() { return endingScript; }

    public String piLine(String key) { return piDialogue.getOrDefault(key, ""); }
    public GameRules rules() { return rules; }

    private static <T> T require(T value, String file, Object key) {
        if (value == null) throw new GameDataException("Thiếu dữ liệu '" + key + "' trong " + file);
        return value;
    }
}
