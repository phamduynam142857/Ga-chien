package userinterface.screen;

import animation.Animator;
import animation.AssetLoader;
import animation.AudioManager;
import animation.GameConfig;
import animation.ScrollingBackground;
import gameobject.data.GameData;
import gameobject.data.WeaponDef;
import gameobject.manager.ShopService;
import gameobject.profile.NotEnoughCoinException;
import gameobject.profile.PlayerProfile;
import gameobject.profile.WeaponInventory;
import gameobject.type.WeaponType;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import userinterface.InputManager;
import userinterface.Screen;
import userinterface.ScreenId;
import userinterface.widget.Button;
import userinterface.widget.SkillTreePanel;
import userinterface.widget.Theme;

/**
 * TIỆM CỦA PI: 3 tab.
 *  - VŨ KHÍ: mua vũ khí mới, chọn vũ khí mang vào màn (mỗi màn một vũ khí)
 *  - NÂNG CẤP: nâng cấp vĩnh viễn vũ khí đã mua, tối đa 10 cấp, giá = giá gốc x (cấp hiện tại + 1)
 *  - CÂY KỸ NĂNG: cùng bảng với menu Tạm dừng, dùng điểm kỹ năng chứ không tốn xu
 * Bố cục: thanh thông tin trên cùng (Coco, cấp, máu, xu), tab, danh sách thẻ bên trái, chi tiết và hộp thoại Pi bên phải,
 * hàng nút dưới cùng. Vào từ Menu hoặc từ màn Kết quả (khi đó có nút TIẾP TỤC CHIẾN ĐẤU sang màn kế).
 * Pi chào bằng animation nói một lần rồi đứng yên. Mọi thao tác đều lưu hồ sơ ngay.
 * Điều khiển: chuột, hoặc Tab đổi tab, ↑↓ chọn, Enter mua/chọn/nâng cấp, N tiếp tục chiến đấu, Esc về Menu.
 */
public class ShopScreen extends Screen {

    private static final int TAB_WEAPONS = 0, TAB_UPGRADES = 1, TAB_SKILLS = 2;
    private static final String[] TAB_NAMES = {"VŨ KHÍ", "NÂNG CẤP", "CÂY KỸ NĂNG"};
    private static final Rectangle SKILL_AREA = new Rectangle(20, 128, 960, 394);
    private static final int CARD_H = 90, CARD_GAP = 8, LIST_X = 20, LIST_Y = 128, LIST_W = 470;
    private static final Rectangle DETAIL = new Rectangle(510, 128, 470, 394);

    private final ScrollingBackground bg = new ScrollingBackground("menu");
    private final SkillTreePanel skillPanel = new SkillTreePanel(t -> manager.saveNow());
    private final List<WeaponType> list = new ArrayList<>();
    private final Button[] tabButtons = new Button[3];
    private Button actionButton, backButton, nextButton;
    private Animator piTalk, piIdle;
    private int tab, selected, nextStage;
    private boolean fromResult;
    private String piLine = "";

    /** Tab đang mở: 0 Vũ khí, 1 Nâng cấp, 2 Cây kỹ năng. */
    public int getTab() { return tab; }
    private int lastMx = -1, lastMy = -1;

    @Override
    public void onEnter(Object params) {
        fromResult = params instanceof Integer;
        nextStage = fromResult ? (Integer) params : 0;
        tab = TAB_WEAPONS;
        selected = 0;
        piTalk = Animator.forSprite("pi_talk");     // chào: phát một lần rồi chuyển sang ảnh đứng yên
        piIdle = Animator.forSprite("pi");
        pi("greet");
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            tabButtons[i] = new Button(20 + i * 188, 80, 180, 38, TAB_NAMES[i], () -> switchTab(idx)).accent(Theme.BORDER_GOLD);
        }
        actionButton = new Button(DETAIL.x + 20, DETAIL.y + 222, 300, 42, "", this::doAction).accent(Theme.BORDER_GOLD);
        backButton = new Button(20, 538, 170, 42, "VỀ MENU", this::leave).accent(Theme.BORDER_RED);
        nextButton = new Button(690, 538, 290, 42, "TIẾP TỤC CHIẾN ĐẤU", this::continueFight).accent(Theme.BORDER_GOLD);
        if (nextStage <= 0) nextButton.disabled("đã hết màn");
        rebuildList();
    }

    // ===== ĐIỀU HƯỚNG =====

    private void leave() {
        manager.saveNow();
        manager.requestChange(ScreenId.MENU, null);
    }

    private void continueFight() {
        manager.saveNow();
        manager.startStory(nextStage);
    }

    private void switchTab(int t) {
        tab = t;
        selected = 0;
        rebuildList();
    }

    private void rebuildList() {
        list.clear();
        WeaponInventory inv = manager.getProfile().getWeaponInventory();
        for (WeaponType t : WeaponType.values()) {
            if (tab == TAB_WEAPONS || (tab == TAB_UPGRADES && inv.isOwned(t))) list.add(t);
        }
        selected = Math.max(0, Math.min(selected, list.size() - 1));
    }

    private Rectangle cardRect(int i) { return new Rectangle(LIST_X, LIST_Y + i * (CARD_H + CARD_GAP), LIST_W, CARD_H); }

    private void pi(String key) { piLine = GameData.get().piLine(key); }

    // ===== THAO TÁC MUA / CHỌN / NÂNG CẤP =====

    private void doAction() {
        if (tab == TAB_SKILLS || list.isEmpty()) return;
        PlayerProfile p = manager.getProfile();
        WeaponInventory inv = p.getWeaponInventory();
        WeaponType t = list.get(selected);
        try {
            if (tab == TAB_WEAPONS) {
                if (!inv.isOwned(t)) { ShopService.buyWeapon(p, t); AudioManager.get().play("ui_buy"); pi("buy_ok"); }
                else if (inv.getSelectedWeapon() != t) { ShopService.selectWeapon(p, t); pi("buy_ok"); }
                else pi("owned");
            } else {
                if (inv.isMaxLevel(t)) pi("max_level");
                else { ShopService.upgradeWeapon(p, t); AudioManager.get().play("ui_buy"); pi("upgrade_ok"); }
            }
            manager.saveNow();
        } catch (NotEnoughCoinException e) {
            AudioManager.get().play("ui_deny");
            pi("not_enough");
        }
    }

    // ===== CẬP NHẬT =====

    @Override
    public void update(InputManager in) {
        if (piTalk != null && !piTalk.isFinished()) piTalk.update();
        piIdle.update();

        if (in.consumePressed(KeyEvent.VK_ESCAPE)) { leave(); return; }
        if (in.consumePressed(KeyEvent.VK_TAB)) { switchTab((tab + 1) % 3); return; }
        if (fromResult && nextStage > 0 && in.consumePressed(KeyEvent.VK_N)) { continueFight(); return; }

        int mx = in.getMouseX(), my = in.getMouseY();
        if (tab == TAB_SKILLS) {
            skillPanel.update(in, manager.getProfile(), SKILL_AREA);
        } else {
            boolean moved = mx != lastMx || my != lastMy;
            if (in.consumePressed(KeyEvent.VK_UP)) selected = Math.max(0, selected - 1);
            if (in.consumePressed(KeyEvent.VK_DOWN)) selected = Math.min(list.size() - 1, selected + 1);
            if (moved) for (int i = 0; i < list.size(); i++) if (cardRect(i).contains(mx, my)) selected = i;
            if (in.consumePressed(KeyEvent.VK_ENTER)) doAction();
        }
        lastMx = mx; lastMy = my;

        if (in.consumeClick()) {
            for (Button b : tabButtons) if (b.contains(mx, my)) { b.click(); return; }
            if (backButton.contains(mx, my)) { backButton.click(); return; }
            if (fromResult && nextButton.contains(mx, my)) { nextButton.click(); return; }
            if (tab != TAB_SKILLS) {
                for (int i = 0; i < list.size(); i++) if (cardRect(i).contains(mx, my)) selected = i;
                if (actionButton.contains(mx, my)) actionButton.click();
            }
        }
    }

    // ===== VẼ =====

    @Override
    public void render(Graphics2D g) {
        Theme.hints(g);
        bg.render(g);
        Theme.dim(g, 165);
        PlayerProfile p = manager.getProfile();
        header(g, p);
        for (int i = 0; i < 3; i++) tabButtons[i].render(g, i == tab);

        if (tab == TAB_SKILLS) {
            skillPanel.render(g, p, SKILL_AREA);
        } else {
            drawList(g, p);
            drawDetail(g, p);
        }
        backButton.render(g, false);
        if (fromResult) nextButton.render(g, false);
        Theme.centered(g, "Tab đổi tab   ↑↓ chọn   Enter mua/chọn/nâng cấp   Esc về menu" + (fromResult && nextStage > 0 ? "   N tiếp tục" : ""),
                GameConfig.SCREEN_WIDTH / 2, 596, Theme.MUTED, 11, false);
    }

    private void header(Graphics2D g, PlayerProfile p) {
        Theme.panel(g, 8, 8, 984, 62);
        BufferedImage face = AssetLoader.loadSprite("portrait_coco")[0];
        g.drawImage(face, 16, 10, 58, 58, null);
        Theme.text(g, "Lv " + p.getLevel(), 84, 33, Theme.TEXT, 18, true);
        int maxHp = GameData.get().level(p.getLevel()).maxHp();
        Theme.bar(g, 84, 42, 180, 14, 1f, new Color(60, 200, 80), new Color(60, 0, 0));
        Theme.centered(g, maxHp + " / " + maxHp, 174, 54, Theme.TEXT, 11, false);
        Theme.centered(g, "TIỆM CỦA PI", GameConfig.SCREEN_WIDTH / 2, 48, Theme.GOLD, 30, true);
        g.drawImage(AssetLoader.loadSprite("coin")[0], 820, 24, null);
        Theme.text(g, String.valueOf(p.getGold()), 852, 48, Theme.GOLD, 24, true);
    }

    private void drawList(Graphics2D g, PlayerProfile p) {
        WeaponInventory inv = p.getWeaponInventory();
        for (int i = 0; i < list.size(); i++) {
            WeaponType t = list.get(i);
            WeaponDef d = GameData.get().weapon(t);
            Rectangle r = cardRect(i);
            Theme.panel(g, r.x, r.y, r.width, r.height, i == selected ? Color.WHITE : Theme.BORDER_BLUE);
            drawGun(g, d, r.x + 14, r.y + 10, 70, 70);
            Theme.text(g, d.nameVi(), r.x + 100, r.y + 32, Theme.TEXT, 19, true);
            if (tab == TAB_WEAPONS) {
                if (!inv.isOwned(t)) {
                    Color c = p.getGold() >= d.price() ? Theme.GOLD : Theme.RED;
                    Theme.text(g, d.price() + " xu", r.x + 100, r.y + 58, c, 16, true);
                } else {
                    boolean using = inv.getSelectedWeapon() == t;
                    Theme.text(g, using ? "Đang dùng" : "Đã sở hữu", r.x + 100, r.y + 58, using ? Theme.GREEN : Theme.MUTED, 15, true);
                }
            } else {
                Theme.text(g, "Cấp " + inv.getUpgradeLevel(t) + "/" + GameData.get().rules().maxWeaponUpgradeLevel(), r.x + 100, r.y + 58, Theme.MUTED, 15, true);
            }
            Theme.text(g, behaviorText(d), r.x + 100, r.y + 78, new Color(160, 170, 200), 12, false);
        }
    }

    private void drawDetail(Graphics2D g, PlayerProfile p) {
        Theme.panel(g, DETAIL.x, DETAIL.y, DETAIL.width, DETAIL.height, Theme.BORDER_GOLD);
        if (list.isEmpty()) return;
        WeaponType t = list.get(selected);
        WeaponDef d = GameData.get().weapon(t);
        WeaponInventory inv = p.getWeaponInventory();
        int level = inv.getUpgradeLevel(t);
        int max = GameData.get().rules().maxWeaponUpgradeLevel();
        int x = DETAIL.x + 20, y = DETAIL.y + 20;

        drawGun(g, d, x, y, 110, 130);
        Theme.text(g, d.nameVi(), x + 130, y + 30, Theme.GOLD, 26, true);
        String sub = tab == TAB_WEAPONS ? (inv.isOwned(t) ? "Đã sở hữu" : "Chưa sở hữu") : "Cấp nâng cấp " + level + "/" + max;
        Theme.text(g, sub, x + 130, y + 54, Theme.MUTED, 15, false);
        if (d.playerOnly()) Theme.text(g, "Chỉ người chơi dùng được", x + 130, y + 74, new Color(255, 190, 120), 12, false);

        boolean upgrading = tab == TAB_UPGRADES && !inv.isMaxLevel(t);
        int sy = y + 100;
        stat(g, x + 130, sy, "Sát thương", String.valueOf(d.damageAt(level)), upgrading ? String.valueOf(d.damageAt(level + 1)) : null);
        stat(g, x + 130, sy + 22, "Tốc bắn", String.format("%.1f", d.shotsPerSecondAt(level)),
                upgrading ? String.format("%.1f", d.shotsPerSecondAt(level + 1)) : null);
        Theme.text(g, "Tốc độ đạn: " + Math.round(d.projectileSpeed()), x + 130, sy + 44, Theme.MUTED, 14, false);
        Theme.text(g, behaviorText(d), x, y + 184, Theme.TEXT, 14, true);

        configureAction(g, p, t, d);
        actionButton.render(g, false);

        // Pi và hộp thoại
        Animator pi = (piTalk != null && !piTalk.isFinished()) ? piTalk : piIdle;
        pi.draw(g, DETAIL.x + 12, DETAIL.y + DETAIL.height - 124);
        int bx = DETAIL.x + 112, by = DETAIL.y + DETAIL.height - 120, bw = DETAIL.width - 126, bh = 106;
        Theme.panel(g, bx, by, bw, bh, new Color(255, 215, 110));
        Theme.text(g, "Pi", bx + 12, by + 22, Theme.GOLD, 14, true);
        int ty = by + 44;
        for (String line : Theme.wrap(g, piLine, 15, false, bw - 24)) {
            Theme.text(g, line, bx + 12, ty, Theme.TEXT, 15, false);
            ty += 20;
        }
    }

    private void stat(Graphics2D g, int x, int y, String label, String value, String next) {
        Theme.text(g, label + ": ", x, y, Theme.MUTED, 15, false);
        g.setFont(Theme.font(15, false));
        int w = g.getFontMetrics().stringWidth(label + ": ");
        Theme.text(g, value, x + w, y, Theme.TEXT, 16, true);
        if (next != null) {
            g.setFont(Theme.font(16, true));
            int vw = g.getFontMetrics().stringWidth(value);
            Theme.text(g, " → " + next, x + w + vw, y, Theme.GREEN, 16, true);
        }
    }

    /** Đặt chữ và trạng thái của nút hành động theo vũ khí đang chọn. */
    private void configureAction(Graphics2D g, PlayerProfile p, WeaponType t, WeaponDef d) {
        WeaponInventory inv = p.getWeaponInventory();
        String label;
        boolean enabled = true;
        if (tab == TAB_WEAPONS) {
            if (!inv.isOwned(t)) label = "MUA NGAY – " + d.price() + " xu";
            else if (inv.getSelectedWeapon() == t) { label = "ĐANG DÙNG"; enabled = false; }
            else label = "CHỌN VŨ KHÍ";
        } else {
            if (inv.isMaxLevel(t)) { label = "TỐI ĐA"; enabled = false; }
            else label = "NÂNG CẤP – " + inv.getUpgradeCost(t) + " xu";
        }
        Button b = new Button(actionButton.getBounds().x, actionButton.getBounds().y, 300, 42, label, this::doAction)
                .accent(Theme.BORDER_GOLD);
        if (!enabled) b.disabled("");
        actionButton = b;
    }

    private static String behaviorText(WeaponDef d) {
        return switch (d.behavior()) {
            case NORMAL -> "Đạn thẳng";
            case EXPLOSIVE -> "Nổ diện rộng, bán kính " + d.blastRadius();
            case HOMING -> "Tự dẫn về quái gần nhất";
        };
    }

    /** Vẽ sprite súng vừa khít khung w x h (giữ tỉ lệ, căn giữa). */
    private void drawGun(Graphics2D g, WeaponDef d, int x, int y, int w, int h) {
        BufferedImage img = AssetLoader.loadSprite(d.gunSprite())[0];
        float k = Math.min(w / (float) img.getWidth(), h / (float) img.getHeight());
        int dw = Math.round(img.getWidth() * k), dh = Math.round(img.getHeight() * k);
        g.drawImage(img, x + (w - dw) / 2, y + (h - dh) / 2, dw, dh, null);
    }
}
