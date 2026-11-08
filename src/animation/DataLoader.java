package animation;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Nạp / lưu thông tin của game (chỉ số cấu hình, dữ liệu lưu game) dưới dạng file .properties.
 * KHUNG: sau này SaveManager dùng lớp này để lưu vàng, vũ khí đã mua, cấp nâng cấp...
 */
public final class DataLoader {

    private DataLoader() { }

    /** Đọc file cấu hình nằm trong classpath (ví dụ "/data/enemies.properties"). */
    public static Properties loadResource(String resourcePath) {
        Properties props = new Properties();
        try (InputStream in = DataLoader.class.getResourceAsStream(resourcePath)) {
            if (in != null) props.load(in);
        } catch (IOException e) {
            System.err.println("Không đọc được " + resourcePath + ": " + e.getMessage());
        }
        return props;
    }

    /** Đọc file lưu game trên đĩa; file chưa có thì trả về Properties rỗng. */
    public static Properties loadFile(Path file) {
        Properties props = new Properties();
        if (!Files.exists(file)) return props;
        try (InputStream in = Files.newInputStream(file)) {
            props.load(in);
        } catch (IOException e) {
            System.err.println("Không đọc được " + file + ": " + e.getMessage());
        }
        return props;
    }

    /** Ghi dữ liệu lưu game ra đĩa. */
    public static void saveFile(Properties props, Path file) {
        try (OutputStream out = Files.newOutputStream(file)) {
            props.store(out, "Ga Chien save data");
        } catch (IOException e) {
            System.err.println("Không ghi được " + file + ": " + e.getMessage());
        }
    }
}
