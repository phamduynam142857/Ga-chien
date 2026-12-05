package gameobject.profile;

import gameobject.data.GameData;
import gameobject.data.SkillDef;
import gameobject.type.SkillType;
import java.util.EnumMap;
import java.util.Map;
import java.util.Properties;

/**
 * Cây kỹ năng: 9 kỹ năng, mỗi kỹ năng có số cấp tối đa riêng (1 hoặc 3) lấy từ skills.csv.
 * Điểm kỹ năng nhận được = cấp người chơi / skill_point_every_levels (tối đa 10); còn lại = nhận được - đã dùng.
 * Không có chức năng reset điểm.
 */
public class SkillTree implements Saveable {

    private final Map<SkillType, Integer> ranks = new EnumMap<>(SkillType.class);

    public SkillTree() {
        for (SkillType t : SkillType.values()) ranks.put(t, 0);
    }

    public int getRank(SkillType t) { return ranks.get(t); }

    public int getSpentPoints() {
        int sum = 0;
        for (int r : ranks.values()) sum += r;
        return sum;
    }

    public int getEarnedPoints(int playerLevel) {
        int every = Math.max(1, GameData.get().rules().skillPointEveryLevels());
        return Math.max(0, playerLevel) / every;
    }

    public int getAvailablePoints(int playerLevel) {
        return Math.max(0, getEarnedPoints(playerLevel) - getSpentPoints());
    }

    public boolean canLearn(SkillType t, int playerLevel) {
        SkillDef def = GameData.get().skill(t);
        return getRank(t) < def.maxRank() && getAvailablePoints(playerLevel) > 0;
    }

    /** Học thêm một cấp. Trả true nếu học được. */
    public boolean learn(SkillType t, int playerLevel) {
        if (!canLearn(t, playerLevel)) return false;
        ranks.put(t, ranks.get(t) + 1);
        return true;
    }

    @Override
    public void toProperties(Properties p, String prefix) {
        for (SkillType t : SkillType.values()) p.setProperty(prefix + t.name(), String.valueOf(ranks.get(t)));
    }

    @Override
    public void fromProperties(Properties p, String prefix) {
        for (SkillType t : SkillType.values()) {
            int max = GameData.get().isLoaded() ? GameData.get().skill(t).maxRank() : Integer.MAX_VALUE;
            ranks.put(t, Math.max(0, Math.min(max, Util.intOf(p, prefix + t.name(), 0))));
        }
    }
}
