package animation;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Danh mục mọi sprite, nạp từ data/animations.csv. */
public final class SpriteCatalog {

    private static final Map<String, SpriteDef> defs = new LinkedHashMap<>();
    private static boolean loaded = false;

    private SpriteCatalog() { }

    public static synchronized void loadAll() {
        defs.clear();
        List<Map<String, String>> rows;
        try {
            rows = DataLoader.readCsv(GameConfig.DATA_DIR + "/animations.csv");
        } catch (IOException e) {
            throw new IllegalStateException("Không đọc được animations.csv: " + e.getMessage(), e);
        }
        for (Map<String, String> r : rows) {
            String id = r.get("id");
            try {
                defs.put(id, new SpriteDef(
                        id, r.get("file"),
                        Integer.parseInt(r.get("frames")),
                        Integer.parseInt(r.get("frame_w")), Integer.parseInt(r.get("frame_h")),
                        Integer.parseInt(r.get("delay")),
                        "1".equals(r.get("loop")), "1".equals(r.get("trim")),
                        Integer.parseInt(r.get("target_w")), Integer.parseInt(r.get("target_h")),
                        r.get("filter"), r.get("facing")));
            } catch (NumberFormatException ex) {
                throw new IllegalStateException("animations.csv dòng " + r.get(DataLoader.LINE_KEY)
                        + " (id=" + id + "): giá trị số không hợp lệ", ex);
            }
        }
        loaded = true;
    }

    private static void ensureLoaded() {
        if (!loaded) loadAll();
    }

    public static SpriteDef get(String id) {
        ensureLoaded();
        SpriteDef d = defs.get(id);
        if (d == null) throw new IllegalArgumentException("Không có sprite id: " + id);
        return d;
    }

    public static boolean has(String id) {
        ensureLoaded();
        return defs.containsKey(id);
    }

    public static Set<String> ids() {
        ensureLoaded();
        return defs.keySet();
    }
}
