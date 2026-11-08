package gameobject;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * KHO VŨ KHÍ của người chơi: dữ liệu GIỮ LÂU DÀI giữa các màn (sau này lưu file qua SaveManager).
 *  - ownedWeapons: vũ khí đã mua
 *  - selectedWeapon: loại mang vào màn (chỉ 1)
 *  - upgradeLevels: cấp nâng cấp VĨNH VIỄN của từng loại
 *
 * Kho KHÔNG giữ Weapon đang chạy; mỗi màn gọi createSelectedWeapon() để tạo vũ khí mới.
 * Việc trừ vàng: hàm mua/nâng cấp chỉ KIỂM TRA và TRẢ VỀ số vàng phải trừ; nơi gọi (Shop) trừ vàng của Player:
 *   int cost = inventory.buyWeapon(WeaponType.BOMB_EGG, player.getGold());
 *   player.spendGold(cost);
 */
public class WeaponInventory {

    public static final int MAX_UPGRADE_LEVEL = 10;

    private final Set<WeaponType> ownedWeapons = EnumSet.noneOf(WeaponType.class);
    private final Map<WeaponType, Integer> upgradeLevels = new EnumMap<>(WeaponType.class);
    private WeaponType selectedWeapon;

    /** Đầu game: có sẵn vũ khí giá 0 (Hạt Ngô) và chọn luôn nó. */
    public WeaponInventory() {
        for (WeaponType type : WeaponType.values()) {
            upgradeLevels.put(type, 0);
            if (type.getPrice() == 0) ownedWeapons.add(type);
        }
        selectedWeapon = WeaponType.POPCORN;
    }

    // ===== TRUY VẤN =====

    public boolean isOwned(WeaponType type) { return ownedWeapons.contains(type); }
    public Set<WeaponType> getOwnedWeapons() { return Collections.unmodifiableSet(ownedWeapons); }
    public WeaponType getSelectedWeapon() { return selectedWeapon; }
    public int getUpgradeLevel(WeaponType type) { return upgradeLevels.get(type); }
    public boolean isMaxLevel(WeaponType type) { return getUpgradeLevel(type) >= MAX_UPGRADE_LEVEL; }

    /** Giá nâng cấp lần tiếp theo: giá gốc x (cấp hiện tại + 1). */
    public int getUpgradeCost(WeaponType type) {
        return type.getUpgradeCost() * (getUpgradeLevel(type) + 1);
    }

    // ===== CỬA HÀNG =====

    /**
     * Mua vũ khí mới. @return số vàng phải trừ
     * @throws NotEnoughCoinException nếu không đủ vàng
     * @throws IllegalStateException nếu đã sở hữu
     */
    public int buyWeapon(WeaponType type, int gold) throws NotEnoughCoinException {
        if (isOwned(type)) throw new IllegalStateException("Đã sở hữu " + type.getName());
        int cost = type.getPrice();
        if (gold < cost) throw new NotEnoughCoinException(cost, gold);
        ownedWeapons.add(type);
        return cost;
    }

    /**
     * Nâng cấp VĨNH VIỄN một vũ khí đã sở hữu. @return số vàng phải trừ
     * @throws NotEnoughCoinException nếu không đủ vàng
     * @throws IllegalStateException nếu chưa sở hữu hoặc đã đạt cấp tối đa
     */
    public int upgradeWeapon(WeaponType type, int gold) throws NotEnoughCoinException {
        if (!isOwned(type)) throw new IllegalStateException("Chưa sở hữu " + type.getName());
        if (isMaxLevel(type)) throw new IllegalStateException(type.getName() + " đã đạt cấp tối đa");
        int cost = getUpgradeCost(type);
        if (gold < cost) throw new NotEnoughCoinException(cost, gold);
        upgradeLevels.put(type, getUpgradeLevel(type) + 1);
        return cost;
    }

    // ===== CHỌN VŨ KHÍ TRƯỚC KHI VÀO MÀN =====

    public void selectWeapon(WeaponType type) {
        if (!isOwned(type)) throw new IllegalStateException("Chưa sở hữu " + type.getName());
        selectedWeapon = type;
    }

    /** Tạo vũ khí mới cho màn sắp vào: loại đã chọn + nâng cấp vĩnh viễn. */
    public Weapon createSelectedWeapon() {
        return new Weapon(selectedWeapon, getUpgradeLevel(selectedWeapon), true);
    }
}
