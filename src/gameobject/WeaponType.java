package gameobject;

/**
 * Các loại vũ khí CỐ ĐỊNH trong game. Mỗi loại có chỉ số riêng:
 *  - damage, fireRate (số FRAME giữa 2 lần bắn, 80 FPS), projectileSpeed (pixel/frame)
 *  - playerOnly: chỉ người chơi được dùng
 *  - upgradeDamage: sát thương cộng thêm mỗi cấp; upgradeFireRateFactor: hệ số nhân fireRate mỗi cấp (< 1 = nhanh hơn)
 *  - price: giá mua (0 = có sẵn); upgradeCost: giá nâng cấp vĩnh viễn lần đầu (các lần sau đắt dần)
 *  - behavior: hành vi đặc biệt của đạn
 *
 * LƯU Ý: các con số chỉ là giá trị tạm, chỉnh lại khi cân bằng game. fireRate càng NHỎ thì bắn càng NHANH.
 */
public enum WeaponType {

    //               tên               dame fireRate  tốc độ đạn  chỉ người chơi  +dame  hệ số    giá mua  giá nâng  hành vi
    POPCORN        ("Hạt Ngô",          10,   20f,     10f,        false,           2,    0.90f,       0,     100,    ProjectileBehavior.NORMAL),
    BOMB_EGG       ("Trứng Nổ",         40,   72f,      6f,        false,          10,    0.95f,     500,     250,    ProjectileBehavior.EXPLOSIVE),
    SONIC_BEAM     ("Tia Gáy",          20,   40f,     12f,        false,           5,    0.93f,     800,     200,    ProjectileBehavior.PIERCING),
    ROCKET_FEATHER ("Lông Vũ Tên Lửa",  25,   48f,      9f,        false,           6,    0.93f,    1200,     300,    ProjectileBehavior.HOMING),
    LEMON_LEAF     ("Lá Chanh",         60,   10f,     14f,        true,           12,    0.97f,    3000,     600,    ProjectileBehavior.NORMAL);

    private final String name;
    private final int damage;
    private final float fireRate;
    private final float projectileSpeed;
    private final boolean playerOnly;
    private final int upgradeDamage;
    private final float upgradeFireRateFactor;
    private final int price;
    private final int upgradeCost;
    private final ProjectileBehavior behavior;

    WeaponType(String name, int damage, float fireRate, float projectileSpeed, boolean playerOnly,
               int upgradeDamage, float upgradeFireRateFactor, int price, int upgradeCost,
               ProjectileBehavior behavior) {
        this.name = name;
        this.damage = damage;
        this.fireRate = fireRate;
        this.projectileSpeed = projectileSpeed;
        this.playerOnly = playerOnly;
        this.upgradeDamage = upgradeDamage;
        this.upgradeFireRateFactor = upgradeFireRateFactor;
        this.price = price;
        this.upgradeCost = upgradeCost;
        this.behavior = behavior;
    }

    public String getName() { return name; }
    public int getDamage() { return damage; }
    public float getFireRate() { return fireRate; }
    public float getProjectileSpeed() { return projectileSpeed; }
    public boolean isPlayerOnly() { return playerOnly; }
    public int getUpgradeDamage() { return upgradeDamage; }
    public float getUpgradeFireRateFactor() { return upgradeFireRateFactor; }
    public int getPrice() { return price; }
    public int getUpgradeCost() { return upgradeCost; }
    public ProjectileBehavior getBehavior() { return behavior; }
}
