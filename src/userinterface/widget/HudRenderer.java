package userinterface.widget;

import animation.AssetLoader;
import animation.GameConfig;
import gameobject.Player;
import gameobject.Weapon;
import gameobject.manager.GameSession;
import gameobject.manager.StageRunner;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

/**
 * HUD trong ván (vẽ đè lên thế giới, không rung theo màn hình):
 * bảng trái (cấp, máu, EXP, gợi ý điểm kỹ năng, vũ khí), bảng phải (điểm, xu), nhãn wave ở giữa phía trên
 * (trắng, đỏ kèm "- BOSS" khi tới boss), các hiệu ứng đang chạy (khiên, Sâu Đỏ, hồi chiêu lướt).
 */
public class HudRenderer {

    public void render(Graphics2D g, GameSession s) {
        Player p = s.getPlayer();
        left(g, p);
        right(g, p);
        waveLabel(g, s.getRunner());
        buffs(g, p);
        special(g, p);
    }

    private void left(Graphics2D g, Player p) {
        Theme.panel(g, 8, 8, 300, 94);
        Theme.text(g, "Lv " + p.getLevel(), 18, 29, Theme.TEXT, 15, true);
        Theme.bar(g, 62, 14, 230, 16, p.getHpRatio(), new Color(60, 200, 80), new Color(60, 0, 0));
        Theme.centered(g, p.getHp() + " / " + p.getMaxHp(), 177, 27, Theme.TEXT, 12, false);
        float expRatio = p.getExpToNext() <= 0 ? 1f : p.getExp() / (float) p.getExpToNext();
        Theme.bar(g, 62, 36, 230, 10, expRatio, Theme.BLUE, new Color(20, 30, 60));
        Theme.text(g, "EXP " + p.getExp() + "/" + p.getExpToNext(), 18, 47, new Color(190, 215, 255), 12, false);
        if (p.getAvailableSkillPoints() > 0) {
            Theme.text(g, p.getAvailableSkillPoints() + " điểm kỹ năng (Esc → Cây kỹ năng)", 18, 66, new Color(255, 230, 120), 12, true);
        }
        Weapon w = p.getWeapon();
        if (w != null) Theme.text(g, w.getName() + "  cấp " + w.getLevel() + "  dame " + w.getDamage(), 18, 92, Theme.TEXT, 12, false);
    }

    private void right(Graphics2D g, Player p) {
        int x = GameConfig.SCREEN_WIDTH - 218;
        Theme.panel(g, x, 8, 210, 58);
        Theme.text(g, "ĐIỂM", x + 10, 25, new Color(190, 200, 230), 12, false);
        Theme.text(g, String.format("%,d", p.getScore()), x + 10, 49, Theme.TEXT, 22, true);
        BufferedImage coin = AssetLoader.loadSprite("coin")[0];
        g.drawImage(coin, x + 118, 30, null);
        Theme.text(g, String.valueOf(p.getGold()), x + 144, 46, Theme.GOLD, 15, true);
    }

    private void waveLabel(Graphics2D g, StageRunner r) {
        if (r == null) return;
        Theme.outlined(g, r.getWaveLabel(), GameConfig.SCREEN_WIDTH / 2, 28, r.isBossWave() ? Theme.RED : Color.WHITE, 20);
    }

    private void buffs(Graphics2D g, Player p) {
        int bx = GameConfig.SCREEN_WIDTH - 218, by = 74;
        if (p.getShieldFramesLeft() > 0) { buff(g, bx, by, "straw_shield", p.getShieldFramesLeft()); bx += 66; }
        if (p.getFireBoostFramesLeft() > 0) { buff(g, bx, by, "red_worm", p.getFireBoostFramesLeft()); bx += 66; }
        if (p.getStats().hasDash) {
            Theme.text(g, "Lướt", bx, by + 16, Theme.TEXT, 12, false);
            Theme.bar(g, bx + 34, by + 6, 50, 8, p.getDashReadyRatio(), new Color(120, 220, 255), new Color(20, 40, 60));
        }
    }

    /** Chiêu cuối (phím R): góc trái dưới, thanh hồi chiêu; sáng lên khi sẵn sàng. */
    private void special(Graphics2D g, Player p) {
        if (!p.hasSpecialSkill()) return;
        var sk = p.getSpecialSkill();
        int x = 8, y = GameConfig.SCREEN_HEIGHT - 44, w = 176, h = 34;
        boolean ready = sk.isReady();
        Theme.panel(g, x, y, w, h, ready ? new Color(130, 170, 255) : Theme.PANEL_BORDER);
        Theme.text(g, "[R] " + sk.getName(), x + 10, y + 15, ready ? Color.WHITE : Theme.MUTED, 12, true);
        Theme.bar(g, x + 10, y + 21, w - 20, 7, sk.isActive() ? 1f : sk.getReadyRatio(),
                ready || sk.isActive() ? new Color(150, 190, 255) : new Color(90, 110, 170), new Color(20, 30, 60));
    }

    private void buff(Graphics2D g, int x, int y, String spriteId, int framesLeft) {
        g.drawImage(AssetLoader.loadSprite(spriteId)[0], x, y, null);
        Theme.text(g, String.format("%.1fs", framesLeft / (float) GameConfig.FPS), x + 28, y + 17, Theme.TEXT, 12, false);
    }
}
