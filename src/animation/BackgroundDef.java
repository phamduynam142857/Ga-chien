package animation;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Một dòng trong backgrounds.csv.
 * mode: static (vẽ đứng yên, scale về 1000x600 nếu lệch), cover (phủ kín rồi cắt phần dư ở giữa),
 *       loop_vertical (cuộn dọc lặp liền mạch với tốc độ scrollY px/frame).
 */
public record BackgroundDef(String id, String file, String mode, float scrollY, int layer) {

    private static Map<String, BackgroundDef> defs;

    public static synchronized BackgroundDef get(String id) {
        if (defs == null) load();
        BackgroundDef d = defs.get(id);
        if (d == null) throw new IllegalArgumentException("Không có nền id: " + id);
        return d;
    }

    /** Mọi nền khai báo trong backgrounds.csv (dùng để nạp trước ở màn Loading). */
    public static synchronized java.util.Collection<BackgroundDef> all() {
        if (defs == null) load();
        return java.util.List.copyOf(defs.values());
    }

    private static void load() {
        defs = new HashMap<>();
        try {
            List<Map<String, String>> rows = DataLoader.readCsv(GameConfig.DATA_DIR + "/backgrounds.csv");
            for (Map<String, String> r : rows) {
                defs.put(r.get("id"), new BackgroundDef(r.get("id"), r.get("file"), r.get("mode"),
                        Float.parseFloat(r.get("scroll_y_per_frame")), Integer.parseInt(r.get("layer"))));
            }
        } catch (IOException | NumberFormatException e) {
            throw new IllegalStateException("Không đọc được backgrounds.csv: " + e.getMessage(), e);
        }
    }
}
