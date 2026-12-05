package animation;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/** Vẽ một nền theo chế độ khai báo trong backgrounds.csv (static / cover / loop_vertical). */
public class ScrollingBackground {

    private final BufferedImage image;
    private final boolean loopVertical;
    private final float speed;
    private float offsetY = 0;

    public ScrollingBackground(String id) {
        BackgroundDef d = BackgroundDef.get(id);
        BufferedImage raw = AssetLoader.loadImage(d.file());
        this.loopVertical = "loop_vertical".equalsIgnoreCase(d.mode());
        this.speed = d.scrollY();
        if ("cover".equalsIgnoreCase(d.mode())) {
            this.image = cover(raw);
        } else if (raw.getWidth() != GameConfig.SCREEN_WIDTH && (loopVertical || raw.getHeight() != GameConfig.SCREEN_HEIGHT)) {
            this.image = scaleTo(raw, GameConfig.SCREEN_WIDTH,
                    loopVertical ? Math.round(raw.getHeight() * (float) GameConfig.SCREEN_WIDTH / raw.getWidth())
                                 : GameConfig.SCREEN_HEIGHT);
        } else if (!loopVertical && raw.getHeight() != GameConfig.SCREEN_HEIGHT) {
            this.image = scaleTo(raw, GameConfig.SCREEN_WIDTH, GameConfig.SCREEN_HEIGHT);
        } else {
            this.image = raw;
        }
    }

    public void update() {
        if (loopVertical) {
            offsetY += speed;
            if (offsetY >= image.getHeight()) offsetY -= image.getHeight();
        }
    }

    public void render(Graphics g) {
        if (!loopVertical) {
            g.drawImage(image, 0, 0, null);
            return;
        }
        int h = image.getHeight();
        int y = Math.round(offsetY) - h; // bắt đầu phủ từ phía trên, lặp xuống dưới
        while (y < GameConfig.SCREEN_HEIGHT) {
            g.drawImage(image, 0, y, null);
            y += h;
        }
    }

    /** Phủ kín màn 1000x600 giữ tỉ lệ, cắt phần dư ở giữa. */
    private static BufferedImage cover(BufferedImage src) {
        double k = Math.max((double) GameConfig.SCREEN_WIDTH / src.getWidth(), (double) GameConfig.SCREEN_HEIGHT / src.getHeight());
        int w = (int) Math.ceil(src.getWidth() * k), h = (int) Math.ceil(src.getHeight() * k);
        BufferedImage big = scaleTo(src, w, h);
        int x0 = (w - GameConfig.SCREEN_WIDTH) / 2, y0 = (h - GameConfig.SCREEN_HEIGHT) / 2;
        BufferedImage out = new BufferedImage(GameConfig.SCREEN_WIDTH, GameConfig.SCREEN_HEIGHT, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.drawImage(big, -x0, -y0, null);
        g.dispose();
        return out;
    }

    private static BufferedImage scaleTo(BufferedImage src, int w, int h) {
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(src, 0, 0, w, h, null);
        g.dispose();
        return out;
    }
}
