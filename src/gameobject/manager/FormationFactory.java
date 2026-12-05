package gameobject.manager;

import gameobject.type.FormationType;
import java.util.ArrayList;
import java.util.List;

/**
 * Sinh danh sách "ô xuất hiện" (cột x, độ trễ tính bằng frame) cho một đội hình.
 * x là cạnh trái của quái. Quái luôn xuất hiện phía trên mép màn hình rồi tự bay xuống.
 */
public final class FormationFactory {

    /** Một vị trí xuất hiện: cột x và số frame chờ kể từ lúc wave bắt đầu. */
    public record Slot(float x, int delay) { }

    private static final float MIN_X = 40f;
    private static final float MAX_X = 890f;
    private static final float CENTER_X = 465f;
    private static final int ROW_SIZE = 8;

    private FormationFactory() { }

    public static List<Slot> slots(FormationType f, int count) {
        List<Slot> out = new ArrayList<>();
        for (int i = 0; i < count; i++) out.add(slot(f, i, count));
        return out;
    }

    private static Slot slot(FormationType f, int i, int count) {
        switch (f) {
            case V_SHAPE: {                    // quái đầu ở giữa, hai cánh xếp sau
                int k = (i + 1) / 2;
                float side = (i == 0) ? 0 : (i % 2 == 1 ? -1 : 1);
                return clamp(CENTER_X + side * k * 70f, k * 20);
            }
            case V_INVERTED: {                 // hai cánh xuống trước, quái giữa xuống sau
                int k = (i + 1) / 2;
                int maxK = (count + 1) / 2;
                float side = (i == 0) ? 0 : (i % 2 == 1 ? -1 : 1);
                return clamp(CENTER_X + side * k * 70f, (maxK - k) * 20);
            }
            case STAGGERED:                    // so le: hai làn xen kẽ
                return clamp(100f + (i % 2) * 500f + ((i / 2) % 4) * 60f, i * 25);
            case PINCER: {                     // gọng kìm: từ hai mép ép vào
                int step = (i / 2) % 4;
                return clamp(i % 2 == 0 ? MIN_X + step * 70f : MAX_X - step * 70f, (i / 2) * 30);
            }
            case TWO_WINGS: {                  // hai cánh: nửa đầu cánh trái, nửa sau cánh phải
                int half = (count + 1) / 2;
                boolean left = i < half;
                int j = left ? i : i - half;
                return clamp(left ? MIN_X + (j % 4) * 75f : MAX_X - (j % 4) * 75f, (j / 4) * 40);
            }
            case MULTI_ROW: {                  // nhiều tầng, mỗi tầng 4 quái
                int row = i / 4;
                int inRow = Math.min(4, count - row * 4);
                return clamp(evenly(i % 4, inRow), row * 100);
            }
            case SHIELD:                       // khối chặt ở giữa
                return clamp(CENTER_X - 150f + (i % 4) * 75f, (i / 4) * 30);
            case ROW:
            default: {                         // hàng ngang, tối đa 8 quái mỗi hàng
                int row = i / ROW_SIZE;
                int inRow = Math.min(ROW_SIZE, count - row * ROW_SIZE);
                return clamp(evenly(i % ROW_SIZE, inRow), row * 120);
            }
        }
    }

    private static float evenly(int col, int inRow) {
        float width = MAX_X - MIN_X;
        return MIN_X + (col + 0.5f) * (width / inRow) - 31f;
    }

    private static Slot clamp(float x, int delay) {
        return new Slot(Math.max(20f, Math.min(MAX_X, x)), delay);
    }
}
