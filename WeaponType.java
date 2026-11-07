package gameobject;

/**
 * Các loại vũ khí CỐ ĐỊNH trong game. Mỗi loại có chỉ số riêng:
 *  - sát thương, tốc độ bắn (fireRate), tốc độ đạn
 *  - playerOnly: chỉ người chơi được dùng (boss/quái không dùng)
 *  - upgradeDamage: mỗi lần nâng cấp được cộng thêm bao nhiêu sát thương
 *  - upgradeFireRateFactor: mỗi lần nâng cấp fireRate nhân với hệ số này (< 1 = bắn nhanh hơn)
 *  - price: giá mua vũ khí ở cửa hàng (0 = có sẵn từ đầu game)
 *  - upgradeCost: giá nâng cấp vĩnh viễn ở cửa hàng cho lần đầu (các lần sau đắt dần, xem WeaponInventory)
 *
 * Kho vũ khí / cửa hàng chỉ cần lưu WeaponType; trước khi vào màn chơi, người chơi chọn 1 loại
 * rồi tạo vũ khí bằng WeaponInventory.createSelectedWeapon().
 *
 * LƯU Ý: các con số dưới đây chỉ là giá trị tạm, bạn chỉnh lại khi cân bằng game.
 * fireRate càng NHỎ thì bắn càng NHANH.
 */
public enum WeaponType {

    //               tên              dame  fireRate  tốc độ đạn  chỉ người chơi  +dame/nâng  hệ số fireRate  giá mua  giá nâng (lần đầu)
    POPCORN        ("Hạt Ngô",          10,    250,      10f,        false,           2,        0.90f,           0,        100),  // có sẵn từ đầu
    BOMB_EGG       ("Trứng Nổ",         40,    900,       6f,        false,          10,        0.95f,         500,        250),
    SONIC_BEAM     ("Tia Gáy",          20,    500,      12f,        false,           5,        0.93f,         800,        200),
    ROCKET_FEATHER ("Lông Vũ Tên Lửa", 25,    600,       9f,        false,           6,        0.93f,        1200,        300),
    LEMON_LEAF     ("Lá Chanh",         60,    120,      14f,        true,           12,        0.97f,        3000,        600);  // nhanh nhất, mạnh nhất, CHỈ người chơi

    private final String name;
    private final int damage;
    private final long fireRate;
    private final float projectileSpeed;
    private final boolean playerOnly;
    private final int upgradeDamage;
    private final float upgradeFireRateFactor;
    private final int price;
    private final int upgradeCost;

    WeaponType(String name, int damage, long fireRate, float projectileSpeed, boolean playerOnly,
               int upgradeDamage, float upgradeFireRateFactor, int price, int upgradeCost) {
        this.name = name;
        this.damage = damage;
        this.fireRate = fireRate;
        this.projectileSpeed = projectileSpeed;
        this.playerOnly = playerOnly;
        this.upgradeDamage = upgradeDamage;
        this.upgradeFireRateFactor = upgradeFireRateFactor;
        this.price = price;
        this.upgradeCost = upgradeCost;
    }

    public String getName() { return name; }
    public int getDamage() { return damage; }
    public long getFireRate() { return fireRate; }
    public float getProjectileSpeed() { return projectileSpeed; }

    /** true = chỉ người chơi được dùng (quái/boss không được cầm). */
    public boolean isPlayerOnly() { return playerOnly; }

    /** Sát thương cộng thêm mỗi lần nâng cấp của loại vũ khí này. */
    public int getUpgradeDamage() { return upgradeDamage; }

    /** Hệ số nhân fireRate mỗi lần nâng cấp (ví dụ 0.9 = thời gian chờ giảm 10%). */
    public float getUpgradeFireRateFactor() { return upgradeFireRateFactor; }

    /** Giá mua vũ khí ở cửa hàng (0 = có sẵn). */
    public int getPrice() { return price; }

    /** Giá nâng cấp vĩnh viễn cho lần đầu tiên. */
    public int getUpgradeCost() { return upgradeCost; }
}
