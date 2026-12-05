package userinterface.screen;

import animation.AssetLoader;
import animation.AudioManager;
import animation.GameConfig;
import animation.ScrollingBackground;
import gameobject.data.DialogueChoice;
import gameobject.data.DialogueLine;
import gameobject.profile.StoryProgress;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.List;
import userinterface.InputManager;
import userinterface.Screen;
import userinterface.widget.Button;
import userinterface.widget.ButtonList;
import userinterface.widget.Theme;

/**
 * HỘI THOẠI: từng dòng hiện dần (gõ chữ), có chân dung người nói và có thể có lựa chọn cộng điểm Lòng Dũng Cảm.
 * Dùng cho đoạn đầu màn (PRE), giữa màn 3 (MID, overlay trên màn đang chơi) và cuối màn (POST).
 *
 * Điều khiển: Enter, Space hoặc nhấp chuột để hiện hết chữ rồi sang dòng kế; Esc bỏ qua (dừng ở câu hỏi lựa chọn chưa trả lời).
 * Lựa chọn: ↑↓ hoặc W/S để chọn, Enter hoặc nhấp chuột để xác nhận.
 */
public class DialogueScreen extends Screen {

    private static final float CHARS_PER_FRAME = 1.6f;
    private static final int BOX_X = 40, BOX_Y = 405, BOX_W = 920, BOX_H = 160;
    private static final int PORTRAIT = 220;

    private DialogueRequest req;
    private List<DialogueLine> lines;
    private ScrollingBackground bg;
    private int index;
    private float shown;
    private boolean done;
    private int frame;
    private final ButtonList choiceButtons = new ButtonList();

    @Override
    public void onEnter(Object params) {
        req = (DialogueRequest) params;
        lines = req.script().section(req.section());
        bg = req.overlay() || req.background() == null ? null : new ScrollingBackground(req.background());
        index = 0;
        shown = 0;
        done = false;
        frame = 0;
        choiceButtons.clear();
        if (lines.isEmpty()) finish();
    }

    @Override
    public void update(InputManager in) {
        if (done) return;
        frame++;
        if (bg != null) bg.update();
        DialogueLine line = lines.get(index);
        boolean fully = shown >= line.text().length();
        if (!fully) shown = Math.min(line.text().length(), shown + CHARS_PER_FRAME);

        if (line.hasChoices() && fully) {
            if (choiceButtons.size() == 0) buildChoices(line);
            choiceButtons.update(in);
            if (in.consumePressed(KeyEvent.VK_W)) choiceButtons.select(Math.max(0, choiceButtons.getSelected() - 1));
            if (in.consumePressed(KeyEvent.VK_S)) choiceButtons.select(Math.min(choiceButtons.size() - 1, choiceButtons.getSelected() + 1));
            in.consumePressed(KeyEvent.VK_ESCAPE);          // không bỏ qua được câu hỏi
            return;
        }
        if (in.consumePressed(KeyEvent.VK_ESCAPE)) { skip(); return; }
        boolean advance = in.consumePressed(KeyEvent.VK_ENTER) | in.consumePressed(KeyEvent.VK_SPACE) | in.consumeClick();
        if (!advance) return;
        if (!fully) shown = line.text().length();
        else next();
    }

    private void buildChoices(DialogueLine line) {
        choiceButtons.clear();
        boolean right = !line.portraitId().isEmpty() && !line.portraitId().equals("portrait_coco");
        int w = 620, h = 46, gap = 12, n = line.choices().size();
        int x = right ? 60 : GameConfig.SCREEN_WIDTH - 60 - w;      // né chân dung của người nói
        int y = BOX_Y - 30 - n * (h + gap);
        for (int i = 0; i < n; i++) {
            DialogueChoice c = line.choices().get(i);
            choiceButtons.add(new Button(x, y + i * (h + gap), w, h, c.text(), () -> choose(c)).accent(Theme.BORDER_GOLD));
        }
    }

    private void choose(DialogueChoice c) {
        manager.getProfile().getStoryProgress().answer(c.choiceId(), c.result(), c.courageDelta());
        choiceButtons.clear();
        next();
    }

    private void next() {
        choiceButtons.clear();
        if (++index >= lines.size()) { finish(); return; }
        shown = 0;
        AudioManager.get().play("dialogue");
    }

    /** Esc: nhảy tới câu hỏi lựa chọn kế tiếp; nếu không còn thì kết thúc. */
    private void skip() {
        for (int i = index; i < lines.size(); i++) {
            if (lines.get(i).hasChoices()) {
                index = i;
                shown = lines.get(i).text().length();
                choiceButtons.clear();
                return;
            }
        }
        finish();
    }

    private void finish() {
        if (done) return;
        done = true;
        StoryProgress sp = manager.getProfile().getStoryProgress();
        if (req.seenKey() != null) sp.markSeen(req.seenKey());
        manager.saveNow();
        if (req.overlay()) manager.popOverlay();
        if (req.onDone() != null) req.onDone().run();
    }

    @Override
    public void render(Graphics2D g) {
        if (done || lines.isEmpty()) return;
        Theme.hints(g);
        if (bg != null) { bg.render(g); Theme.dim(g, 130); } else Theme.dim(g, 150);

        DialogueLine line = lines.get(index);
        boolean right = !line.portraitId().isEmpty() && !line.portraitId().equals("portrait_coco");
        if (!line.portraitId().isEmpty()) drawPortrait(g, line.portraitId(), right);

        Theme.panel(g, BOX_X, BOX_Y, BOX_W, BOX_H, line.isNarration() ? Theme.BORDER_GOLD : Theme.BORDER_BLUE);
        if (!line.speaker().isEmpty()) {
            int tw = Theme.textWidth(g, line.speaker(), 18, true) + 36;
            int tx = right ? BOX_X + BOX_W - tw - 20 : BOX_X + 20;
            Theme.panel(g, tx, BOX_Y - 18, tw, 34, Theme.BORDER_GOLD);
            Theme.centered(g, line.speaker(), tx + tw / 2, BOX_Y + 6, Theme.GOLD, 18, true);
        }
        drawText(g, line);

        boolean fully = shown >= line.text().length();
        if (fully && !line.hasChoices() && (frame / 30) % 2 == 0) {
            Theme.text(g, "▼", BOX_X + BOX_W - 38, BOX_Y + BOX_H - 14, Theme.GOLD, 18, true);
        }
        if (line.hasChoices() && fully) choiceButtons.render(g);
        if (!line.hasChoices()) Theme.text(g, "Esc: bỏ qua", GameConfig.SCREEN_WIDTH - 130, 28, Theme.MUTED, 13, false);
        Theme.text(g, (index + 1) + "/" + lines.size(), 24, 28, Theme.MUTED, 13, false);
    }

    private void drawText(Graphics2D g, DialogueLine line) {
        int size = 20, lh = 29, maxW = BOX_W - 60;
        List<String> wrapped = Theme.wrap(g, line.text(), size, false, maxW);
        int remaining = (int) shown;
        int y = BOX_Y + 44;
        for (String l : wrapped) {
            if (remaining <= 0) break;
            String part = l.substring(0, Math.min(l.length(), remaining));
            remaining -= l.length() + 1;                    // +1 cho dấu cách bị ngắt dòng
            Theme.text(g, part, BOX_X + 30, y, line.isNarration() ? Theme.MUTED : Theme.TEXT, size, false);
            y += lh;
        }
    }

    private void drawPortrait(Graphics2D g, String id, boolean right) {
        BufferedImage[] frames = AssetLoader.loadSprite(id);
        if (frames == null || frames.length == 0) return;
        int x = right ? GameConfig.SCREEN_WIDTH - 60 - PORTRAIT : 60;
        int y = BOX_Y - PORTRAIT + 6;
        Object old = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setColor(new Color(10, 14, 30, 180));
        g.fillRoundRect(x - 8, y - 8, PORTRAIT + 16, PORTRAIT + 16, 18, 18);
        g.drawImage(frames[0], x, y, PORTRAIT, PORTRAIT, null);
        g.setColor(Theme.PANEL_BORDER);
        g.drawRoundRect(x - 8, y - 8, PORTRAIT + 16, PORTRAIT + 16, 18, 18);
        if (old != null) g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, old);
    }
}
