package gameobject.profile;

import animation.DataLoader;
import gameobject.data.GameData;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

/**
 * Nạp/lưu PlayerProfile. File mặc định: ${user.home}/.ga_chien/save.properties (tên thư mục và file
 * lấy từ rules.properties). Ghi bằng tệp tạm rồi đổi tên (xem DataLoader.writePropertiesFile).
 * File hỏng thì đổi tên thành .bak, tạo hồ sơ mới và để lại cảnh báo trong getLastWarning().
 */
public class SaveManager {

    private final Path saveFile;
    private String lastWarning = null;

    /** Đường dẫn mặc định, hoặc đường dẫn trong -Dgachien.save=... (dùng khi kiểm thử để không đụng file lưu thật). */
    public SaveManager() {
        this(defaultPath());
    }

    private static Path defaultPath() {
        String override = System.getProperty("gachien.save");
        if (override != null && !override.isBlank()) return Paths.get(override);
        return Paths.get(System.getProperty("user.home"), GameData.get().rules().saveDir(), GameData.get().rules().saveFile());
    }

    /** Dùng đường dẫn riêng (cho kiểm thử). */
    public SaveManager(Path saveFile) { this.saveFile = saveFile; }

    public Path getSaveFile() { return saveFile; }

    public boolean exists() { return Files.isRegularFile(saveFile); }

    /** Cảnh báo của lần nạp gần nhất (null nếu bình thường). Giao diện có thể hiện một dòng ở Menu. */
    public String getLastWarning() { return lastWarning; }

    public PlayerProfile load() {
        lastWarning = null;
        if (!exists()) return PlayerProfile.createDefault();
        try {
            Properties p = DataLoader.readPropertiesFile(saveFile);
            PlayerProfile profile = PlayerProfile.createDefault();
            profile.fromProperties(p, "");
            return profile;
        } catch (IOException | RuntimeException e) {
            Path bak = saveFile.resolveSibling(saveFile.getFileName() + ".bak");
            try {
                Files.move(saveFile, bak, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ignored) { }
            lastWarning = "File lưu bị hỏng, đã giữ bản sao .bak và tạo hồ sơ mới (" + e.getMessage() + ")";
            return PlayerProfile.createDefault();
        }
    }

    /**
     * Cất bản sao file lưu hiện tại thành "<tên file>.old" (ghi đè bản .old trước đó) để còn gỡ lại nếu lỡ xóa tiến trình.
     * Trả đường dẫn bản sao, hoặc null nếu chưa có file lưu hoặc không sao chép được.
     */
    public Path backupToOld() {
        if (!exists()) return null;
        Path old = saveFile.resolveSibling(saveFile.getFileName() + ".old");
        try {
            Files.copy(saveFile, old, StandardCopyOption.REPLACE_EXISTING);
            return old;
        } catch (IOException e) {
            lastWarning = "Không sao lưu được file lưu cũ: " + e.getMessage();
            return null;
        }
    }

    /** Lưu hồ sơ. Trả false (và ghi cảnh báo) nếu không ghi được, game vẫn chạy tiếp. */
    public boolean save(PlayerProfile profile) {
        try {
            Properties p = new Properties();
            profile.toProperties(p, "");
            DataLoader.writePropertiesFile(p, saveFile);
            return true;
        } catch (IOException e) {
            lastWarning = "Không lưu được game: " + e.getMessage();
            return false;
        }
    }
}
