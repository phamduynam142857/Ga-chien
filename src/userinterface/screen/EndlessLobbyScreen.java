package userinterface.screen;

import animation.AssetLoader;
import animation.GameConfig;
import animation.ScrollingBackground;
import gameobject.data.EndlessWaveDef;
import gameobject.data.GameData;
import gameobject.data.GameRules;
import gameobject.manager.SessionConfig;
import gameobject.profile.PlayerProfile;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import userinterface.InputManager;
import userinterface.Screen;
import userinterface.ScreenId;
import userinterface.widget.Button;
import userinterface.widget.ButtonList;
import userinterface.widget.Theme;

/**
 * SẢNH VÔ TẬN: kỷ lục, đường đi 15 wave (boss ở wave 3, 6, 9, 12, 15), luật tăng tiến mỗi vòng, nút Bắt đầu.
 * Vô tận không có thắng: ván kết thúc khi hết máu, kỷ lục được ghi vào hồ sơ.
 */
public class EndlessLobbyScreen extends Screen {

    private static final int CHIP = 52, CHIP_GAP = 8;

    private final ScrollingBackground bg = new ScrollingBackground("endless_bg");
    private final ScrollingBackground clouds = new ScrollingBackground("endless_clouds");
    private final ButtonList buttons = new ButtonList();
    private final List<BufferedImage> bossIcons = new ArrayList<>();      // null cho wave thường

    @Override
    public void onEnter(Object params) {
        bossIcons.clear();
        for (EndlessWaveDef w : GameData.get().endlessWaves()) {
            bossIcons.add(w.isBossWave() ? fit(AssetLoader.loadSprite(GameData.get().boss(w.bossType()).sprite())[0], CHIP - 10, CHIP - 22) : null);
        }
        buttons.clear();
        int bw = 220, bh = 46, gap = 20, x = (GameConfig.SCREEN_WIDTH - (2 * bw + gap)) / 2, y = 500;
        buttons.add(new Button(x, y, bw, bh, "BẮT ĐẦU", () -> manager.startSession(SessionConfig.endless(manager.getProfile()))).accent(Theme.BORDER_GOLD));
        buttons.add(new Button(x + bw + gap, y, bw, bh, "QUAY LẠI", () -> manager.requestChange(ScreenId.MENU, null)));
    }

    private static BufferedImage fit(BufferedImage src, int w, int h) {
        double k = Math.min(w / (double) src.getWidth(), h / (double) src.getHeight());
        int dw = Math.max(1, (int) Math.round(src.getWidth() * k)), dh = Math.max(1, (int) Math.round(src.getHeight() * k));
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(src, (w - dw) / 2, (h - dh) / 2, dw, dh, null);
        g.dispose();
        return out;
    }

    @Override
    public void update(InputManager in) {
        bg.update();
        clouds.update();
        if (in.consumePressed(KeyEvent.VK_ESCAPE)) { manager.requestChange(ScreenId.MENU, null); return; }
        buttons.update(in);
    }

    @Override
    public void render(Graphics2D g) {
        Theme.hints(g);
        bg.render(g);
        clouds.render(g);
        Theme.dim(g, 120);
        int cx = GameConfig.SCREEN_WIDTH / 2;
        Theme.centered(g, "VÔ TẬN", cx, 84, Theme.GOLD, 54, true);
        Theme.centered(g, "Đánh quái và boss không ngừng để lấy EXP và xu. Hết 15 wave, vòng mới bắt đầu và quái mạnh hơn.", cx, 116, Theme.MUTED, 15, false);

        PlayerProfile p = manager.getProfile();
        GameRules r = GameData.get().rules();

        // đường đi 15 wave
        List<EndlessWaveDef> waves = GameData.get().endlessWaves();
        int n = waves.size();
        int total = n * CHIP + (n - 1) * CHIP_GAP;
        int x0 = (GameConfig.SCREEN_WIDTH - total) / 2, y0 = 150;
        Theme.panel(g, x0 - 14, y0 - 14, total + 28, CHIP + 54, Theme.BORDER_BLUE);
        for (int i = 0; i < n; i++) {
            EndlessWaveDef w = waves.get(i);
            int x = x0 + i * (CHIP + CHIP_GAP);
            boolean boss = w.isBossWave();
            g.setColor(boss ? new Color(120, 30, 40, 220) : new Color(25, 35, 70, 220));
            g.fillRoundRect(x, y0, CHIP, CHIP, 10, 10);
            g.setColor(boss ? Theme.BORDER_RED : new Color(120, 140, 200));
            g.drawRoundRect(x, y0, CHIP, CHIP, 10, 10);
            if (boss) g.drawImage(bossIcons.get(i), x + 5, y0 + 3, null);
            Theme.centered(g, String.valueOf(w.wave()), x + CHIP / 2, y0 + CHIP - 6, boss ? new Color(255, 200, 190) : Theme.TEXT, 14, true);
        }
        Theme.centered(g, "Ô đỏ là wave boss. Boss luôn ở bản đầy đủ và gọi thêm quái hộ tống.", cx, y0 + CHIP + 28, Theme.MUTED, 13, false);

        // kỷ lục
        int py = 270;
        Theme.panel(g, 60, py, 400, 200, Theme.BORDER_GOLD);
        Theme.text(g, "KỶ LỤC", 84, py + 38, Theme.GOLD, 22, true);
        recordRow(g, "Wave đã qua nhiều nhất", p.getEndlessBestWave() > 0 ? String.valueOf(p.getEndlessBestWave()) : "chưa có", py + 80);
        int bestCycle = p.getEndlessBestWave() > 0 ? (p.getEndlessBestWave() - 1) / n + 1 : 0;
        recordRow(g, "Vòng cao nhất", bestCycle > 0 ? String.valueOf(bestCycle) : "chưa có", py + 112);
        recordRow(g, "Điểm cao nhất", p.getEndlessBestScore() > 0 ? String.format("%,d", p.getEndlessBestScore()) : "chưa có", py + 144);
        Theme.text(g, "Độ khó: " + GameData.get().difficulty(p.getSettings().getDifficulty()).nameVi() + " (đổi ở Tùy chọn)", 84, py + 180, Theme.MUTED, 13, false);

        // luật tăng tiến
        Theme.panel(g, 520, py, 420, 200, Theme.BORDER_RED);
        Theme.text(g, "MỖI VÒNG MỚI", 544, py + 38, Theme.RED, 22, true);
        String[] lines = {
                "Máu quái +" + pct(r.endlessHpPerCycle()),
                "Sát thương quái +" + pct(r.endlessDamagePerCycle()),
                "Tốc độ quái +" + pct(r.endlessSpeedPerCycle()) + " (tối đa x" + String.format("%.1f", r.endlessSpeedCap()) + ")",
                "Thưởng EXP, xu +" + pct(r.endlessRewardPerCycle()),
                "Chết thì kết thúc, xu và EXP đã nhặt vẫn được giữ"
        };
        int ly = py + 76;
        for (String s : lines) { Theme.text(g, s, 544, ly, Theme.TEXT, 15, false); ly += 26; }

        buttons.render(g);
    }

    private static String pct(float v) { return Math.round(v * 100) + "%"; }

    private void recordRow(Graphics2D g, String label, String value, int y) {
        Theme.text(g, label, 84, y, Theme.MUTED, 16, false);
        g.setFont(Theme.font(18, true));
        Theme.text(g, value, 436 - g.getFontMetrics().stringWidth(value), y, Theme.TEXT);
    }
}
