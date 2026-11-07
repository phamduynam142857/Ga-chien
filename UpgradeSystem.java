package gameobject;

/**
 * HỆ THỐNG NÂNG CẤP của người chơi (bản khung để Player biên dịch được).
 * Gộp 3 nhánh theo kịch bản: Cựa Sắt (sát thương), Cánh Gió (tốc độ, né), Trứng Vàng (hỗ trợ).
 * Mỗi nhánh có một cấp; hiện chưa có hiệu ứng, bạn bổ sung khi làm cây kỹ năng.
 *
 * LƯU Ý: nâng cấp VŨ KHÍ không nằm ở đây. Nâng cấp vĩnh viễn của vũ khí do WeaponInventory quản lý,
 * nâng cấp trong màn do Weapon.upgrade().
 */
public class UpgradeSystem {

    /** Số cấp tối đa của mỗi nhánh (tạm thời). */
    public static final int MAX_BRANCH_LEVEL = 10;

    private int powerLevel;    // nhánh Cựa Sắt: sát thương
    private int speedLevel;    // nhánh Cánh Gió: tốc độ, né
    private int supportLevel;  // nhánh Trứng Vàng: hỗ trợ

    public UpgradeSystem() {
        this.powerLevel = 0;
        this.speedLevel = 0;
        this.supportLevel = 0;
    }

    /** Nâng nhánh sát thương thêm 1 cấp. @return true nếu nâng được. */
    public boolean upgradePower() {
        if (powerLevel >= MAX_BRANCH_LEVEL) return false;
        powerLevel++;
        return true;
    }

    /** Nâng nhánh tốc độ thêm 1 cấp. @return true nếu nâng được. */
    public boolean upgradeSpeed() {
        if (speedLevel >= MAX_BRANCH_LEVEL) return false;
        speedLevel++;
        return true;
    }

    /** Nâng nhánh hỗ trợ thêm 1 cấp. @return true nếu nâng được. */
    public boolean upgradeSupport() {
        if (supportLevel >= MAX_BRANCH_LEVEL) return false;
        supportLevel++;
        return true;
    }

    public int getPowerLevel() { return powerLevel; }
    public int getSpeedLevel() { return speedLevel; }
    public int getSupportLevel() { return supportLevel; }
}
