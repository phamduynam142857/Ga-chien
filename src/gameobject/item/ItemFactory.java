package gameobject.item;

import gameobject.type.ItemType;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Nhà máy tạo vật phẩm theo loại. Việc quyết định rơi gì, bao nhiêu nằm ở DropManager. */
public final class ItemFactory {

    private static final Random RANDOM = new Random();

    private ItemFactory() { }

    public static Item create(ItemType type, float centerX, float centerY) {
        return switch (type) {
            case COIN -> new Coin(centerX, centerY);
            case PADDY -> new Paddy(centerX, centerY);
            case RED_WORM -> new RedWorm(centerX, centerY);
            case STRAW_SHIELD -> new StrawShield(centerX, centerY);
            case STAR -> new Star(centerX, centerY);
        };
    }

    /** Tạo count vật phẩm cùng loại, tỏa nhẹ quanh điểm (cx, cy) với bán kính spread để không chồng lên nhau. */
    public static List<Item> createMany(ItemType type, float cx, float cy, int count, float spread) {
        List<Item> out = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            if (count == 1) {
                out.add(create(type, cx, cy));
            } else {
                double a = RANDOM.nextDouble() * Math.PI * 2;
                double r = spread * Math.sqrt(RANDOM.nextDouble());
                out.add(create(type, cx + (float) (Math.cos(a) * r), cy + (float) (Math.sin(a) * r)));
            }
        }
        return out;
    }
}
