package gameobject;

import java.awt.Graphics2D;

/**
 * CHIÊU CUỐI của người chơi (phím R), có thời gian hồi tính bằng frame. Người chơi giữ tối đa một chiêu cuối;
 * hiện chỉ có ThunderCrow (Quạ Sấm). Lớp con cho biết khi nào đang "tác dụng" và cách vẽ.
 */
public abstract class SpecialSkill {

    private final int cooldownFrames;
    private int cooldownTimer = 0;

    protected SpecialSkill(int cooldownFrames) { this.cooldownFrames = Math.max(1, cooldownFrames); }

    /** Dùng chiêu nếu đã hồi xong và không đang tác dụng. @return true nếu dùng được */
    public boolean tryActivate(Player owner) {
        if (!isReady()) return false;
        cooldownTimer = cooldownFrames;
        onActivate(owner);
        return true;
    }

    /** Gọi mỗi frame (Player.update). */
    public final void update() {
        if (cooldownTimer > 0) cooldownTimer--;
        onUpdate();
    }

    public boolean isReady() { return cooldownTimer <= 0 && !isActive(); }

    /** 0..1: tiến độ hồi chiêu (1 = sẵn sàng dùng). */
    public float getReadyRatio() { return 1f - Math.min(1f, cooldownTimer / (float) cooldownFrames); }

    public int getCooldownFramesLeft() { return cooldownTimer; }

    public int getCooldownFrames() { return cooldownFrames; }

    public abstract String getName();

    public abstract boolean isActive();

    protected abstract void onActivate(Player owner);

    protected void onUpdate() { }

    public abstract void render(Graphics2D g);
}
