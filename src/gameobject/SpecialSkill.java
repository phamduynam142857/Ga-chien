package gameobject;

/**
 * KỸ NĂNG ĐẶC BIỆT của người chơi (trừu tượng), kích hoạt bằng phím Space.
 * Quản lý hồi chiêu theo frame; lớp con (ví dụ ThunderCrow) viết hiệu ứng riêng (đa hình).
 * Player giữ một SpecialSkill; muốn thêm kỹ năng khác chỉ cần viết lớp con mới.
 *
 * Hồi chiêu tính TỪ LÚC KÍCH HOẠT (thời gian hiệu ứng nằm trong thời gian hồi chiêu).
 */
public abstract class SpecialSkill extends GameObject {

    private final String name;
    private final int cooldownFrames;
    private int cooldownTimer = 0;     // 0 = sẵn sàng
    private boolean active = false;    // đang chạy hiệu ứng

    /** Chủ sở hữu (Player), được gán khi kích hoạt. */
    protected GameObject owner;

    protected SpecialSkill(String name, int cooldownFrames) {
        super(0, 0, 0, 0, 0);
        this.name = name;
        this.cooldownFrames = cooldownFrames;
    }

    /**
     * Kích hoạt kỹ năng nếu đã hồi xong.
     * @return true nếu kích hoạt được
     */
    public boolean activate(GameObject owner) {
        if (!isReady()) return false;
        this.owner = owner;
        this.cooldownTimer = cooldownFrames;
        this.active = true;
        onActivate();
        return true;
    }

    /** Khởi tạo hiệu ứng khi vừa kích hoạt. */
    protected abstract void onActivate();

    /** Cập nhật hiệu ứng mỗi frame khi đang active. */
    protected abstract void onUpdate();

    @Override
    public final void update() {
        if (cooldownTimer > 0) cooldownTimer--;
        if (active) onUpdate();
        updateAnimation();
    }

    /** Lớp con gọi khi hiệu ứng kết thúc. */
    protected void finish() {
        active = false;
    }

    public boolean isReady() { return cooldownTimer <= 0; }
    public boolean isActive() { return active; }
    public String getName() { return name; }
    public int getCooldownFrames() { return cooldownFrames; }
    public int getCooldownTimer() { return cooldownTimer; }

    /** Tỉ lệ hồi chiêu còn lại: 1 = vừa dùng xong, 0 = sẵn sàng (cho thanh hồi chiêu trên HUD). */
    public float getCooldownRatio() {
        return cooldownFrames <= 0 ? 0f : (float) cooldownTimer / cooldownFrames;
    }
}
