package userinterface.screen;

import animation.AudioManager;
import animation.GameConfig;
import animation.ScrollingBackground;
import gameobject.data.GameData;
import gameobject.manager.StageResult;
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

/** KẾT THÚC VÁN khi hết máu: điểm, số wave đã qua (Đấu Boss: tên boss), vàng thu được. Thua vẫn giữ xu và EXP đã nhặt. Chơi lại hoặc về Menu. */
public class GameOverScreen extends Screen {

    private ScrollingBackground bg;
    private StageResult r;
    private final ButtonList buttons = new ButtonList();

    @Override
    public void onEnter(Object params) {
        r = (StageResult) params;
        AudioManager.get().play("lose");
        bg = new ScrollingBackground(r.mode == GameMode.STORY || r.mode == GameMode.BOSS ? GameData.get().stage(r.stageId).background() : "endless_bg");
        buttons.clear();
        int w = 180, h = 46, gap = 20, x = (GameConfig.SCREEN_WIDTH - (2 * w + gap)) / 2, y = 450;
        buttons.add(new Button(x, y, w, h, "CHƠI LẠI", () -> manager.startSession(manager.getLastConfig())).accent(Theme.BORDER_GOLD));
        buttons.add(new Button(x + w + gap, y, w, h, "VỀ MENU", () -> manager.requestChange(ScreenId.MENU, null)).accent(Theme.BORDER_RED));
    }

    @Override
    public void update(InputManager in) {
        if (in.consumePressed(KeyEvent.VK_ESCAPE)) { manager.requestChange(ScreenId.MENU, null); return; }
        buttons.update(in);
    }

    @Override
    public void render(Graphics2D g) {
        Theme.hints(g);
        bg.render(g);
        Theme.dim(g, 185);
        int pw = 480, ph = 330, px = (GameConfig.SCREEN_WIDTH - pw) / 2, py = 100;
        Theme.panel(g, px, py, pw, ph, Theme.BORDER_RED);
        int cx = GameConfig.SCREEN_WIDTH / 2;
        Theme.centered(g, "GAME OVER", cx, py + 62, Theme.RED, 50, true);

        int y = py + 120, lx = px + 60, rx = px + pw - 60;
        y = row(g, "Điểm số", String.format("%,d", r.score), y, lx, rx, Theme.TEXT);
        if (r.mode == GameMode.BOSS) y = row(g, "Boss", r.stageName, y, lx, rx, Theme.RED);
        else {
            y = row(g, "Số wave đã qua", String.valueOf(r.wavesCleared), y, lx, rx, Theme.TEXT);
            if (r.mode == GameMode.ENDLESS) y = row(g, "Vòng đạt được", String.valueOf(r.cycle), y, lx, rx, Theme.BLUE);
        }
        y = row(g, "Vàng thu được", String.valueOf(r.goldGained), y, lx, rx, Theme.GOLD);
        row(g, "Quái đã hạ", String.valueOf(r.kills), y, lx, rx, Theme.TEXT);
        Theme.centered(g, "Xu và EXP đã nhặt vẫn được giữ", cx, py + ph - 20, Theme.MUTED, 13, false);
        buttons.render(g);
    }

    private int row(Graphics2D g, String label, String value, int y, int lx, int rx, Color vc) {
        Theme.text(g, label, lx, y, Theme.MUTED, 17, false);
        g.setFont(Theme.font(20, true));
        Theme.text(g, value, rx - g.getFontMetrics().stringWidth(value), y, vc);
        return y + 34;
    }
}
