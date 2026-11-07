package gameobject;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * KHO VŨ KHÍ của người chơi: dữ liệu được GIỮ LÂU DÀI giữa các màn (và sau này lưu vào file).
 *  - ownedWeapons: các loại vũ khí đã mua
 *  - selectedWeapon: loại đang chọn để mang vào màn chơi (chỉ 1 loại)
 *  - upgradeLevels: số cấp nâng cấp VĨNH VIỄN của từng loại (mua ở cửa hàng)
 *
 * Kho KHÔNG giữ đối tượng Weapon đang chạy. Mỗi lần vào màn, gọi createSelectedWeapon()
 * để tạo vũ khí mới, đã áp sẵn nâng cấp vĩnh viễn. Nâng cấp nhặt trong màn (Weapon.upgrade())
 * chỉ nằm trên đối tượng đó nên tự mất khi hết màn.
 *
 * Việc trừ vàng: Player giữ vàng (gold). Các hàm mua/nâng cấp ở đây nhận số vàng hiện có,
 * kiểm tra đủ tiền rồi TRẢ VỀ số vàng phải trừ; nơi gọi (Shop) trừ vàng của Player.
 * Ví dụ:  int cost = inventory.buyWeapon(WeaponType.BOMB_EGG, player.getGold());
 *         player.spendGold(cost);   // trừ vàng của Player
 */
public class WeaponInventory {

    /** Số cấp nâng cấp vĩnh viễn tối đa của mỗi vũ khí. */
    public static final int MAX_UPGRADE_LEVEL = 10;

    private final Set<WeaponType> ownedWeapons = EnumSet.noneOf(WeaponType.class);
    private final Map<WeaponType, Integer> upgradeLevels = new EnumMap<>(WeaponType.class);
    private WeaponType selectedWeapon;

    /** Đầu game: có sẵn vũ khí giá 0 (Hạt Ngô) và chọn luôn nó. */
    public WeaponInventory() {
        for (WeaponType type : WeaponType.values()) {
            upgradeLevels.put(type, 0);
            if (type.getPrice() == 0) {
                ownedWeapons.add(type);
            }
        }
        selectedWeapon = WeaponType.POPCORN;
    }

    // ===== TRUY VẤN =====

    public boolean isOwned(WeaponType type) { return ownedWeapons.contains(type); }

    /** Danh sách vũ khí đã mua (chỉ đọc) để hiển thị trong kho. */
    public Set<WeaponType> getOwnedWeapons() { return Collections.unmodifiableSet(ownedWeapons); }

    public WeaponType getSelectedWeapon() { return selectedWeapon; }

    public int getUpgradeLevel(WeaponType type) { return upgradeLevels.get(type); }

    public boolean isMaxLevel(WeaponType type) { return getUpgradeLevel(type) >= MAX_UPGRADE_LEVEL; }

    /** Giá nâng cấp lần tiếp theo: đắt dần theo cấp (giá gốc x (cấp hiện tại + 1)). */
    public int getUpgradeCost(WeaponType type) {
        return type.getUpgradeCost() * (getUpgradeLevel(type) + 1);
    }

    // ===== CỬA HÀNG: MUA VÀ NÂNG CẤP =====

    /**
     * Mua vũ khí mới. Trả về số vàng phải trừ.
     * @throws NotEnoughCoinException nếu không đủ vàng
     * @throws IllegalStateException nếu đã sở hữu vũ khí này
     */
    public int buyWeapon(WeaponType type, int gold) throws NotEnoughCoinException {
        if (isOwned(type)) {
            throw new IllegalStateException("Đã sở hữu " + type.getName());
        }
        int cost = type.getPrice();
        if (gold < cost) {
            throw new NotEnoughCoinException(cost, gold);
        }
        ownedWeapons.add(type);
        return cost;
    }

    /**
     * Nâng cấp VĨNH VIỄN một vũ khí đã sở hữu (áp dụng cho mọi màn chơi sau này).
     * Trả về số vàng phải trừ.
     * @throws NotEnoughCoinException nếu không đủ vàng
     * @throws IllegalStateException nếu chưa sở hữu hoặc đã đạt cấp tối đa
     */
    public int upgradeWeapon(WeaponType type, int gold) throws NotEnoughCoinException {
        if (!isOwned(type)) {
            throw new IllegalStateException("Chưa sở hữu " + type.getName());
        }
        if (isMaxLevel(type)) {
            throw new IllegalStateException(type.getName() + " đã đạt cấp tối đa");
        }
        int cost = getUpgradeCost(type);
        if (gold < cost) {
            throw new NotEnoughCoinException(cost, gold);
        }
        upgradeLevels.put(type, getUpgradeLevel(type) + 1);
        return cost;
    }

    // ===== CHỌN VŨ KHÍ TRƯỚC KHI VÀO MÀN =====

    /** Chọn vũ khí mang vào màn (chỉ chọn được loại đã mua). */
    public void selectWeapon(WeaponType type) {
        if (!isOwned(type)) {
            throw new IllegalStateException("Chưa sở hữu " + type.getName());
        }
        selectedWeapon = type;
    }

    /**
     * Tạo vũ khí mới cho màn chơi sắp vào: loại đã chọn + nâng cấp vĩnh viễn đã mua.
     * Gọi mỗi lần bắt đầu màn, sau đó player.setWeapon(weapon).
     */
    public Weapon createSelectedWeapon() {
        return new Weapon(selectedWeapon, getUpgradeLevel(selectedWeapon), true);
    }
}
