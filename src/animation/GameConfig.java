package animation;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Hằng số chung của game. Mọi nơi cần kích thước màn hình hoặc FPS đều lấy ở đây
 * (GameObject không còn import userinterface.GameFrame).
 * Thời gian trong game tính bằng frame (80 FPS), tốc độ tính bằng px/frame.
 */
public final class GameConfig {

    public static final int SCREEN_WIDTH = 1000;
    public static final int SCREEN_HEIGHT = 600;
    public static final int FPS = 80;
    public static final long FRAME_NANOS = 1_000_000_000L / FPS;

    /** Thư mục tài nguyên (tính từ thư mục chạy). Đổi được bằng -Dgachien.res=duong/dan. */
    public static final String RES_DIR = "res";
    /** Đường dẫn tương đối trong res/ tới các file dữ liệu. */
    public static final String DATA_DIR = "data";

    private GameConfig() { }

    /** Đường dẫn thật của một file trong res/. */
    public static Path resPath(String relativePath) {
        return Paths.get(System.getProperty("gachien.res", RES_DIR)).resolve(relativePath);
    }

    /** Đổi giây sang frame. */
    public static int secondsToFrames(float seconds) {
        return Math.round(seconds * FPS);
    }
}
