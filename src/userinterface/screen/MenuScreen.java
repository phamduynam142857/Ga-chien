package userinterface.screen;

import animation.Animator;
import animation.GameConfig;
import animation.ScrollingBackground;
import gameobject.profile.PlayerProfile;
import java.awt.Color;
import java.awt.Graphics2D;
import userinterface.InputManager;
import userinterface.Screen;
import userinterface.ScreenId;
import userinterface.widget.Button;
import userinterface.widget.ButtonList;
import userinterface.widget.ConfirmDialog;
import userinterface.widget.Theme;

/**
 * MENU CHÍNH: mỗi chế độ một nút. Cốt truyện, Đấu Boss, Vô Tận, Cửa hàng, Tùy chọn, Hướng dẫn, Chơi lại từ đầu (xóa tiến trình, có xác nhận), Thoát. Điều khiển: chuột hoặc mũi tên + Enter.
 */
public class MenuScreen extends Screen {

    private final ScrollingBackground bg = new ScrollingBackground("menu");
    private final Animator coco = Animator.forSprite("player_shop");
    private final ButtonList buttons = new ButtonList();
    private final ConfirmDialog confirm = new ConfirmDialog();
    private int tick = 0;

    @Override
    public void onEnter(Object params) {
        buttons.clear();
        int x = 350, w = 300, h = 38, gap = 8, y = 166;
        buttons.add(new Button(x, y, w, h, "CỐT TRUYỆN", () -> manager.requestChange(ScreenId.STORY_SELECT, null)).accent(Theme.BORDER_GOLD));
        buttons.add(new Button(x, y + (h + gap), w, h, "ĐẤU BOSS", () -> manager.requestChange(ScreenId.BOSS_SELECT, null)).accent(Theme.BORDER_RED));
        buttons.add(new Button(x, y + 2 * (h + gap), w, h, "VÔ TẬN", () -> manager.requestChange(ScreenId.ENDLESS_LOBBY, null)).accent(Theme.BORDER_BLUE));
        buttons.add(new Button(x, y + 3 * (h + gap), w, h, "CỬA HÀNG", () -> manager.requestChange(ScreenId.SHOP, null)));
        buttons.add(new Button(x, y + 4 * (h + gap), w, h, "TÙY CHỌN", () -> manager.requestChange(ScreenId.OPTIONS, null)));
        buttons.add(new Button(x, y + 5 * (h + gap), w, h, "HƯỚNG DẪN", () -> manager.requestChange(ScreenId.HOW_TO_PLAY, null)));
        buttons.add(new Button(x, y + 6 * (h + gap), w, h, "CHƠI LẠI TỪ ĐẦU",
                () -> confirm.open("Xóa toàn bộ tiến trình và chơi lại từ đầu?", "Bản lưu cũ được cất thành file .old; Tùy chọn (độ khó, âm lượng) được giữ.", manager::resetGame))
                .accent(new Color(255, 140, 60)));
        buttons.add(new Button(x, y + 7 * (h + gap), w, h, "THOÁT", () -> confirm.open("Thoát game?", manager::quit)).accent(Theme.BORDER_RED));
    }

    @Override
    public void update(InputManager in) {
        tick++;
        coco.update();
        if (confirm.update(in)) return;
        buttons.update(in);
    }

    @Override
    public void render(Graphics2D g) {
        Theme.hints(g);
        bg.render(g);
        Theme.dim(g, 70);

        Theme.centered(g, "GÀ CHIẾN", GameConfig.SCREEN_WIDTH / 2, 100, Theme.GOLD, 66, true);
        Theme.centered(g, "Hành Trình Giành Lại Trái Tim", GameConfig.SCREEN_WIDTH / 2, 138, Theme.TEXT, 20, false);

        // Coco bay nhấp nhô bên trái
        int bob = Math.round((float) Math.sin(tick * 0.06) * 8);
        coco.draw(g, 110, 280 + bob);

        buttons.render(g);

        PlayerProfile p = manager.getProfile();
        Theme.text(g, "Lv " + p.getLevel() + "   Xu " + p.getGold(), 16, GameConfig.SCREEN_HEIGHT - 30, Theme.TEXT, 14, true);
        Theme.text(g, "↑↓ chọn   Enter xác nhận   hoặc dùng chuột", 16, GameConfig.SCREEN_HEIGHT - 10, Theme.MUTED, 12, false);
        if (manager.getNotice() != null) {
            Theme.centered(g, manager.getNotice(), GameConfig.SCREEN_WIDTH / 2, GameConfig.SCREEN_HEIGHT - 52, new Color(150, 240, 160), 16, true);
        }
        if (manager.getSaveWarning() != null) {
            Theme.text(g, manager.getSaveWarning(), 16, GameConfig.SCREEN_HEIGHT - 52, new Color(255, 190, 120), 12, false);
        }
        confirm.render(g);
    }
}
