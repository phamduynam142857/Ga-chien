package userinterface.screen;

import animation.AudioManager;
import animation.GameConfig;
import animation.ScrollingBackground;
import gameobject.data.DialogueLine;
import gameobject.data.GameData;
import gameobject.profile.PlayerProfile;
import gameobject.type.EndingType;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.util.List;
import userinterface.InputManager;
import userinterface.Screen;
import userinterface.widget.Theme;

/**
 * MÀN KẾT THÚC: lần lượt từng trang lời kết (story_ending.txt, đoạn của kết thúc đã chọn) rồi tấm biển tên kết thúc
 * và số kết thúc đã mở. Enter, Space hoặc nhấp chuột sang trang kế; Esc nhảy tới tấm biển; ở tấm biển bấm Enter để đóng.
 */
public class EndingScreen extends Screen {

    private static final int FADE = 50;

    private EndingRequest req;
    private List<DialogueLine> pages;
    private ScrollingBackground bg;
    private int page;                   // pages.size() = tấm biển
    private int timer;
    private boolean done;

    public static String nameOf(EndingType t) {
        return switch (t) {
            case FORGIVE -> "Tha Thứ";
            case LEAVE -> "Ra Đi";
            case REVENGE -> "Trả Thù";
        };
    }

    public static char letterOf(EndingType t) { return (char) ('A' + t.ordinal()); }

    @Override
    public void onEnter(Object params) {
        req = (EndingRequest) params;
        pages = GameData.get().endingScript() == null ? List.of() : GameData.get().endingScript().section(req.type().name());
        int last = GameData.get().stages().size();
        bg = new ScrollingBackground(GameData.get().stage(last).background());
        page = 0;
        timer = 0;
        done = false;
    }

    @Override
    public void update(InputManager in) {
        if (done) return;
        timer++;
        bg.update();
        boolean advance = in.consumePressed(KeyEvent.VK_ENTER) | in.consumePressed(KeyEvent.VK_SPACE) | in.consumeClick();
        if (in.consumePressed(KeyEvent.VK_ESCAPE)) {
            if (page >= pages.size()) advance = true;
            else { showPlaque(); return; }
        }
        if (!advance || timer < 20) return;
        if (page >= pages.size()) {
            done = true;
            if (req.onDone() != null) req.onDone().run();
        } else {
            page++;
            timer = 0;
            if (page >= pages.size()) AudioManager.get().play("ending_chime");
            else AudioManager.get().play("dialogue");
        }
    }

    private void showPlaque() {
        page = pages.size();
        timer = 0;
        AudioManager.get().play("ending_chime");
    }

    private Color tint() {
        return switch (req.type()) {
            case FORGIVE -> new Color(255, 210, 90);
            case LEAVE -> new Color(90, 160, 255);
            case REVENGE -> new Color(235, 70, 60);
        };
    }

    @Override
    public void render(Graphics2D g) {
        if (done) return;
        Theme.hints(g);
        bg.render(g);
        Theme.dim(g, 175);
        Color t = tint();
        g.setColor(new Color(t.getRed(), t.getGreen(), t.getBlue(), 38));
        g.fillRect(0, 0, GameConfig.SCREEN_WIDTH, GameConfig.SCREEN_HEIGHT);

        float a = Math.min(1f, timer / (float) FADE);
        int cx = GameConfig.SCREEN_WIDTH / 2;
        if (page < pages.size()) {
            List<String> wrapped = Theme.wrap(g, pages.get(page).text(), 24, false, 700);
            int y = 270 - (wrapped.size() - 1) * 20;
            Color c = new Color(255, 255, 255, (int) (255 * a));
            for (String l : wrapped) { Theme.centered(g, l, cx, y, c, 24, false); y += 40; }
            Theme.centered(g, (page + 1) + "/" + pages.size(), cx, 560, new Color(185, 195, 225, (int) (200 * a)), 13, false);
        } else {
            PlayerProfile p = manager.getProfile();
            int unlocked = 0;
            for (EndingType e : EndingType.values()) if (p.getStoryProgress().isEndingUnlocked(e)) unlocked++;
            Color c = new Color(t.getRed(), t.getGreen(), t.getBlue(), (int) (255 * a));
            Theme.centered(g, "KẾT THÚC " + letterOf(req.type()), cx, 220, new Color(255, 255, 255, (int) (255 * a)), 26, true);
            Theme.centered(g, nameOf(req.type()).toUpperCase(), cx, 290, c, 64, true);
            Color m = new Color(185, 195, 225, (int) (255 * a));
            Theme.centered(g, "Lòng Dũng Cảm: " + p.getStoryProgress().getCourage(), cx, 350, m, 18, false);
            Theme.centered(g, "Đã mở khóa " + unlocked + "/" + EndingType.values().length + " kết thúc", cx, 380, m, 18, false);
            Theme.centered(g, "Đổi lựa chọn ở cuối màn 5 để xem kết thúc khác", cx, 420, m, 14, false);
        }
        if (timer >= 20 && (timer / 30) % 2 == 0) {
            Theme.centered(g, page >= pages.size() ? "Enter: tiếp tục" : "Enter: trang kế   Esc: bỏ qua", cx, 585, Theme.MUTED, 14, false);
        }
    }
}
