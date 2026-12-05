package gameobject.profile;

import gameobject.data.GameData;
import gameobject.data.WeaponDef;
import gameobject.type.WeaponType;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

/**
 * Kho vũ khí của người chơi, giữ lâu dài giữa các màn và được lưu vào file.
 *  - ownedWeapons: các loại đã mua; selectedWeapon: loại mang vào màn (chỉ 1 loại)
 *  - upgradeLevels: số cấp nâng cấp VĨNH VIỄN của từng loại (mua ở cửa hàng)
 *
 * Kho KHÔNG tạo đối tượng Weapon (Weapon thuộc lõi gameobject, ở tầng trên). Để tạo vũ khí cho màn mới:
 *   Weapon.createPlayerWeapon(inventory.getSelectedWeapon(), inventory.getUpgradeLevel(inventory.getSelectedWeapon()))
 * Các hàm mua/nâng cấp kiểm tra đủ tiền rồi TRẢ VỀ số vàng phải trừ; nơi gọi (ShopService) trừ vàng của hồ sơ.
 */
public class WeaponInventory implements Saveable {

    private final Set<WeaponType> ownedWeapons = EnumSet.noneOf(WeaponType.class);
    private final Map<WeaponType, Integer> upgradeLevels = new EnumMap<>(WeaponType.class);
    private WeaponType selectedWeapon = WeaponType.POPCORN;

    /** Đầu game: sở hữu mọi vũ khí giá 0 (Hạt Ngô) và chọn luôn nó. */
    public WeaponInventory() {
        for (WeaponType t : WeaponType.values()) upgradeLevels.put(t, 0);
        ownedWeapons.add(WeaponType.POPCORN);
        if (GameData.get().isLoaded()) {
            for (WeaponType t : WeaponType.values()) {
                if (GameData.get().weapon(t).price() == 0) ownedWeapons.add(t);
            }
        }
    }

    // ===== TRUY VẤN =====

    public boolean isOwned(WeaponType t) { return ownedWeapons.contains(t); }

    public Set<WeaponType> getOwnedWeapons() { return Collections.unmodifiableSet(ownedWeapons); }

    public WeaponType getSelectedWeapon() { return selectedWeapon; }

    public int getUpgradeLevel(WeaponType t) { return upgradeLevels.get(t); }

    public boolean isMaxLevel(WeaponType t) {
        return getUpgradeLevel(t) >= GameData.get().rules().maxWeaponUpgradeLevel();
    }

    /** Giá nâng cấp lần tiếp theo: giá gốc x (cấp hiện tại + 1). */
    public int getUpgradeCost(WeaponType t) {
        return GameData.get().weapon(t).upgradeCostBase() * (getUpgradeLevel(t) + 1);
    }

    // ===== CỬA HÀNG =====

    /**
     * Mua vũ khí mới. Trả về số vàng phải trừ.
     * @throws NotEnoughCoinException nếu không đủ vàng
     * @throws IllegalStateException nếu đã sở hữu
     */
    public int buyWeapon(WeaponType t, int gold) throws NotEnoughCoinException {
        WeaponDef def = GameData.get().weapon(t);
        if (isOwned(t)) throw new IllegalStateException("Đã sở hữu " + def.nameVi());
        int cost = def.price();
        if (gold < cost) throw new NotEnoughCoinException(cost, gold);
        ownedWeapons.add(t);
        return cost;
    }

    /**
     * Nâng cấp VĨNH VIỄN một vũ khí đã sở hữu. Trả về số vàng phải trừ.
     * @throws NotEnoughCoinException nếu không đủ vàng
     * @throws IllegalStateException nếu chưa sở hữu hoặc đã tối đa
     */
    public int upgradeWeapon(WeaponType t, int gold) throws NotEnoughCoinException {
        String name = GameData.get().weapon(t).nameVi();
        if (!isOwned(t)) throw new IllegalStateException("Chưa sở hữu " + name);
        if (isMaxLevel(t)) throw new IllegalStateException(name + " đã đạt cấp tối đa");
        int cost = getUpgradeCost(t);
        if (gold < cost) throw new NotEnoughCoinException(cost, gold);
        upgradeLevels.put(t, getUpgradeLevel(t) + 1);
        return cost;
    }

    /** Chọn vũ khí mang vào màn (chỉ chọn được loại đã mua). */
    public void selectWeapon(WeaponType t) {
        if (!isOwned(t)) throw new IllegalStateException("Chưa sở hữu " + GameData.get().weapon(t).nameVi());
        selectedWeapon = t;
    }

    // ===== LƯU =====

    @Override
    public void toProperties(Properties p, String prefix) {
        p.setProperty(prefix + "owned", Util.join(ownedWeapons));
        p.setProperty(prefix + "selected", selectedWeapon.name());
        for (WeaponType t : WeaponType.values()) p.setProperty(prefix + "level." + t.name(), String.valueOf(upgradeLevels.get(t)));
    }

    @Override
    public void fromProperties(Properties p, String prefix) {
        ownedWeapons.clear();
        ownedWeapons.addAll(Util.enumListOf(p, prefix + "owned", WeaponType.class));
        ownedWeapons.add(WeaponType.POPCORN);
        int max = GameData.get().isLoaded() ? GameData.get().rules().maxWeaponUpgradeLevel() : Integer.MAX_VALUE;
        for (WeaponType t : WeaponType.values()) {
            upgradeLevels.put(t, Math.max(0, Math.min(max, Util.intOf(p, prefix + "level." + t.name(), 0))));
        }
        WeaponType sel = Util.enumOf(p, prefix + "selected", WeaponType.class, WeaponType.POPCORN);
        selectedWeapon = ownedWeapons.contains(sel) ? sel : WeaponType.POPCORN;
    }
}
