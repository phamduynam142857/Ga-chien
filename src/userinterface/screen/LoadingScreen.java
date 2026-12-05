package userinterface.screen;

import animation.Animator;
import animation.GameConfig;
import animation.LoadingTask;
import animation.SpriteCatalog;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import userinterface.InputManager;
import userinterface.Screen;
import userinterface.widget.Theme;

/**
 * MÀN LOADING (chạy một lần lúc mở game): chạy LoadingTask mỗi frame một bước, vẽ thanh tiến độ và mẹo của Pi.
 * Hiển thị tối thiểu MIN_FRAMES (1,5 giây) để kịp đọc mẹo. Lỗi dữ liệu thì dừng và hiện thông báo (Esc để thoát).
 * Màn này không dùng gì ngoài Theme vì lúc đầu chưa có dữ liệu hay sprite nào được nạp.
 */
public class LoadingScreen extends Screen {

    private static final int MIN_FRAMES = 120;
    private static final String[] TIPS = {
            "Mẹo của Pi: Nhặt Ngôi Sao để nâng cấp vũ khí ngay trong màn.",
            "Mẹo của Pi: Khiên Rơm chặn mọi sát thương, đừng để nó rơi mất!",
            "Mẹo của Pi: Thắng màn trước thì mới mở được màn sau.",
            "Mẹo của Pi: Học Lướt Nhanh, bấm Shift để né đạn trong 0,2 giây.",
            "Mẹo của Pi: Hạ boss xong, xu sẽ tự bay về phía bạn."
    };

    private LoadingTask task;
    private int frames;
    private boolean finished;
    private Animator pi;
    private boolean piTried;

    public boolean hasError() { return task != null && task.hasError(); }

    public String getError() { return task == null ? null : task.getError(); }

    @Override
    public void onEnter(Object params) {
        task = (LoadingTask) params;
        frames = 0;
        finished = false;
        pi = null;
        piTried = false;
    }

    @Override
    public void update(InputManager in) {
        frames++;
        if (task.hasError()) {
            if (in.consumePressed(KeyEvent.VK_ESCAPE) || in.consumePressed(KeyEvent.VK_ENTER)) manager.quit();
            return;
        }
        if (!task.isDone()) task.runNextStep();
        if (pi != null) pi.update();
        if (!piTried && task.getProgress() > 0.4f) {           // sprite đã nạp xong thì mới có Pi
            piTried = true;
            try { if (SpriteCatalog.has("pi_talk")) pi = Animator.forSprite("pi_talk"); } catch (RuntimeException ignored) { }
        }
        if (task.isDone() && frames >= MIN_FRAMES && !finished) {
            finished = true;
            manager.finishLoading();
        }
    }

    @Override
    public void render(Graphics2D g) {
        Theme.hints(g);
        g.setPaint(new GradientPaint(0, 0, new Color(24, 36, 78), 0, GameConfig.SCREEN_HEIGHT, new Color(8, 10, 26)));
        g.fillRect(0, 0, GameConfig.SCREEN_WIDTH, GameConfig.SCREEN_HEIGHT);

        int cx = GameConfig.SCREEN_WIDTH / 2;
        Theme.centered(g, "GÀ CHIẾN", cx, 150, Theme.GOLD, 70, true);
        Theme.centered(g, "Hành Trình Giành Lại Trái Tim", cx, 188, Theme.TEXT, 22, false);

        if (pi != null) pi.draw(g, cx - 51, 220);

        int bw = 520, bx = cx - bw / 2, by = 400;
        float shown = task.hasError() ? task.getProgress() : Math.min(task.getProgress(), frames / (float) MIN_FRAMES);
        Theme.bar(g, bx, by, bw, 18, shown, task.hasError() ? Theme.RED : Theme.GOLD, new Color(30, 34, 60));
        if (task.hasError()) {
            Theme.centered(g, "Không khởi động được game", cx, by + 50, Theme.RED, 20, true);
            int y = by + 76;
            for (String line : Theme.wrap(g, task.getError(), 14, false, 760)) {
                Theme.centered(g, line, cx, y, Theme.TEXT, 14, false);
                y += 20;
            }
            Theme.centered(g, "Kiểm tra thư mục res/ nằm cạnh thư mục chạy (hiện tại: " + GameConfig.resPath("").toAbsolutePath() + ")",
                    cx, GameConfig.SCREEN_HEIGHT - 50, Theme.MUTED, 12, false);
            Theme.centered(g, "Esc hoặc Enter để thoát", cx, GameConfig.SCREEN_HEIGHT - 28, Theme.MUTED, 13, true);
            return;
        }
        Theme.centered(g, task.isDone() ? "Sẵn sàng!" : task.getCurrentLabel() + "...", cx, by + 44, Theme.MUTED, 15, false);
        Theme.centered(g, TIPS[(frames / 220) % TIPS.length], cx, GameConfig.SCREEN_HEIGHT - 40, Theme.TEXT, 15, false);
    }
}
