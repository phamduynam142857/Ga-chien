package gameobject.profile;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/** Hàm phụ đọc giá trị từ Properties kiểu "không bao giờ ném lỗi": sai định dạng thì dùng giá trị mặc định. */
final class Util {

    private Util() { }

    static int intOf(Properties p, String key, int def) {
        String v = p.getProperty(key);
        if (v == null) return def;
        try { return Integer.parseInt(v.trim()); } catch (NumberFormatException e) { return def; }
    }

    static String strOf(Properties p, String key, String def) {
        return p.getProperty(key, def);
    }

    static <E extends Enum<E>> E enumOf(Properties p, String key, Class<E> type, E def) {
        String v = p.getProperty(key);
        if (v == null) return def;
        try { return Enum.valueOf(type, v.trim()); } catch (IllegalArgumentException e) { return def; }
    }

    /** Danh sách enum cách nhau dấu phẩy; tên không hợp lệ bị bỏ qua. */
    static <E extends Enum<E>> List<E> enumListOf(Properties p, String key, Class<E> type) {
        List<E> out = new ArrayList<>();
        String v = p.getProperty(key);
        if (v == null || v.isBlank()) return out;
        for (String s : v.split(",")) {
            try { out.add(Enum.valueOf(type, s.trim())); } catch (IllegalArgumentException ignored) { }
        }
        return out;
    }

    static List<Integer> intListOf(Properties p, String key) {
        List<Integer> out = new ArrayList<>();
        String v = p.getProperty(key);
        if (v == null || v.isBlank()) return out;
        for (String s : v.split(",")) {
            try { out.add(Integer.parseInt(s.trim())); } catch (NumberFormatException ignored) { }
        }
        return out;
    }

    static String join(Iterable<?> items) {
        StringBuilder sb = new StringBuilder();
        for (Object o : items) {
            if (sb.length() > 0) sb.append(',');
            sb.append(o);
        }
        return sb.toString();
    }
}
