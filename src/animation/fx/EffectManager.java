package animation.fx;

import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

/** Danh sách hiệu ứng đang chạy của một ván. Hiệu ứng nào xong thì tự bị xóa. */
public class EffectManager {

    private final List<Effect> effects = new ArrayList<>();

    public void add(Effect e) { effects.add(e); }

    public void update() {
        for (Effect e : effects) e.update();
        effects.removeIf(Effect::isFinished);
    }

    public void render(Graphics2D g) {
        for (Effect e : effects) e.render(g);
    }

    /** Tổng độ lệch của mọi hiệu ứng rung đang chạy. PlayScreen dịch gốc tọa độ khi vẽ thế giới. */
    public int getShakeOffsetX() {
        int sum = 0;
        for (Effect e : effects) if (e instanceof ScreenShake s) sum += s.getOffsetX();
        return sum;
    }

    public int getShakeOffsetY() {
        int sum = 0;
        for (Effect e : effects) if (e instanceof ScreenShake s) sum += s.getOffsetY();
        return sum;
    }

    public int size() { return effects.size(); }

    public void clear() { effects.clear(); }
}
