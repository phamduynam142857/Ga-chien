package animation;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import javax.imageio.ImageIO;

/**
 * Nạp và xử lý ảnh MỘT LẦN rồi lưu cache (không scale mỗi frame lúc vẽ).
 *
 * Quy trình cho mỗi sprite (theo animations.csv):
 *  1. cắt sheet thành các khung theo frameW x frameH
 *  2. trim: cắt viền trong suốt bằng hộp bao CHUNG của mọi khung (các khung dùng cùng một hộp, không bị giật)
 *  3. xoay: ảnh quay "left" được xoay 90 độ thuận chiều kim đồng hồ để hướng lên (súng Trứng Nổ)
 *  4. scale về targetW x targetH, giữ tỉ lệ, căn giữa
 * Thiếu file thì dùng ô hồng-đen và ghi log, game không bị lỗi.
 */
public final class AssetLoader {

    private static final Map<String, BufferedImage[]> spriteCache = new HashMap<>();
    private static final Map<String, BufferedImage> imageCache = new HashMap<>();
    private static final Set<String> warned = new HashSet<>();

    private AssetLoader() { }

    // ===== SPRITE =====

    public static synchronized BufferedImage[] loadSprite(String id) {
        BufferedImage[] cached = spriteCache.get(id);
        if (cached != null) return cached;
        SpriteDef d = SpriteCatalog.get(id);
        BufferedImage[] frames;
        try {
            BufferedImage sheet = readImage(d.file());
            frames = buildFrames(sheet, d);
        } catch (IOException | RuntimeException e) {
            warnOnce(id, "Không nạp được sprite '" + id + "' (" + d.file() + "): " + e.getMessage());
            frames = new BufferedImage[Math.max(1, d.frames())];
            for (int i = 0; i < frames.length; i++) frames[i] = placeholder(d.targetW(), d.targetH());
        }
        spriteCache.put(id, frames);
        return frames;
    }

    /** Sprite nhuộm đỏ: dùng tạm cho đạn quái/boss (lấy từ đạn Hạt Ngô xanh). */
    public static synchronized BufferedImage[] loadSpriteTintedRed(String id) {
        String key = id + "#red";
        BufferedImage[] cached = spriteCache.get(key);
        if (cached != null) return cached;
        BufferedImage[] src = loadSprite(id);
        BufferedImage[] out = new BufferedImage[src.length];
        for (int i = 0; i < src.length; i++) out[i] = tintRed(src[i]);
        spriteCache.put(key, out);
        return out;
    }

    /** Nạp trước toàn bộ sprite (dùng ở màn Loading). Trả về số sprite đã nạp. */
    public static int preloadAll() {
        int n = 0;
        for (String id : SpriteCatalog.ids()) { loadSprite(id); n++; }
        return n;
    }

    /** Nạp trước một phần của danh mục sprite (part từ 0 đến parts-1) để màn Loading chia nhỏ thành nhiều bước. */
    public static int preloadPart(int part, int parts) {
        List<String> ids = new ArrayList<>(SpriteCatalog.ids());
        int from = ids.size() * part / parts, to = ids.size() * (part + 1) / parts;
        for (int i = from; i < to; i++) loadSprite(ids.get(i));
        return to - from;
    }

    public static synchronized void clearCache() {
        spriteCache.clear();
        imageCache.clear();
    }

    // ===== ẢNH LẺ (nền, ...) =====

    /** Ảnh gốc, không xử lý. Thiếu file thì trả ô hồng-đen cỡ màn hình. */
    public static synchronized BufferedImage loadImage(String relativePath) {
        BufferedImage cached = imageCache.get(relativePath);
        if (cached != null) return cached;
        BufferedImage img;
        try {
            img = readImage(relativePath);
        } catch (IOException e) {
            warnOnce(relativePath, "Không nạp được ảnh '" + relativePath + "': " + e.getMessage());
            img = placeholder(GameConfig.SCREEN_WIDTH, GameConfig.SCREEN_HEIGHT);
        }
        imageCache.put(relativePath, img);
        return img;
    }

    // ===== XỬ LÝ ẢNH =====

    private static BufferedImage readImage(String relativePath) throws IOException {
        try (InputStream in = DataLoader.open(relativePath)) {
            BufferedImage img = ImageIO.read(in);
            if (img == null) throw new IOException("định dạng ảnh không đọc được");
            return toArgb(img);
        }
    }

    private static BufferedImage[] buildFrames(BufferedImage sheet, SpriteDef d) {
        int n = d.frames();
        if (sheet.getWidth() < n * d.frameW() || sheet.getHeight() < d.frameH()) {
            throw new IllegalArgumentException("sheet " + sheet.getWidth() + "x" + sheet.getHeight()
                    + " không đủ cho " + n + " khung " + d.frameW() + "x" + d.frameH());
        }
        BufferedImage[] frames = new BufferedImage[n];
        for (int i = 0; i < n; i++) {
            frames[i] = copy(sheet.getSubimage(i * d.frameW(), 0, d.frameW(), d.frameH()));
        }
        if (d.trim()) frames = trimUnion(frames);
        if ("left".equalsIgnoreCase(d.facing())) {
            for (int i = 0; i < n; i++) frames[i] = rotateClockwise90(frames[i]);
        }
        for (int i = 0; i < n; i++) frames[i] = fit(frames[i], d.targetW(), d.targetH(), d.smooth());
        return frames;
    }

    /** Cắt tất cả khung theo hộp bao chung của phần không trong suốt. */
    static BufferedImage[] trimUnion(BufferedImage[] frames) {
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, maxX = -1, maxY = -1;
        for (BufferedImage f : frames) {
            for (int y = 0; y < f.getHeight(); y++) {
                for (int x = 0; x < f.getWidth(); x++) {
                    if ((f.getRGB(x, y) >>> 24) != 0) {
                        if (x < minX) minX = x;
                        if (x > maxX) maxX = x;
                        if (y < minY) minY = y;
                        if (y > maxY) maxY = y;
                    }
                }
            }
        }
        if (maxX < 0) return frames; // toàn trong suốt
        int w = maxX - minX + 1, h = maxY - minY + 1;
        BufferedImage[] out = new BufferedImage[frames.length];
        for (int i = 0; i < frames.length; i++) out[i] = copy(frames[i].getSubimage(minX, minY, w, h));
        return out;
    }

    static BufferedImage rotateClockwise90(BufferedImage src) {
        BufferedImage out = new BufferedImage(src.getHeight(), src.getWidth(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        AffineTransform at = new AffineTransform();
        at.translate(src.getHeight(), 0);
        at.rotate(Math.PI / 2);
        g.drawImage(src, at, null);
        g.dispose();
        return out;
    }

    /** Scale để vừa hộp tw x th, giữ tỉ lệ, căn giữa; ảnh ra luôn có kích thước đúng tw x th. */
    static BufferedImage fit(BufferedImage src, int tw, int th, boolean smooth) {
        double k = Math.min((double) tw / src.getWidth(), (double) th / src.getHeight());
        int w = Math.max(1, (int) Math.round(src.getWidth() * k));
        int h = Math.max(1, (int) Math.round(src.getHeight() * k));
        BufferedImage scaled;
        if (w == src.getWidth() && h == src.getHeight()) {
            scaled = src;
        } else if (smooth) {
            scaled = resizeSmooth(src, w, h);
        } else {
            scaled = resizeOnce(src, w, h, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        }
        BufferedImage out = new BufferedImage(tw, th, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.drawImage(scaled, (tw - w) / 2, (th - h) / 2, null);
        g.dispose();
        return out;
    }

    /** Thu nhỏ mượt: giảm dần một nửa mỗi bước để tránh răng cưa, dùng ảnh nhân sẵn alpha để không có viền. */
    private static BufferedImage resizeSmooth(BufferedImage src, int w, int h) {
        BufferedImage cur = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB_PRE);
        Graphics2D g0 = cur.createGraphics();
        g0.drawImage(src, 0, 0, null);
        g0.dispose();
        int cw = cur.getWidth(), ch = cur.getHeight();
        while (cw > w * 2 || ch > h * 2) {
            cw = Math.max(w, cw / 2);
            ch = Math.max(h, ch / 2);
            cur = resizeOnce(cur, cw, ch, RenderingHints.VALUE_INTERPOLATION_BILINEAR, BufferedImage.TYPE_INT_ARGB_PRE);
        }
        BufferedImage last = resizeOnce(cur, w, h, RenderingHints.VALUE_INTERPOLATION_BILINEAR, BufferedImage.TYPE_INT_ARGB_PRE);
        return toArgb(last);
    }

    private static BufferedImage resizeOnce(BufferedImage src, int w, int h, Object hint) {
        return resizeOnce(src, w, h, hint, BufferedImage.TYPE_INT_ARGB);
    }

    private static BufferedImage resizeOnce(BufferedImage src, int w, int h, Object hint, int type) {
        BufferedImage out = new BufferedImage(w, h, type);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, hint);
        g.drawImage(src, 0, 0, w, h, null);
        g.dispose();
        return out;
    }

    /** Đổi màu xanh lá thành đỏ cam (đạn quái tạm). Giữ nguyên độ trong suốt. */
    static BufferedImage tintRed(BufferedImage src) {
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                int p = src.getRGB(x, y);
                int a = p >>> 24;
                if (a == 0) continue;
                int r = (p >> 16) & 0xFF, g = (p >> 8) & 0xFF, b = p & 0xFF;
                int nr = Math.min(255, r + g * 3 / 4 + 40);
                int ng = g / 4;
                int nb = b / 4;
                out.setRGB(x, y, (a << 24) | (nr << 16) | (ng << 8) | nb);
            }
        }
        return out;
    }

    static BufferedImage placeholder(int w, int h) {
        BufferedImage img = new BufferedImage(Math.max(1, w), Math.max(1, h), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        int s = 8;
        for (int y = 0; y < h; y += s) {
            for (int x = 0; x < w; x += s) {
                g.setColor(((x / s + y / s) % 2 == 0) ? Color.MAGENTA : Color.BLACK);
                g.fillRect(x, y, s, s);
            }
        }
        g.dispose();
        return img;
    }

    private static BufferedImage copy(BufferedImage src) {
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.drawImage(src, 0, 0, null);
        g.dispose();
        return out;
    }

    private static BufferedImage toArgb(BufferedImage src) {
        if (src.getType() == BufferedImage.TYPE_INT_ARGB) return src;
        return copy(src);
    }

    private static void warnOnce(String key, String message) {
        if (warned.add(key)) System.err.println("[AssetLoader] " + message);
    }
}
