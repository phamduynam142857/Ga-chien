package userinterface.widget;

import gameobject.data.GameData;
import gameobject.data.SkillDef;
import gameobject.manager.ShopService;
import gameobject.profile.PlayerProfile;
import gameobject.type.SkillBranch;
import gameobject.type.SkillType;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.function.Consumer;
import userinterface.InputManager;

/**
 * CÂY KỸ NĂNG dạng lưới 3 x 3 (khớp ảnh thiết kế): 3 cột nhánh Cựa Sắt (sát thương), Cánh Gió (tốc độ, né),
 * Trứng Vàng (hỗ trợ), mỗi nhánh 3 kỹ năng. Số chấm tròn = số cấp tối đa của kỹ năng. Dùng chung cho màn Cây kỹ năng
 * (overlay của Pause) và tab thứ ba của Cửa hàng. Chọn bằng chuột hoặc ←→↑↓, học bằng nhấp chuột hoặc Enter.
 * Bảng chỉ tiêu thụ cú nhấp rơi trúng một thẻ kỹ năng; cú nhấp ở chỗ khác (tab, nút Về menu) được trả lại cho màn chứa bảng.
 * Điểm kỹ năng: 1 điểm mỗi 3 cấp người chơi, dùng điểm chứ không tốn xu.
 */
public class SkillTreePanel {

    private static final int GAP = 12, HEADER_H = 44, FOOTER_H = 34;

    private int selRow = 0, selCol = 0;
    private int lastMouseX = -1, lastMouseY = -1;
    private final Consumer<SkillType> onLearned;
    private String message = "";
    private int messageTimer = 0;

    public SkillTreePanel(Consumer<SkillType> onLearned) { this.onLearned = onLearned; }

    // ===== BỐ CỤC =====

    private Rectangle card(Rectangle area, int row, int col) {
        int cw = (area.width - 2 * GAP) / 3;
        int ch = (area.height - HEADER_H - FOOTER_H - 4 * GAP) / 3;
        return new Rectangle(area.x + col * (cw + GAP), area.y + HEADER_H + GAP + row * (ch + GAP), cw, ch);
    }

    private SkillDef skillAt(int row, int col) {
        for (SkillDef d : GameData.get().allSkills()) if (d.row() == row + 1 && d.col() == col + 1) return d;
        return null;
    }

    // ===== CẬP NHẬT =====

    public void update(InputManager in, PlayerProfile p, Rectangle area) {
        if (messageTimer > 0) messageTimer--;
        if (in.consumePressed(KeyEvent.VK_UP)) selRow = Math.max(0, selRow - 1);
        if (in.consumePressed(KeyEvent.VK_DOWN)) selRow = Math.min(2, selRow + 1);
        if (in.consumePressed(KeyEvent.VK_LEFT)) selCol = Math.max(0, selCol - 1);
        if (in.consumePressed(KeyEvent.VK_RIGHT)) selCol = Math.min(2, selCol + 1);

        int mx = in.getMouseX(), my = in.getMouseY();
        boolean moved = mx != lastMouseX || my != lastMouseY;
        lastMouseX = mx; lastMouseY = my;
        boolean clicked = in.peekClick();       // không tiêu thụ: cú nhấp ngoài thẻ phải còn cho tab và nút của màn chứa bảng
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (!card(area, r, c).contains(mx, my)) continue;
                if (moved || clicked) { selRow = r; selCol = c; }
                if (clicked) { in.consumeClick(); learnSelected(p); }
            }
        }
        if (in.consumePressed(KeyEvent.VK_ENTER)) learnSelected(p);
    }

    private void learnSelected(PlayerProfile p) {
        SkillDef d = skillAt(selRow, selCol);
        if (d == null) return;
        if (p.getSkillTree().getRank(d.type()) >= d.maxRank()) { say("Kỹ năng đã đạt cấp tối đa"); return; }
        if (p.getAvailableSkillPoints() <= 0) { say("Hết điểm kỹ năng (nhận 1 điểm mỗi 3 cấp)"); return; }
        if (ShopService.learnSkill(p, d.type())) {
            say("Đã học: " + d.nameVi());
            if (onLearned != null) onLearned.accept(d.type());
        }
    }

    private void say(String s) { message = s; messageTimer = 160; }

    // ===== VẼ =====

    public void render(Graphics2D g, PlayerProfile p, Rectangle area) {
        for (int c = 0; c < 3; c++) header(g, area, c);
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                SkillDef d = skillAt(r, c);
                if (d != null) drawCard(g, p, d, card(area, r, c), r == selRow && c == selCol);
            }
        }
        int fy = area.y + area.height - FOOTER_H + 4;
        Theme.panel(g, area.x, fy, area.width, FOOTER_H - 4, Theme.BORDER_GOLD);
        Theme.text(g, "Điểm kỹ năng: ", area.x + 16, fy + 23, Theme.TEXT, 16, true);
        g.setFont(Theme.font(16, true));
        int w = g.getFontMetrics().stringWidth("Điểm kỹ năng: ");
        Theme.text(g, String.valueOf(p.getAvailableSkillPoints()), area.x + 16 + w, fy + 24, Theme.GOLD, 20, true);
        String hint = messageTimer > 0 ? message : "←→↑↓ chọn kỹ năng   Enter: học   (nhận 1 điểm mỗi 3 cấp)";
        g.setFont(Theme.font(13, false));
        int hw = g.getFontMetrics().stringWidth(hint);
        Theme.text(g, hint, area.x + area.width - 16 - hw, fy + 23, messageTimer > 0 ? new Color(255, 235, 140) : Theme.MUTED);
    }

    private void header(Graphics2D g, Rectangle area, int col) {
        Rectangle first = card(area, 0, col);
        SkillBranch b = branchOfCol(col);
        Color border = b == SkillBranch.IRON_SPUR ? Theme.BORDER_RED : b == SkillBranch.WIND_WING ? Theme.BORDER_BLUE : Theme.BORDER_GOLD;
        Color fill = b == SkillBranch.IRON_SPUR ? new Color(90, 40, 55) : b == SkillBranch.WIND_WING ? new Color(35, 80, 110) : new Color(95, 80, 45);
        g.setColor(fill);
        g.fillRoundRect(first.x, area.y, first.width, HEADER_H, 14, 14);
        g.setColor(border);
        g.drawRoundRect(first.x, area.y, first.width, HEADER_H, 14, 14);
        g.drawRoundRect(first.x + 1, area.y + 1, first.width - 2, HEADER_H - 2, 12, 12);
        String[] names = branchNames(b);
        Theme.centered(g, names[0], first.x + first.width / 2, area.y + 22, Theme.TEXT, 19, true);
        Theme.centered(g, names[1], first.x + first.width / 2, area.y + 38, Theme.MUTED, 11, false);
    }

    private static SkillBranch branchOfCol(int col) { return SkillBranch.values()[col]; }

    private static String[] branchNames(SkillBranch b) {
        return switch (b) {
            case IRON_SPUR -> new String[]{"Cựa Sắt", "Sát thương"};
            case WIND_WING -> new String[]{"Cánh Gió", "Tốc độ, né"};
            case GOLDEN_EGG -> new String[]{"Trứng Vàng", "Hỗ trợ"};
        };
    }

    private void drawCard(Graphics2D g, PlayerProfile p, SkillDef d, Rectangle r, boolean selected) {
        int rank = p.getSkillTree().getRank(d.type());
        boolean maxed = rank >= d.maxRank();
        boolean canLearn = !maxed && p.getAvailableSkillPoints() > 0;
        Color border = d.branch() == SkillBranch.IRON_SPUR ? Theme.BORDER_RED
                : d.branch() == SkillBranch.WIND_WING ? Theme.BORDER_BLUE : Theme.BORDER_GOLD;
        g.setColor(selected ? new Color(45, 60, 115, 240) : new Color(18, 22, 48, 235));
        g.fillRoundRect(r.x, r.y, r.width, r.height, 14, 14);
        g.setColor(selected ? Color.WHITE : border);
        g.drawRoundRect(r.x, r.y, r.width, r.height, 14, 14);
        g.drawRoundRect(r.x + 1, r.y + 1, r.width - 2, r.height - 2, 12, 12);
        if (selected) g.drawRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 10, 10);

        Theme.text(g, d.nameVi(), r.x + 14, r.y + 26, Theme.TEXT, 19, true);
        for (int i = 0; i < d.maxRank(); i++) {           // chấm tròn theo số cấp tối đa
            int px = r.x + r.width - 18 - (d.maxRank() - 1 - i) * 18;
            g.setColor(i < rank ? Theme.GOLD : new Color(40, 44, 70));
            g.fillOval(px - 6, r.y + 14, 13, 13);
            g.setColor(new Color(170, 175, 200));
            g.drawOval(px - 6, r.y + 14, 13, 13);
        }
        int ty = r.y + 50;
        for (String line : Theme.wrap(g, d.descriptionVi(), 14, false, r.width - 28)) {
            Theme.text(g, line, r.x + 14, ty, Theme.MUTED, 14, false);
            ty += 18;
        }
        if (selected) {
            String label = maxed ? "TỐI ĐA" : canLearn ? "Enter: học" : "Hết điểm";
            Color c = maxed ? Theme.GOLD : canLearn ? new Color(130, 240, 140) : new Color(160, 165, 185);
            g.setFont(Theme.font(14, true));
            Theme.text(g, label, r.x + r.width - 14 - g.getFontMetrics().stringWidth(label), r.y + r.height - 12, c);
        } else if (maxed) {
            g.setFont(Theme.font(12, true));
            Theme.text(g, "TỐI ĐA", r.x + r.width - 14 - g.getFontMetrics().stringWidth("TỐI ĐA"), r.y + r.height - 12, Theme.GOLD);
        }
    }

    public SkillType getSelectedType() {
        SkillDef d = skillAt(selRow, selCol);
        return d == null ? null : d.type();
    }

    public List<SkillDef> skills() { return GameData.get().allSkills(); }
}
