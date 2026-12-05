package userinterface.screen;

import animation.AudioManager;
import animation.BackgroundDef;
import animation.GameConfig;
import animation.ScrollingBackground;
import gameobject.data.GameData;
import gameobject.manager.StageResult;
import gameobject.profile.PlayerProfile;
import gameobject.type.GameMode;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import userinterface.InputManager;
import userinterface.Screen;
import userinterface.ScreenId;
import userinterface.widget.Button;
import userinterface.widget.ButtonList;
import userinterface.widget.Theme;

/**
 * KẾT QUẢ khi thắng: điểm, EXP, xu, số quái hạ, lên cấp, màn mới mở khóa.
 * Cốt truyện: Màn tiếp, Chơi lại, Cửa hàng, Về Menu. Đấu Boss: Chọn boss thay cho Màn tiếp.
 */
public class ResultScreen extends Screen {

    private ScrollingBackground bg;
    private StageResult r;
    private final ButtonList buttons = new ButtonList();
    private int autoTimer = -1;          // đếm ngược tự vào Cửa hàng; -1 = đã hủy
    private Integer shopParam = null;
    private int lastMx = -1, lastMy = -1;

    @Override
    public void onEnter(Object params) {
        r = (StageResult) params;
        AudioManager.get().play("win");
        boolean bossMode = r.mode == GameMode.BOSS;
        bg = new ScrollingBackground(r.mode == GameMode.STORY || bossMode ? GameData.get().stage(r.stageId).background() : "menu");
        PlayerProfile p = manager.getProfile();
        buttons.clear();
        int w = 128, h = 42, gap = 10, total = 4 * w + 3 * gap, x = (GameConfig.SCREEN_WIDTH - total) / 2, y = 486;

        if (bossMode) {
            shopParam = null;                                  // Cửa hàng không có "màn tiếp" sau trận Đấu Boss
            buttons.add(new Button(x, y, w, h, "CHỌN BOSS", () -> manager.requestChange(ScreenId.BOSS_SELECT, null)).accent(Theme.BORDER_GOLD));
        } else {
            int next = r.mode == GameMode.STORY ? r.stageId + 1 : 0;
            boolean hasNext = next > 0 && next <= GameData.get().stages().size() && p.isStageUnlocked(next);
            Button nextBtn = new Button(x, y, w, h, "MÀN TIẾP",
                    () -> manager.startStory(next)).accent(Theme.BORDER_GOLD);
            if (!hasNext) nextBtn.disabled(r.stageId >= GameData.get().stages().size() ? "đã hết màn" : "");
            buttons.add(nextBtn);
            shopParam = hasNext ? next : 0;
        }
        buttons.add(new Button(x + (w + gap), y, w, h, "CHƠI LẠI", () -> manager.startSession(manager.getLastConfig())));
        final Integer shopNext = shopParam;
        buttons.add(new Button(x + 2 * (w + gap), y, w, h, "CỬA HÀNG", () -> manager.requestChange(ScreenId.SHOP, shopNext)));
        autoTimer = GameData.get().rules().resultAutoShopSeconds() * GameConfig.FPS;
        lastMx = -1; lastMy = -1;
        buttons.add(new Button(x + 3 * (w + gap), y, w, h, "VỀ MENU", () -> manager.requestChange(ScreenId.MENU, null)).accent(Theme.BORDER_RED));
    }

    @Override
    public void update(InputManager in) {
        // tự vào Cửa hàng sau result_auto_shop_seconds giây; chạm bất kỳ phím hoặc di chuột thì hủy
        if (autoTimer >= 0) {
            boolean moved = lastMx >= 0 && (in.getMouseX() != lastMx || in.getMouseY() != lastMy);
            lastMx = in.getMouseX(); lastMy = in.getMouseY();
            if (in.anyKeyPressed() || moved || in.isMouseDown()) autoTimer = -1;
            else if (--autoTimer < 0) { manager.requestChange(ScreenId.SHOP, shopParam); return; }
        }
        if (in.consumePressed(KeyEvent.VK_ESCAPE)) { manager.requestChange(ScreenId.MENU, null); return; }
        buttons.update(in);
    }

    @Override
    public void render(Graphics2D g) {
        Theme.hints(g);
        bg.render(g);
        Theme.dim(g, 150);
        int pw = 560, ph = 390, px = (GameConfig.SCREEN_WIDTH - pw) / 2, py = 70;
        Theme.panel(g, px, py, pw, ph, Theme.BORDER_GOLD);
        int cx = GameConfig.SCREEN_WIDTH / 2;
        Theme.centered(g, "CHIẾN THẮNG!", cx, py + 56, Theme.GOLD, 42, true);
        String head = r.mode == GameMode.BOSS ? "ĐẤU BOSS – " + r.stageName.toUpperCase() : "MÀN " + r.stageId + " – " + r.stageName.toUpperCase();
        Theme.centered(g, head, cx, py + 86, Theme.MUTED, 16, false);

        int y = py + 130, lx = px + 70, rx = px + pw - 70;
        y = row(g, "Điểm số", String.format("%,d", r.score), y, lx, rx, Theme.TEXT);
        y = row(g, "EXP nhận được", "+" + r.expGained, y, lx, rx, new Color(130, 200, 255));
        y = row(g, "Xu nhận được", "+" + r.goldGained, y, lx, rx, Theme.GOLD);
        y = row(g, "Quái đã hạ", String.valueOf(r.kills), y, lx, rx, Theme.TEXT);
        if (r.levelAfter > r.levelBefore) {
            Theme.centered(g, "Lên cấp: Lv " + r.levelBefore + " → Lv " + r.levelAfter, cx, y + 6, new Color(255, 240, 120), 16, true);
            y += 28;
        }
        if (r.newlyUnlockedStage > 0) {
            Theme.centered(g, "Mở khóa: MÀN " + r.newlyUnlockedStage, cx, y + 6, Theme.GREEN, 16, true);
            y += 28;
        }
        if (r.rewardMultiplier < 0.999f) {
            Theme.centered(g, "Chơi lại: EXP và xu nhận được x" + String.format("%.1f", r.rewardMultiplier), cx, y + 6, Theme.MUTED, 13, false);
        }
        buttons.render(g);
        if (autoTimer >= 0) {
            Theme.centered(g, "Tự vào Cửa hàng sau " + (autoTimer / GameConfig.FPS + 1) + " giây (nhấn phím bất kỳ hoặc di chuột để hủy)",
                    GameConfig.SCREEN_WIDTH / 2, 556, Theme.MUTED, 13, false);
        }
    }

    private int row(Graphics2D g, String label, String value, int y, int lx, int rx, Color vc) {
        Theme.text(g, label, lx, y, Theme.MUTED, 17, false);
        g.setFont(Theme.font(20, true));
        Theme.text(g, value, rx - g.getFontMetrics().stringWidth(value), y, vc);
        return y + 34;
    }
}
