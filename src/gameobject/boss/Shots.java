package gameobject.boss;

import gameobject.Projectile;
import java.util.ArrayList;
import java.util.List;

/** Tạo đạn của boss từ đầu nòng (giữa đáy thân). Đạn dùng sprite proj_popcorn nhuộm đỏ như đạn quái. */
final class Shots {

    static final double DOWN = Math.PI / 2;
    /** Góc giữa hai tia kề nhau của một loạt đạn quạt (radian, khoảng 11 độ). */
    static final double FAN_STEP = 0.19;
    private static final String SPRITE = "proj_popcorn";

    private Shots() { }

    static Projectile bullet(Boss b, double angle, float speed) {
        return new Projectile(b.getMuzzleX(), b.getMuzzleY(), b.getBulletDamage(), speed,
                (float) Math.cos(angle), (float) Math.sin(angle), false, SPRITE);
    }

    /** Loạt đạn quạt hướng xuống, count tia, đối xứng quanh trục dọc. */
    static List<Projectile> fan(Boss b, int count) {
        List<Projectile> out = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            double off = (i - (count - 1) / 2.0) * FAN_STEP;
            out.add(bullet(b, DOWN + off, b.getBulletSpeed()));
        }
        return out;
    }

    /** Một viên nhắm thẳng vào người chơi. */
    static Projectile aimed(Boss b) {
        double dx = b.player().getCenterX() - b.getMuzzleX();
        double dy = b.player().getCenterY() - b.getMuzzleY();
        double angle = (dx == 0 && dy == 0) ? DOWN : Math.atan2(dy, dx);
        return bullet(b, angle, b.getBulletSpeed());
    }
}
