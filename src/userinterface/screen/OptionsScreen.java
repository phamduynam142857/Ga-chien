package userinterface.screen;

import animation.AudioManager;
import animation.GameConfig;
import animation.ScrollingBackground;
import gameobject.data.GameData;
import gameobject.profile.Settings;
import gameobject.type.Difficulty;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import userinterface.InputManager;
import userinterface.Screen;
import userinterface.ScreenId;
import userinterface.widget.Button;
import userinterface.widget.Slider;
import userinterface.widget.Theme;

/**
 * TÙY CHỌN: độ khó (Dễ / Thường / Khó, chọn tự do, không khóa) và âm lượng nhạc, hiệu ứng.
 * Mở từ Menu thì đầy đủ; mở từ Tạm dừng (trong ván) thì chỉ chỉnh được âm lượng. Độ khó áp dụng cho ván kế tiếp.
 * Thoát thì lưu hồ sơ.
 */
public class OptionsScreen extends Screen {

    private static final int ROW_DIFF = 0, ROW_MUSIC = 1, ROW_SFX = 2, ROW_BACK = 3;
    private static final int PX = 200, PY = 90, PW = 600, PH = 420;

    private boolean inGame;
    private int row;
    private Settings settings;
    private Slider music, sfx;
    private Button back;
    private ScrollingBackground bg;
    private int lastMx = -1, lastMy = -1;

    @Override
    public void onEnter(Object params) {
        inGame = manager.getCurrentId() == ScreenId.PLAY;       // mở dưới dạng overlay của Pause
        settings = manager.getProfile().getSettings();
        bg = new ScrollingBackground("menu");
        music = new Slider(440, rowY(ROW_MUSIC) - 14, 280, 28, settings.getMusicVolume());
        sfx = new Slider(440, rowY(ROW_SFX) - 14, 280, 28, settings.getSfxVolume());
        back = new Button((GameConfig.SCREEN_WIDTH - 200) / 2, PY + PH - 70, 200, 44, "QUAY LẠI", this::leave).accent(Theme.BORDER_GOLD);
        row = inGame ? ROW_MUSIC : ROW_DIFF;
    }

    private static int rowY(int r) { return PY + 130 + r * 66; }

    private void leave() {
        manager.saveNow();
        if (inGame) manager.popOverlay(); else manager.requestChange(ScreenId.MENU, null);
    }

    private Rectangle diffLeft() { return new Rectangle(430, rowY(ROW_DIFF) - 20, 36, 40); }
    private Rectangle diffRight() { return new Rectangle(684, rowY(ROW_DIFF) - 20, 36, 40); }

    private void changeDifficulty(int dir) {
        if (inGame) return;
        Difficulty[] all = Difficulty.values();
        settings.setDifficulty(all[Math.floorMod(settings.getDifficulty().ordinal() + dir, all.length)]);
    }

    @Override
    public void update(InputManager in) {
        if (in.consumePressed(KeyEvent.VK_ESCAPE)) { leave(); return; }
        int mx = in.getMouseX(), my = in.getMouseY();
        if (mx != lastMx || my != lastMy) {                       // rê chuột tới dòng nào thì chọn dòng đó
            lastMx = mx; lastMy = my;
            for (int r = ROW_DIFF; r <= ROW_SFX; r++) {
                if (inGame && r == ROW_DIFF) continue;
                if (new Rectangle(PX + 30, rowY(r) - 26, PW - 60, 52).contains(mx, my)) row = r;
            }
            if (back.contains(mx, my)) row = ROW_BACK;
        }
        int minRow = inGame ? ROW_MUSIC : ROW_DIFF;
        if (in.consumePressed(KeyEvent.VK_UP)) row = Math.max(minRow, row - 1);
        if (in.consumePressed(KeyEvent.VK_DOWN)) row = Math.min(ROW_BACK, row + 1);

        if (row == ROW_DIFF) {
            if (in.consumePressed(KeyEvent.VK_LEFT)) changeDifficulty(-1);
            if (in.consumePressed(KeyEvent.VK_RIGHT)) changeDifficulty(1);
        }
        if (music.update(in, row == ROW_MUSIC)) { settings.setMusicVolume(music.getValue()); manager.applyAudioSettings(); }
        if (sfx.update(in, row == ROW_SFX)) { settings.setSfxVolume(sfx.getValue()); manager.applyAudioSettings(); AudioManager.get().play("coin"); }

        boolean enter = in.consumePressed(KeyEvent.VK_ENTER);
        if (enter && row == ROW_BACK) { leave(); return; }
        if (in.consumeClick()) {
            if (back.contains(mx, my)) { leave(); return; }
            if (diffLeft().contains(mx, my)) changeDifficulty(-1);
            if (diffRight().contains(mx, my)) changeDifficulty(1);
        }
    }

    @Override
    public void render(Graphics2D g) {
        Theme.hints(g);
        if (!inGame) { bg.render(g); Theme.dim(g, 150); } else { Theme.dim(g, 170); }
        Theme.panel(g, PX, PY, PW, PH, Theme.BORDER_GOLD);
        Theme.centered(g, inGame ? "CÀI ĐẶT" : "TÙY CHỌN", GameConfig.SCREEN_WIDTH / 2, PY + 56, Theme.GOLD, 38, true);

        // độ khó
        int y = rowY(ROW_DIFF);
        boolean sel = row == ROW_DIFF;
        Color lc = inGame ? new Color(120, 125, 145) : Theme.TEXT;
        marker(g, y, sel);
        Theme.text(g, "Độ khó", PX + 50, y + 6, lc, 18, true);
        String name = GameData.get().difficulty(settings.getDifficulty()).nameVi().toUpperCase();
        Theme.centered(g, inGame ? name + " (đổi ở Menu)" : name, 575, y + 7, inGame ? new Color(120, 125, 145) : Theme.GOLD, 19, true);
        if (!inGame) {
            Theme.centered(g, "◄", diffLeft().x + 18, y + 7, sel ? Color.WHITE : Theme.MUTED, 22, true);
            Theme.centered(g, "►", diffRight().x + 18, y + 7, sel ? Color.WHITE : Theme.MUTED, 22, true);
        }

        y = rowY(ROW_MUSIC);
        marker(g, y, row == ROW_MUSIC);
        Theme.text(g, "Nhạc nền", PX + 50, y + 6, Theme.TEXT, 18, true);
        music.render(g, row == ROW_MUSIC);

        y = rowY(ROW_SFX);
        marker(g, y, row == ROW_SFX);
        Theme.text(g, "Hiệu ứng", PX + 50, y + 6, Theme.TEXT, 18, true);
        sfx.render(g, row == ROW_SFX);

        back.render(g, row == ROW_BACK);
        Theme.centered(g, "↑↓ chọn dòng   ←→ thay đổi   Esc quay lại", GameConfig.SCREEN_WIDTH / 2, PY + PH - 12, Theme.MUTED, 12, false);
    }

    private void marker(Graphics2D g, int y, boolean selected) {
        if (!selected) return;
        g.setColor(new Color(60, 80, 150, 90));
        g.fillRoundRect(PX + 30, y - 26, PW - 60, 52, 12, 12);
        g.setColor(new Color(160, 180, 240, 200));
        g.drawRoundRect(PX + 30, y - 26, PW - 60, 52, 12, 12);
    }
}
