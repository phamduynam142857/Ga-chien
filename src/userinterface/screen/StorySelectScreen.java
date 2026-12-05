package userinterface.screen;

import animation.AssetLoader;
import animation.BackgroundDef;
import animation.GameConfig;
import animation.ScrollingBackground;
import gameobject.data.GameData;
import gameobject.data.StageDef;
import gameobject.profile.PlayerProfile;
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
 * CHỌN MÀN CỐT TRUYỆN: 5 thẻ màn. Màn chỉ mở khi đã thắng màn trước; màn đã thắng chơi lại được (nhận 1/2 EXP và xu).
 * Điều khiển: ←→ chọn, Enter vào màn, Esc quay lại Menu; hoặc chuột.
 */
public class StorySelectScreen extends Screen {

    private static final int CARD_W = 170, CARD_H = 260, GAP = 15, TOP = 140;

    private final ScrollingBackground bg = new ScrollingBackground("menu");
    private final List<StageDef> stages = new ArrayList<>();
    private final List<BufferedImage> thumbs = new ArrayList<>();
    private final List<Rectangle> rects = new ArrayList<>();
    private int selected = 0;
    private int lastMouseX = -1, lastMouseY = -1;
    private String toast = "";
    private int toastTimer = 0;

    @Override
    public void onEnter(Object params) {
        stages.clear(); thumbs.clear(); rects.clear();
        stages.addAll(GameData.get().stages());
        PlayerProfile p = manager.getProfile();
        int startX = (GameConfig.SCREEN_WIDTH - (stages.size() * CARD_W + (stages.size() - 1) * GAP)) / 2;
        selected = 0;
        for (int i = 0; i < stages.size(); i++) {
            StageDef s = stages.get(i);
            rects.add(new Rectangle(startX + i * (CARD_W + GAP), TOP, CARD_W, CARD_H));
            thumbs.add(thumbnail(AssetLoader.loadImage(BackgroundDef.get(s.background()).file()), CARD_W - 20, 96));
            if (p.isStageUnlocked(s.stageId()) && !p.isStageCleared(s.stageId())) selected = i;   // màn đang chơi dở
        }
        if (p.isStageCleared(stages.get(stages.size() - 1).stageId())) selected = stages.size() - 1;
        toastTimer = 0;
    }

    private static BufferedImage thumbnail(BufferedImage src, int w, int h) {
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(src, 0, 0, w, h, null);
        g.dispose();
        return out;
    }

    @Override
    public void update(InputManager in) {
        if (toastTimer > 0) toastTimer--;
        if (in.consumePressed(KeyEvent.VK_ESCAPE)) { manager.requestChange(ScreenId.MENU, null); return; }
        if (in.consumePressed(KeyEvent.VK_LEFT)) selected = Math.max(0, selected - 1);
        if (in.consumePressed(KeyEvent.VK_RIGHT)) selected = Math.min(stages.size() - 1, selected + 1);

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
        StageDef s = stages.get(i);
        PlayerProfile p = manager.getProfile();
        if (!p.isStageUnlocked(s.stageId())) {
            toast = "Hãy thắng màn " + (s.stageId() - 1) + " trước";
            toastTimer = 160;
            return;
        }
        manager.startStory(s.stageId());
    }

    @Override
    public void render(Graphics2D g) {
        Theme.hints(g);
        bg.render(g);
        Theme.dim(g, 150);
        Theme.centered(g, "CỐT TRUYỆN", GameConfig.SCREEN_WIDTH / 2, 80, Theme.GOLD, 44, true);
        Theme.centered(g, "Thắng màn trước để mở màn sau", GameConfig.SCREEN_WIDTH / 2, 112, Theme.MUTED, 15, false);

        PlayerProfile p = manager.getProfile();
        for (int i = 0; i < stages.size(); i++) {
            StageDef s = stages.get(i);
            Rectangle r = rects.get(i);
            boolean unlocked = p.isStageUnlocked(s.stageId());
            boolean cleared = p.isStageCleared(s.stageId());
            boolean sel = i == selected;
            Theme.panel(g, r.x, r.y, r.width, r.height, sel ? Color.WHITE : unlocked ? Theme.BORDER_BLUE : new Color(90, 95, 115));
            g.drawImage(thumbs.get(i), r.x + 10, r.y + 10, null);
            Theme.text(g, "MÀN " + s.stageId(), r.x + 12, r.y + 130, Theme.GOLD, 15, true);
            Theme.text(g, shorten(g, s.nameVi(), r.width - 20), r.x + 12, r.y + 152, Theme.TEXT, 14, true);
            Theme.text(g, "Boss:", r.x + 12, r.y + 180, Theme.MUTED, 12, false);
            Theme.text(g, shorten(g, GameData.get().boss(s.bossType()).nameVi(), r.width - 20), r.x + 12, r.y + 196, Theme.TEXT, 12, false);
            String status = cleared ? "ĐÃ THẮNG" : unlocked ? "ĐÃ MỞ" : "KHÓA";
            Color sc = cleared ? Theme.GREEN : unlocked ? Color.WHITE : new Color(150, 155, 175);
            Theme.centered(g, status, r.x + r.width / 2, r.y + r.height - 14, sc, 15, true);
            if (!unlocked) {
                g.setColor(new Color(0, 0, 0, 120));
                g.fillRoundRect(r.x, r.y, r.width, r.height, 16, 16);
            }
        }

        Theme.centered(g, "Độ khó: " + GameData.get().difficulty(p.getSettings().getDifficulty()).nameVi(),
                GameConfig.SCREEN_WIDTH / 2, GameConfig.SCREEN_HEIGHT - 50, Theme.MUTED, 15, false);
        Theme.centered(g, "←→ chọn    Enter vào màn    Esc quay lại", GameConfig.SCREEN_WIDTH / 2, GameConfig.SCREEN_HEIGHT - 26, Theme.MUTED, 12, false);
        Rectangle b = backRect();
        Theme.panel(g, b.x, b.y, b.width, b.height, Theme.BORDER_BLUE);
        Theme.centered(g, "QUAY LẠI", b.x + b.width / 2, b.y + 26, Theme.TEXT, 15, true);
        if (toastTimer > 0) Theme.centered(g, toast, GameConfig.SCREEN_WIDTH / 2, 430, new Color(255, 190, 120), 16, true);
    }

    private static String shorten(Graphics2D g, String s, int maxWidth) {
        g.setFont(Theme.font(14, true));
        if (g.getFontMetrics().stringWidth(s) <= maxWidth) return s;
        String t = s;
        while (t.length() > 1 && g.getFontMetrics().stringWidth(t + "…") > maxWidth) t = t.substring(0, t.length() - 1);
        return t + "…";
    }
}
