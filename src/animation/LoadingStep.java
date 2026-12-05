package animation;

/** Một bước nạp của màn Loading. run() ném lỗi nếu thất bại; label() là chữ hiển thị trong lúc chạy. */
public interface LoadingStep {
    void run() throws Exception;
    String label();

    /** Thân của một bước dạng lambda (dùng với LoadingTask.add). */
    @FunctionalInterface
    interface Body {
        void run() throws Exception;
    }
}
