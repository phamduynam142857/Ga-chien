package gameobject;

/**
 * Các loại vũ khí CỐ ĐỊNH trong game. Mỗi loại có sát thương, tốc độ bắn (fireRate),
 * tốc độ đạn khác nhau và cờ playerOnly (chỉ người chơi được dùng, boss/quái không dùng).
 * Kho vũ khí / cửa hàng chỉ cần lưu WeaponType; trước khi vào màn chơi, người chơi chọn 1 loại
 * rồi tạo vũ khí bằng: new Weapon(WeaponType.POPCORN, true).
 *
 * LƯU Ý: các con số dưới đây chỉ là giá trị tạm, bạn chỉnh lại khi cân bằng game.
 * fireRate càng NHỎ thì bắn càng NHANH.
 */
public enum WeaponType {

    //               tên              sát thương  fireRate(ms)  tốc độ đạn  chỉ người chơi
    POPCORN        ("Hạt Ngô",            10,        250,         10f,        false),  // bắn nhanh, yếu
    BOMB_EGG       ("Trứng Nổ",           40,        900,          6f,        false),  // bắn chậm, mạnh
    SONIC_BEAM     ("Tia Gáy",            20,        500,         12f,        false),  // vừa, đạn nhanh
    ROCKET_FEATHER ("Lông Vũ Tên Lửa",   25,        600,          9f,        false),  // vừa
    LEMON_LEAF     ("Lá Chanh",           60,        120,         14f,        true);   // nhanh nhất, mạnh nhất, CHỈ người chơi

    private final String name;
    private final int damage;
    private final long fireRate;
    private final float projectileSpeed;
    private final boolean playerOnly;

    WeaponType(String name, int damage, long fireRate, float projectileSpeed, boolean playerOnly) {
        this.name = name;
        this.damage = damage;
        this.fireRate = fireRate;
        this.projectileSpeed = projectileSpeed;
        this.playerOnly = playerOnly;
    }

    public String getName() { return name; }
    public int getDamage() { return damage; }
    public long getFireRate() { return fireRate; }
    public float getProjectileSpeed() { return projectileSpeed; }

    /** true = chỉ người chơi được dùng (quái/boss không được cầm). */
    public boolean isPlayerOnly() { return playerOnly; }
}
