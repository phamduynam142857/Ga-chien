package animation;

/**
 * Hằng số cấu hình CHUNG của toàn game (kích thước màn hình, FPS, đường dẫn tài nguyên).
 * Đặt ở package animation (tầng thấp nhất) để userinterface và gameobject cùng dùng
 * mà không tạo phụ thuộc vòng giữa các package.
 *
 * Quy ước: mọi thời gian trong game (hồi chiêu, buff, bất tử...) tính theo FRAME, với FPS = 80.
 */
public final class GameConfig {

    public static final int SCREEN_WIDTH = 1000;
    public static final int SCREEN_HEIGHT = 600;

    /** Số khung hình mỗi giây. */
    public static final int FPS = 80;

    /** Thời lượng một frame (nano giây), dùng cho vòng lặp game. */
    public static final long FRAME_NANOS = 1_000_000_000L / FPS;

    /** Thư mục tài nguyên (ảnh, dữ liệu) trong classpath. */
    public static final String ASSET_DIR = "/assets/";

    /** Đổi giây sang số frame (ví dụ 15 giây = 1200 frame). */
    public static int secondsToFrames(float seconds) {
        return Math.round(seconds * FPS);
    }

    private GameConfig() { }
}
