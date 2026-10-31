package gameobject.item;

import java.util.Random;

public class ItemFactory {
    private static final Random random = new Random();

    /** Gọi khi quái chết. Trả về null nếu không rơi gì. */
    public static Item createRandom(float x, float y) {
        if (random.nextInt(100) >= 30) return null;   // 30% có rơi đồ

        int r = random.nextInt(100);
        if (r < 40) return new Coin(x, y);            // 40% xu
        if (r < 65) return new Paddy(x, y);           // 25% thóc
        if (r < 80) return new RedWorm(x, y);         // 15% sâu đỏ
        if (r < 92) return new StrawShield(x, y);     // 12% khiên rơm
        return new Star(x, y);                        //  8% ngôi sao
    }
}
