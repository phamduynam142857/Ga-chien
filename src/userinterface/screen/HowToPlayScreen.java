package userinterface.screen;

import animation.AssetLoader;
import animation.GameConfig;
import animation.ScrollingBackground;
import gameobject.data.GameData;
import gameobject.data.GameRules;
import gameobject.data.ItemDef;
import gameobject.data.WeaponDef;
import gameobject.type.ItemType;
import gameobject.type.WeaponType;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import userinterface.InputManager;
import userinterface.Screen;
import userinterface.ScreenId;
import userinterface.widget.Button;
import userinterface.widget.Theme;

/**
 * HƯỚNG DẪN: bốn trang (Điều khiển, Vật phẩm, Vũ khí, Chế độ chơi). Số liệu vật phẩm, vũ khí và luật Vô Tận
 * đọc thẳng từ dữ liệu game nên không lệch khi chỉnh cân bằng. ←→ hoặc A/D đổi trang, hoặc nhấp vào tên trang; Esc về Menu.
 */
public class HowToPlayScreen extends Screen {

    public static final String[] TABS = {"ĐIỀU KHIỂN", "VẬT PHẨM", "VŨ KHÍ", "CHẾ ĐỘ CHƠI"};
    private static final Rectangle PANEL = new Rectangle(40, 118, 920, 372);

    private ScrollingBackground bg;
    private int page;
    private Button back;

    @Override
    public void onEnter(Object params) {
        bg = new ScrollingBackground("menu");
        page = 0;
        back = new Button(30, GameConfig.SCREEN_HEIGHT - 70, 150, 42, "QUAY LẠI", this::leave).accent(Theme.BORDER_RED);
    }

    private void leave() { manager.requestChange(ScreenId.MENU, null); }

    private Rectangle tabRect(int i) {
        int w = 200, gap = 14, total = TABS.length * w + (TABS.length - 1) * gap;
        return new Rectangle((GameConfig.SCREEN_WIDTH - total) / 2 + i * (w + gap), 72, w, 36);
    }

    public int getPage() { return page; }

    @Override
    public void update(InputManager in) {
        bg.update();
        if (in.consumePressed(KeyEvent.VK_ESCAPE)) { leave(); return; }
        if (in.consumePressed(KeyEvent.VK_RIGHT) || in.consumePressed(KeyEvent.VK_D)) page = (page + 1) % TABS.length;
        if (in.consumePressed(KeyEvent.VK_LEFT) || in.consumePressed(KeyEvent.VK_A)) page = (page + TABS.length - 1) % TABS.length;
        if (in.consumePressed(KeyEvent.VK_ENTER) || in.consumePressed(KeyEvent.VK_SPACE)) { leave(); return; }
        if (in.consumeClick()) {
            int mx = in.getMouseX(), my = in.getMouseY();
            for (int i = 0; i < TABS.length; i++) if (tabRect(i).contains(mx, my)) page = i;
            if (back.contains(mx, my)) leave();
        }
    }

    @Override
    public void render(Graphics2D g) {
        Theme.hints(g);
        bg.render(g);
        Theme.dim(g, 170);
        Theme.centered(g, "HƯỚNG DẪN", GameConfig.SCREEN_WIDTH / 2, 52, Theme.GOLD, 34, true);
        for (int i = 0; i < TABS.length; i++) {
            Rectangle r = tabRect(i);
            boolean on = i == page;
            g.setColor(on ? new Color(50, 70, 130, 235) : new Color(18, 24, 48, 215));
            g.fillRoundRect(r.x, r.y, r.width, r.height, 12, 12);
            g.setColor(on ? Color.WHITE : Theme.BORDER_BLUE);
            g.drawRoundRect(r.x, r.y, r.width, r.height, 12, 12);
            Theme.centered(g, TABS[i], r.x + r.width / 2, r.y + 24, on ? Theme.GOLD : Theme.TEXT, 16, true);
        }
        Theme.panel(g, PANEL.x, PANEL.y, PANEL.width, PANEL.height, Theme.BORDER_BLUE);
        switch (page) {
            case 0 -> controls(g);
            case 1 -> items(g);
            case 2 -> weapons(g);
            default -> modes(g);
        }
        back.render(g, false);
        Theme.centered(g, "←  →  đổi trang        Esc  quay lại", GameConfig.SCREEN_WIDTH / 2, GameConfig.SCREEN_HEIGHT - 40, Theme.MUTED, 14, false);
    }

    // ===== TRANG 1: ĐIỀU KHIỂN =====

    private void controls(Graphics2D g) {
        GameRules r = GameData.get().rules();
        String[][] rows = {
                {"W A S D|← ↑ ↓ →", "Di chuyển. Súng của Coco tự bắn liên tục, không cần bấm."},
                {"Shift", "Lướt nhanh, bất tử trong tích tắc (học kỹ năng Lướt Nhanh trong Cây kỹ năng, có thời gian hồi)."},
                {"R", "Quạ Sấm: quét sạch quái xung quanh (mở khóa khi thắng màn " + r.thunderCrowUnlockAfterStage() + " Cốt truyện, có thời gian hồi)."},
                {"P|Esc", "Tạm dừng. Trong Tạm dừng mở được Cây kỹ năng và Cài đặt, hoặc thoát về Menu."},
                {"Enter|Space", "Chọn nút, xem tiếp hội thoại. Chuột rê và nhấp vào nút cũng được."},
        };
        int y = PANEL.y + 48;
        for (String[] row : rows) {
            int x = PANEL.x + 30;
            for (String k : row[0].split("\\|")) x = keycaps(g, k, x, y) + 12;
            int tx = PANEL.x + 400;
            int ly = y + 6;
            for (String l : Theme.wrap(g, row[1], 17, false, PANEL.width - 430)) { Theme.text(g, l, tx, ly, Theme.TEXT, 17, false); ly += 24; }
            y += 62;
        }
        Theme.text(g, "Mẹo: nhặt xu và vật phẩm rơi ra; ở Cốt truyện và Đấu Boss, xu tự bay về phía Coco khi hạ boss.", PANEL.x + 30, PANEL.y + PANEL.height - 20, Theme.MUTED, 14, false);
    }

    /** Vẽ các phím cách nhau bởi dấu cách trong s; trả về x sau phím cuối. */
    private int keycaps(Graphics2D g, String s, int x, int y) {
        for (String k : s.split(" ")) {
            int w = Math.max(34, Theme.textWidth(g, k, 17, true) + 18);
            g.setColor(new Color(30, 40, 75));
            g.fillRoundRect(x, y - 16, w, 32, 8, 8);
            g.setColor(Theme.BORDER_GOLD);
            g.drawRoundRect(x, y - 16, w, 32, 8, 8);
            Theme.centered(g, k, x + w / 2, y + 6, Theme.GOLD, 17, true);
            x += w + 6;
        }
        return x;
    }

    // ===== TRANG 2: VẬT PHẨM =====

    private void items(Graphics2D g) {
        int fps = GameConfig.FPS;
        int y = PANEL.y + 42;
        for (ItemType t : ItemType.values()) {
            ItemDef d = GameData.get().item(t);
            String text = switch (t) {
                case COIN -> "Cộng " + d.value() + " xu (nhân hệ số thưởng của độ khó). Xu dùng mua vũ khí, nâng cấp ở Cửa hàng.";
                case PADDY -> "Hồi " + d.value() + " máu.";
                case RED_WORM -> "Bắn nhanh hơn trong " + String.format("%.0f", d.value() / (float) fps) + " giây. Nhặt thêm khi đang có hiệu ứng chỉ làm mới thời gian.";
                case STRAW_SHIELD -> "Chặn mọi sát thương trong " + String.format("%.1f", d.value() / (float) fps) + " giây.";
                case STAR -> "Vũ khí +1 cấp trong màn này (tối đa 5 cấp). Khi đã đủ cấp thì đổi thành EXP hoặc xu.";
            };
            icon(g, AssetLoader.loadSprite(d.sprite())[0], PANEL.x + 34, y - 28, 44);
            Theme.text(g, d.nameVi(), PANEL.x + 100, y - 6, Theme.GOLD, 19, true);
            int ly = y + 16;
            for (String l : Theme.wrap(g, text, 16, false, PANEL.width - 150)) { Theme.text(g, l, PANEL.x + 100, ly, Theme.TEXT, 16, false); ly += 21; }
            y += 70;
        }
    }

    // ===== TRANG 3: VŨ KHÍ =====

    private void weapons(Graphics2D g) {
        int y = PANEL.y + 40;
        for (WeaponType t : WeaponType.values()) {
            if (t.name().startsWith("ENEMY")) continue;
            WeaponDef d = GameData.get().weapon(t);
            if (d.playerOnly() && d.price() <= 0) continue;
            String trait = switch (d.behavior()) {
                case NORMAL -> "Đạn bay thẳng";
                case EXPLOSIVE -> "Nổ diện rộng";
                case HOMING -> "Tự dẫn hướng tới quái gần nhất";
            };
            icon(g, AssetLoader.loadSprite(d.gunSprite())[0], PANEL.x + 30, y - 26, 48);
            Theme.text(g, d.nameVi(), PANEL.x + 100, y - 4, Theme.GOLD, 19, true);
            String stat = "Sát thương " + d.damage() + "   Tốc bắn " + String.format("%.1f", d.shotsPerSecondAt(0)) + " viên/giây   " + trait;
            Theme.text(g, stat, PANEL.x + 100, y + 20, Theme.TEXT, 16, false);
            String price = d.price() <= 0 ? "Có sẵn" : d.price() + " xu";
            Theme.text(g, price, PANEL.x + PANEL.width - 130, y - 4, d.price() <= 0 ? Theme.GREEN : Theme.GOLD, 18, true);
            y += 70;
        }
        Theme.text(g, "Mua ở Cửa hàng, nâng cấp mỗi cấp tăng sát thương và tốc bắn. Ngôi Sao tăng cấp tạm thời trong màn.", PANEL.x + 30, PANEL.y + PANEL.height - 20, Theme.MUTED, 14, false);
    }

    // ===== TRANG 4: CHẾ ĐỘ CHƠI =====

    private void modes(Graphics2D g) {
        GameRules r = GameData.get().rules();
        String[][] cols = {
                {"CỐT TRUYỆN", "Năm màn, mỗi màn nhiều wave rồi một boss.", "Thắng màn mở màn kế và kèm hội thoại.", "Chơi lại màn đã thắng chỉ nhận một nửa EXP và xu.",
                        "Câu trả lời trong hội thoại quyết định kết thúc."},
                {"ĐẤU BOSS", "Đấu lại boss đã gặp trong Cốt truyện.", "Boss ở đây dùng đầy đủ chiêu thức.", "Chọn boss ở màn chọn boss.",
                        "Thưởng theo độ khó đã chọn."},
                {"VÔ TẬN", "15 wave mỗi vòng, cứ 3 wave có một boss.", "Qua wave 15 sang vòng mới: quái mạnh hơn.",
                        "Mỗi vòng máu quái +" + pct(r.endlessHpPerCycle()) + ", sát thương +" + pct(r.endlessDamagePerCycle()) + ", thưởng +" + pct(r.endlessRewardPerCycle()) + ".",
                        "Hết máu là dừng; điểm và wave cao nhất được lưu."},
        };
        int cw = 280, gap = 20, x0 = PANEL.x + (PANEL.width - (3 * cw + 2 * gap)) / 2;
        Color[] colors = {Theme.BORDER_GOLD, Theme.BORDER_RED, Theme.BORDER_BLUE};
        for (int c = 0; c < cols.length; c++) {
            int x = x0 + c * (cw + gap), y = PANEL.y + 22;
            g.setColor(new Color(10, 14, 30, 160));
            g.fillRoundRect(x, y, cw, PANEL.height - 70, 14, 14);
            g.setColor(colors[c]);
            g.drawRoundRect(x, y, cw, PANEL.height - 70, 14, 14);
            Theme.centered(g, cols[c][0], x + cw / 2, y + 34, colors[c], 22, true);
            int ly = y + 70;
            for (int i = 1; i < cols[c].length; i++) {
                Theme.text(g, "•", x + 14, ly, colors[c], 16, true);
                for (String l : Theme.wrap(g, cols[c][i], 15, false, cw - 44)) { Theme.text(g, l, x + 32, ly, Theme.TEXT, 15, false); ly += 20; }
                ly += 10;
            }
        }
        Theme.centered(g, "Độ khó Dễ, Thường, Khó đổi trong Tùy chọn và ảnh hưởng máu, sát thương quái cùng thưởng.", GameConfig.SCREEN_WIDTH / 2, PANEL.y + PANEL.height - 18, Theme.MUTED, 14, false);
    }

    private static String pct(float v) { return Math.round(v * 100) + "%"; }

    private void icon(Graphics2D g, BufferedImage img, int x, int y, int size) {
        if (img == null) return;
        float s = Math.min(size / (float) img.getWidth(), size / (float) img.getHeight());
        int w = Math.round(img.getWidth() * s), h = Math.round(img.getHeight() * s);
        Object old = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.drawImage(img, x + (size - w) / 2, y + (size - h) / 2, w, h, null);
        if (old != null) g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, old);
    }
}
