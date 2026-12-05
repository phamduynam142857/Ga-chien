package userinterface.screen;

import animation.AssetLoader;
import animation.BackgroundDef;
import animation.GameConfig;
import animation.ScrollingBackground;
import gameobject.data.BossDef;
import gameobject.data.GameData;
import gameobject.manager.SessionConfig;
import gameobject.profile.PlayerProfile;
import gameobject.type.BossType;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import userinterface.InputManager;
import userinterface.Screen;
import userinterface.ScreenId;
import userinterface.widget.Theme;

/**
 * CHỌN BOSS (chế độ Đấu Boss): 5 thẻ boss. Boss thứ n mở khi đã thắng màn Cốt truyện n; boss đã thắng chơi lại được (1/2 EXP và xu).
 * Điều khiển: ←→ chọn, Enter vào trận, Esc quay lại Menu; hoặc chuột.
 */
public class BossSelectScreen extends Screen {

    private static final int CARD_W = 170, CARD_H = 290, GAP = 15, TOP = 130, PIC_W = CARD_W - 20, PIC_H = 112;

    private final ScrollingBackground bg = new ScrollingBackground("menu");
    private final BossType[] bosses = BossType.values();
    private final List<BufferedImage> pics = new ArrayList<>();
    private final List<Rectangle> rects = new ArrayList<>();
    private int selected = 0;
    private int lastMouseX = -1, lastMouseY = -1;
    private String toast = "";
    private int toastTimer = 0;

    @Override
    public void onEnter(Object params) {
        pics.clear();
        rects.clear();
        PlayerProfile p = manager.getProfile();
        int startX = (GameConfig.SCREEN_WIDTH - (bosses.length * CARD_W + (bosses.length - 1) * GAP)) / 2;
        selected = 0;
        boolean found = false;
        for (int i = 0; i < bosses.length; i++) {
            rects.add(new Rectangle(startX + i * (CARD_W + GAP), TOP, CARD_W, CARD_H));
            pics.add(fit(AssetLoader.loadSprite(GameData.get().boss(bosses[i]).sprite())[0], PIC_W, PIC_H));
            if (!found && p.isBossUnlocked(bosses[i]) && !p.isBossCleared(bosses[i])) { selected = i; found = true; }   // boss đã mở mà chưa hạ đầu tiên
        }
        boolean allCleared = true;
        for (BossType b : bosses) if (!p.isBossCleared(b)) allCleared = false;
        if (allCleared) selected = bosses.length - 1;
        toastTimer = 0;
    }

    /** Thu nhỏ vừa khung, giữ tỉ lệ, căn giữa trong ảnh w x h trong suốt. */
    private static BufferedImage fit(BufferedImage src, int w, int h) {
        double k = Math.min(1.0, Math.min(w / (double) src.getWidth(), h / (double) src.getHeight()));
        int dw = Math.max(1, (int) Math.round(src.getWidth() * k)), dh = Math.max(1, (int) Math.round(src.getHeight() * k));
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(src, (w - dw) / 2, (h - dh) / 2, dw, dh, null);
        g.dispose();
        return out;
    }

    @Override
    public void update(InputManager in) {
        if (toastTimer > 0) toastTimer--;
        if (in.consumePressed(KeyEvent.VK_ESCAPE)) { manager.requestChange(ScreenId.MENU, null); return; }
        if (in.consumePressed(KeyEvent.VK_LEFT)) selected = Math.max(0, selected - 1);
        if (in.consumePressed(KeyEvent.VK_RIGHT)) selected = Math.min(bosses.length - 1, selected + 1);

        int mx = in.getMouseX(), my = in.getMouseY();
        if (mx != lastMouseX || my != lastMouseY) {
            lastMouseX = mx; lastMouseY = my;
            for (int i = 0; i < rects.size(); i++) if (rects.get(i).contains(mx, my)) selected = i;
        }
        if (in.consumePressed(KeyEvent.VK_ENTER)) { start(selected); return; }
        if (in.consumeClick()) {
            if (backRect().contains(mx, my)) { manager.requestChange(ScreenId.MENU, null); return; }
            for (int i = 0; i < rects.size(); i++) if (rects.get(i).contains(mx, my)) { selected = i; start(i); return; }
        }
    }

    private Rectangle backRect() { return new Rectangle(30, GameConfig.SCREEN_HEIGHT - 70, 140, 40); }

    private void start(int i) {
        PlayerProfile p = manager.getProfile();
        if (!p.isBossUnlocked(bosses[i])) {
            toast = "Hãy thắng màn " + (i + 1) + " của Cốt truyện để mở boss này";
            toastTimer = 160;
            return;
        }
        manager.startSession(SessionConfig.boss(p, bosses[i]));
    }

    @Override
    public void render(Graphics2D g) {
        Theme.hints(g);
        bg.render(g);
        Theme.dim(g, 150);
        Theme.centered(g, "ĐẤU BOSS", GameConfig.SCREEN_WIDTH / 2, 80, Theme.GOLD, 44, true);
        Theme.centered(g, "Đối đầu từng boss ở bản đầy đủ. Thắng màn Cốt truyện để mở boss tương ứng", GameConfig.SCREEN_WIDTH / 2, 112, Theme.MUTED, 15, false);

        PlayerProfile p = manager.getProfile();
        var diff = p.getSettings().getDifficulty();
        for (int i = 0; i < bosses.length; i++) {
            BossDef def = GameData.get().boss(bosses[i]);
            Rectangle r = rects.get(i);
            boolean unlocked = p.isBossUnlocked(bosses[i]);
            boolean cleared = p.isBossCleared(bosses[i]);
            boolean sel = i == selected;
            Theme.panel(g, r.x, r.y, r.width, r.height, sel ? Color.WHITE : unlocked ? Theme.BORDER_RED : new Color(90, 95, 115));
            g.drawImage(pics.get(i), r.x + 10, r.y + 12, null);
            if (!unlocked) {                                           // bóng đen che hình boss chưa mở
                g.setColor(new Color(0, 0, 0, 170));
                g.fillRoundRect(r.x + 10, r.y + 12, PIC_W, PIC_H, 10, 10);
                Theme.centered(g, "?", r.x + r.width / 2, r.y + 12 + PIC_H / 2 + 20, new Color(200, 205, 225), 60, true);
            }
            Theme.text(g, "BOSS " + (i + 1), r.x + 12, r.y + 152, Theme.GOLD, 15, true);
            if (unlocked) {
                int ny = r.y + 174;
                for (String line : Theme.wrap(g, def.nameVi(), 14, true, r.width - 24)) {
                    Theme.text(g, line, r.x + 12, ny, Theme.TEXT, 14, true);
                    ny += 18;
                }
                Theme.text(g, "Số hit: " + def.hits()[diff.ordinal()], r.x + 12, r.y + 226, Theme.MUTED, 12, false);
                Theme.text(g, "EXP: " + def.rewardExp(), r.x + 12, r.y + 244, Theme.MUTED, 12, false);
            } else {
                Theme.text(g, "Chưa mở khóa", r.x + 12, r.y + 176, new Color(170, 175, 195), 14, true);
                Theme.text(g, "Thắng màn " + (i + 1), r.x + 12, r.y + 198, Theme.MUTED, 12, false);
                Theme.text(g, "Cốt truyện", r.x + 12, r.y + 214, Theme.MUTED, 12, false);
            }
            String status = cleared ? "ĐÃ THẮNG" : unlocked ? "ĐÃ MỞ" : "KHÓA";
            Color sc = cleared ? Theme.GREEN : unlocked ? Color.WHITE : new Color(150, 155, 175);
            Theme.centered(g, status, r.x + r.width / 2, r.y + r.height - 14, sc, 15, true);
        }

        Theme.centered(g, "Độ khó: " + GameData.get().difficulty(diff).nameVi(),
                GameConfig.SCREEN_WIDTH / 2, GameConfig.SCREEN_HEIGHT - 50, Theme.MUTED, 15, false);
        Theme.centered(g, "←→ chọn    Enter vào trận    Esc quay lại", GameConfig.SCREEN_WIDTH / 2, GameConfig.SCREEN_HEIGHT - 26, Theme.MUTED, 12, false);
        Rectangle b = backRect();
        Theme.panel(g, b.x, b.y, b.width, b.height, Theme.BORDER_BLUE);
        Theme.centered(g, "QUAY LẠI", b.x + b.width / 2, b.y + 26, Theme.TEXT, 15, true);
        if (toastTimer > 0) Theme.centered(g, toast, GameConfig.SCREEN_WIDTH / 2, 450, new Color(255, 190, 120), 16, true);
    }
}
