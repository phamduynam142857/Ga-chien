package animation;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;

/**
 * Đọc/ghi file dữ liệu thô (CSV, properties, văn bản). Không biết gì về lớp game:
 * chỉ trả về chuỗi, việc biến thành đối tượng do gameobject.data làm.
 * Tất cả file là UTF-8. Ưu tiên đọc từ thư mục res/ trên đĩa, không có thì thử trong classpath (khi đóng jar).
 */
public final class DataLoader {

    /** Khóa đặc biệt trong mỗi dòng CSV: số dòng trong file (dùng để báo lỗi). */
    public static final String LINE_KEY = "_line";

    private DataLoader() { }

    // ===== MỞ FILE TRONG res/ =====

    public static InputStream open(String relativePath) throws IOException {
        Path file = GameConfig.resPath(relativePath);
        if (Files.isRegularFile(file)) {
            return Files.newInputStream(file);
        }
        InputStream in = DataLoader.class.getResourceAsStream("/" + GameConfig.RES_DIR + "/" + relativePath);
        if (in != null) return in;
        throw new FileNotFoundException("Không tìm thấy tài nguyên: " + file.toAbsolutePath());
    }

    public static boolean exists(String relativePath) {
        if (Files.isRegularFile(GameConfig.resPath(relativePath))) return true;
        return DataLoader.class.getResource("/" + GameConfig.RES_DIR + "/" + relativePath) != null;
    }

    // ===== ĐỌC =====

    public static List<String> readLines(String relativePath) throws IOException {
        try (BufferedReader r = new BufferedReader(new InputStreamReader(open(relativePath), StandardCharsets.UTF_8))) {
            List<String> lines = new ArrayList<>();
            String line;
            boolean first = true;
            while ((line = r.readLine()) != null) {
                if (first && !line.isEmpty() && line.charAt(0) == '\uFEFF') line = line.substring(1); // bỏ BOM
                first = false;
                lines.add(line);
            }
            return lines;
        }
    }

    /**
     * Đọc CSV có dòng tiêu đề. Mỗi dòng trả về là Map (giữ đúng thứ tự cột) từ tên cột sang giá trị.
     * Hỗ trợ dấu ngoặc kép để chứa dấu phẩy. Bỏ qua dòng trống. Không hỗ trợ ô xuống dòng.
     */
    public static List<Map<String, String>> readCsv(String relativePath) throws IOException {
        List<String> lines = readLines(relativePath);
        List<Map<String, String>> rows = new ArrayList<>();
        if (lines.isEmpty()) return rows;
        List<String> header = parseCsvLine(lines.get(0));
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.trim().isEmpty()) continue;
            List<String> cells = parseCsvLine(line);
            Map<String, String> row = new LinkedHashMap<>();
            for (int c = 0; c < header.size(); c++) {
                row.put(header.get(c).trim(), c < cells.size() ? cells.get(c).trim() : "");
            }
            row.put(LINE_KEY, String.valueOf(i + 1));
            rows.add(row);
        }
        return rows;
    }

    public static Properties readProperties(String relativePath) throws IOException {
        try (Reader r = new InputStreamReader(open(relativePath), StandardCharsets.UTF_8)) {
            Properties p = new Properties();
            p.load(r);
            return p;
        }
    }

    /** Đọc file properties ở đường dẫn bất kỳ (dùng cho file lưu game ngoài res/). */
    public static Properties readPropertiesFile(Path file) throws IOException {
        try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            Properties p = new Properties();
            p.load(r);
            return p;
        }
    }

    /**
     * Ghi file properties theo thứ tự khóa, ghi ra tệp tạm rồi đổi tên để file cũ không bị hỏng
     * nếu tắt game đột ngột giữa chừng.
     */
    public static void writePropertiesFile(Properties props, Path file) throws IOException {
        Path dir = file.toAbsolutePath().getParent();
        if (dir != null) Files.createDirectories(dir);
        Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<Object, Object> e : new TreeMap<>(props).entrySet()) {
            sb.append(e.getKey()).append('=').append(escapeValue(String.valueOf(e.getValue()))).append('\n');
        }
        Files.writeString(tmp, sb.toString(), StandardCharsets.UTF_8);
        try {
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (java.nio.file.AtomicMoveNotSupportedException ex) {
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    // ===== NỘI BỘ =====

    private static String escapeValue(String v) {
        return v.replace("\\", "\\\\").replace("\n", "\\n").replace("\r", "\\r");
    }

    /** Tách một dòng CSV theo dấu phẩy, tôn trọng dấu ngoặc kép. */
    static List<String> parseCsvLine(String line) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') { cur.append('"'); i++; }
                    else inQuotes = false;
                } else {
                    cur.append(ch);
                }
            } else if (ch == '"') {
                inQuotes = true;
            } else if (ch == ',') {
                out.add(cur.toString());
                cur.setLength(0);
            } else {
                cur.append(ch);
            }
        }
        out.add(cur.toString());
        return out;
    }
}
