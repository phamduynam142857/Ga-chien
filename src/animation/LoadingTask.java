package animation;

import java.util.ArrayList;
import java.util.List;

/**
 * Chuỗi các bước nạp, chạy MỖI FRAME MỘT BƯỚC để màn Loading kịp vẽ thanh tiến độ giữa các bước.
 * Một bước lỗi thì dừng hẳn và giữ thông báo lỗi (getError) để hiển thị cho người dùng.
 */
public class LoadingTask {

    private final List<LoadingStep> steps = new ArrayList<>();
    private int index = 0;
    private String error = null;

    public LoadingTask add(String label, LoadingStep.Body body) {
        steps.add(new LoadingStep() {
            @Override public void run() throws Exception { body.run(); }
            @Override public String label() { return label; }
        });
        return this;
    }

    /** Chạy bước kế tiếp (nếu chưa xong và chưa lỗi). */
    public void runNextStep() {
        if (isDone() || error != null) return;
        try {
            steps.get(index).run();
            index++;
        } catch (Exception | LinkageError e) {
            error = steps.get(index).label() + ": " + (e.getMessage() == null ? e.toString() : e.getMessage());
        }
    }

    public boolean isDone() { return index >= steps.size(); }

    public boolean hasError() { return error != null; }

    public String getError() { return error; }

    public float getProgress() { return steps.isEmpty() ? 1f : index / (float) steps.size(); }

    /** Chữ của bước đang chạy (hoặc "Hoàn tất"). */
    public String getCurrentLabel() { return isDone() ? "Hoàn tất" : steps.get(index).label(); }

    public int size() { return steps.size(); }
}
