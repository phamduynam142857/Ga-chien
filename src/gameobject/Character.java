package gameobject;

/**
 * Đối tượng có máu: cha chung của Player và Enemy. Máu chỉ đổi qua takeDamage(), heal().
 */
public abstract class Character extends GameObject {

    private int hp;
    private int maxHp;

    public Character(float x, float y, int width, int height, float speed, int maxHp) {
        super(x, y, width, height, speed);
        this.maxHp = Math.max(1, maxHp);
        this.hp = this.maxHp;
    }

    /**
     * Trừ máu. Trả true nếu sát thương thật sự được áp dụng (lớp con có thể từ chối: khiên, bất tử, né).
     * Máu về 0 thì gọi onDeath().
     */
    public boolean takeDamage(int damage) {
        if (!isAlive || damage <= 0) return false;
        hp -= damage;
        if (hp <= 0) {
            hp = 0;
            onDeath();
        }
        return true;
    }

    public void heal(int amount) {
        if (!isAlive || amount <= 0) return;
        hp = Math.min(maxHp, hp + amount);
    }

    protected void fullHeal() { hp = maxHp; }

    /** Đổi máu tối đa (lên cấp, quái được nhân hệ số...). Máu hiện tại bị kẹp không vượt máu tối đa mới. */
    protected void setMaxHp(int value) {
        maxHp = Math.max(1, value);
        if (hp > maxHp) hp = maxHp;
    }

    /** Gọi khi máu về 0. Mặc định đánh dấu đã chết; lớp con ghi đè nếu cần (boss đổi phase, quái rơi đồ...). */
    protected void onDeath() { isAlive = false; }

    public boolean isDead() { return hp <= 0; }

    public int getHp() { return hp; }

    public int getMaxHp() { return maxHp; }

    public float getHpRatio() { return maxHp == 0 ? 0f : (float) hp / maxHp; }
}
