package animation;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Nạp và lưu đệm (cache) hình ảnh từ thư mục tài nguyên (GameConfig.ASSET_DIR).
 * Thiếu file thì trả về null (không ném lỗi) để game vẫn chạy bằng hình dự phòng.
 */
public final class AssetLoader {

    private static final Map<String, BufferedImage> cache = new HashMap<>();
    /** Dấu hiệu "file không tồn tại" để không phải thử đọc lại mỗi lần. */
    private static final BufferedImage MISSING = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);

    private AssetLoader() { }

    /** @return ảnh, hoặc null nếu không tìm thấy / không đọc được. */
    public static synchronized BufferedImage loadImage(String fileName) {
        BufferedImage cached = cache.get(fileName);
        if (cached != null) return cached == MISSING ? null : cached;

        BufferedImage image = null;
        try (InputStream in = AssetLoader.class.getResourceAsStream(GameConfig.ASSET_DIR + fileName)) {
            if (in != null) image = ImageIO.read(in);
        } catch (IOException e) {
            System.err.println("Không đọc được ảnh " + fileName + ": " + e.getMessage());
        }
        cache.put(fileName, image != null ? image : MISSING);
        return image;
    }

    /**
     * Nạp chuỗi ảnh đặt tên prefix_0.png, prefix_1.png, ...
     * @return mảng ảnh; mảng rỗng nếu thiếu bất kỳ ảnh nào.
     */
    public static BufferedImage[] loadFrames(String prefix, int count) {
        BufferedImage[] frames = new BufferedImage[count];
        for (int i = 0; i < count; i++) {
            frames[i] = loadImage(prefix + "_" + i + ".png");
            if (frames[i] == null) return new BufferedImage[0];
        }
        return frames;
    }

    /** Cắt một sprite sheet thành các khung có kích thước cố định (từ trái sang phải, trên xuống dưới). */
    public static BufferedImage[] sliceSheet(BufferedImage sheet, int frameWidth, int frameHeight) {
        if (sheet == null) return new BufferedImage[0];
        int cols = sheet.getWidth() / frameWidth;
        int rows = sheet.getHeight() / frameHeight;
        BufferedImage[] frames = new BufferedImage[cols * rows];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                frames[r * cols + c] = sheet.getSubimage(c * frameWidth, r * frameHeight, frameWidth, frameHeight);
            }
        }
        return frames;
    }
}
