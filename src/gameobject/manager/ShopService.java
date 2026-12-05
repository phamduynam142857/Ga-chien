package gameobject.manager;

import gameobject.profile.NotEnoughCoinException;
import gameobject.profile.PlayerProfile;
import gameobject.type.SkillType;
import gameobject.type.WeaponType;

/**
 * Các thao tác của cửa hàng lên hồ sơ (giao diện chỉ gọi, không tự tính tiền):
 * mua vũ khí, nâng cấp vĩnh viễn, chọn vũ khí mang vào màn, học kỹ năng bằng điểm kỹ năng.
 * WeaponInventory kiểm tra đủ xu và trả giá phải trừ; hồ sơ trừ vàng. Gọi xong nhớ lưu hồ sơ.
 */
public final class ShopService {

    private ShopService() { }

    /** @return số xu đã trừ @throws NotEnoughCoinException nếu không đủ xu @throws IllegalStateException nếu đã sở hữu */
    public static int buyWeapon(PlayerProfile p, WeaponType t) throws NotEnoughCoinException {
        int cost = p.getWeaponInventory().buyWeapon(t, p.getGold());
        p.spendGold(cost);
        return cost;
    }

    /** @return số xu đã trừ @throws NotEnoughCoinException nếu không đủ xu @throws IllegalStateException nếu chưa sở hữu hoặc đã tối đa */
    public static int upgradeWeapon(PlayerProfile p, WeaponType t) throws NotEnoughCoinException {
        int cost = p.getWeaponInventory().upgradeWeapon(t, p.getGold());
        p.spendGold(cost);
        return cost;
    }

    public static void selectWeapon(PlayerProfile p, WeaponType t) { p.getWeaponInventory().selectWeapon(t); }

    /** Học thêm một cấp kỹ năng bằng điểm kỹ năng (không tốn xu). @return false nếu hết điểm hoặc đã tối đa */
    public static boolean learnSkill(PlayerProfile p, SkillType t) { return p.getSkillTree().learn(t, p.getLevel()); }
}
