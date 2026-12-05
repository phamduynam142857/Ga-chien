package gameobject.boss;

/**
 * KIỂU TẤN CÔNG của boss (Strategy). Boss tạo các pattern của giai đoạn hiện tại, start() khi vào giai đoạn,
 * gọi update() mỗi frame, stop() khi đổi giai đoạn hoặc khi boss chết. Pattern chỉ làm việc qua {@link BossContext}.
 * Lớp con viết onStart (tùy chọn), onUpdate (bắt buộc), onStop (tùy chọn).
 */
public abstract class AttackPattern {

    protected final Boss boss;
    protected final BossContext ctx;
    private boolean running = false;

    protected AttackPattern(Boss boss, BossContext ctx) {
        this.boss = boss;
        this.ctx = ctx;
    }

    public final void start() {
        if (running) return;
        running = true;
        onStart();
    }

    public final void update() {
        if (running) onUpdate();
    }

    public final void stop() {
        if (!running) return;
        running = false;
        onStop();
    }

    public boolean isRunning() { return running; }

    protected void onStart() { }

    protected abstract void onUpdate();

    protected void onStop() { }
}
