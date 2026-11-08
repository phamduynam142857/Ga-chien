package gameobject;

import java.util.EnumMap;
import java.util.Map;

/**
 * CÂY KỸ NĂNG của người chơi (đổi tên từ UpgradeSystem cho khớp kịch bản). Player có SkillTree (composition).
 * 3 nhánh SkillBranch, mỗi nhánh tối đa MAX_BRANCH_LEVEL cấp. Mỗi 3 cấp nhân vật được 1 điểm kỹ năng.
 * KHUNG: hiện chưa có hiệu ứng lên chỉ số, bổ sung khi làm cân bằng game.
 *
 * LƯU Ý: nâng cấp VŨ KHÍ không nằm ở đây (WeaponInventory / Weapon.upgrade()).
 * Kỹ năng đặc biệt Tiếng Gáy Thần Sấm dùng chỉ số cố định, không phụ thuộc cây kỹ năng.
 */
public class SkillTree {

    public static final int MAX_BRANCH_LEVEL = 10;

    private final Map<SkillBranch, Integer> levels = new EnumMap<>(SkillBranch.class);
    private int skillPoints = 0;

    public SkillTree() {
        for (SkillBranch branch : SkillBranch.values()) {
            levels.put(branch, 0);
        }
    }

    /** Cộng 1 điểm kỹ năng (Player gọi khi lên cấp chia hết cho 3). */
    public void addSkillPoint() {
        skillPoints++;
    }

    /**
     * Dùng 1 điểm để nâng một nhánh.
     * @return true nếu nâng được (còn điểm và nhánh chưa tối đa)
     */
    public boolean upgrade(SkillBranch branch) {
        if (skillPoints <= 0 || getLevel(branch) >= MAX_BRANCH_LEVEL) return false;
        skillPoints--;
        levels.put(branch, getLevel(branch) + 1);
        return true;
    }

    public int getLevel(SkillBranch branch) { return levels.get(branch); }
    public int getSkillPoints() { return skillPoints; }
}
