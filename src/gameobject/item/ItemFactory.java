package gameobject.item;

import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

/**
 * NƠI DUY NHẤT quyết định vật phẩm rơi (Factory). Mỗi loại quái có thể có bảng tỉ lệ riêng (DropTable).
 * Gọi khi quái chết (qua Enemy.dropItem()); trả về null nếu không rơi gì.
 */
public class ItemFactory {

    private static final Random random = new Random();

    /** Bảng tỉ lệ rơi: xác suất có rơi đồ (%) + trọng số của từng loại. */
    public static class DropTable {
        private final int dropChancePercent;
        private final Map<ItemType, Integer> weights = new EnumMap<>(ItemType.class);

        public DropTable(int dropChancePercent) {
            this.dropChancePercent = dropChancePercent;
        }

        /** Thêm một loại với trọng số weight (trọng số càng lớn càng dễ rơi). Trả về chính nó để nối chuỗi. */
        public DropTable add(ItemType type, int weight) {
            weights.put(type, weight);
            return this;
        }
    }

    /** Bảng mặc định: 30% có rơi đồ; trong đó 40% xu, 25% thóc, 15% sâu đỏ, 12% khiên, 8% ngôi sao. */
    public static final DropTable DEFAULT_TABLE = new DropTable(30)
            .add(ItemType.COIN, 40)
            .add(ItemType.PADDY, 25)
            .add(ItemType.RED_WORM, 15)
            .add(ItemType.STRAW_SHIELD, 12)
            .add(ItemType.STAR, 8);

    private ItemFactory() { }

    public static Item createRandom(float x, float y) {
        return createRandom(x, y, DEFAULT_TABLE);
    }

    /** Tung xúc xắc theo bảng tỉ lệ. @return Item mới hoặc null nếu không rơi gì. */
    public static Item createRandom(float x, float y, DropTable table) {
        if (table.weights.isEmpty() || random.nextInt(100) >= table.dropChancePercent) return null;

        int total = 0;
        for (int w : table.weights.values()) total += w;
        int roll = random.nextInt(total);
        for (Map.Entry<ItemType, Integer> entry : table.weights.entrySet()) {
            roll -= entry.getValue();
            if (roll < 0) return create(entry.getKey(), x, y);
        }
        return null;
    }

    /** Tạo trực tiếp một loại vật phẩm tại tâm (x, y). */
    public static Item create(ItemType type, float x, float y) {
        return switch (type) {
            case COIN -> new Coin(x, y);
            case PADDY -> new Paddy(x, y);
            case RED_WORM -> new RedWorm(x, y);
            case STRAW_SHIELD -> new StrawShield(x, y);
            case STAR -> new Star(x, y);
        };
    }
}
