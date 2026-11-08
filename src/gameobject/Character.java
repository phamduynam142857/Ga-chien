package gameobject;

/**
 * Lớp cha chung của Player và Enemy (đúng kịch bản: GameObject -> Character -> Player / Enemy).
 * Gom phần "có máu": hp, maxHp, takeDamage(), heal().
 *
 * LƯU Ý: tên trùng java.lang.Character. Trong các file có import gameobject.Character
 * thì "Character" luôn là lớp này; muốn dùng của Java phải ghi đầy đủ java.lang.Character.
 */
public abstract class Character extends GameObject {

    private int hp;
    private int maxHp;

    protected Character(float x, float y, int width, int height, float speed, int maxHp) {
        super(x, y, width, height, speed);
        this.maxHp = maxHp;
        this.hp = maxHp;
    }

    /**
     * Trừ máu. Về 0 thì gọi onDeath().
     * Lớp con ghi đè để thêm luật riêng (Player: bất tử, khiên).
     * @return true nếu sát thương thực sự được áp dụng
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

    /** Hồi máu, không vượt quá maxHp. */
    public void heal(int amount) {
        if (!isAlive || amount <= 0) return;
        hp = Math.min(maxHp, hp + amount);
    }

    /** Tăng máu tối đa rồi hồi đầy máu (dùng khi lên cấp). */
    protected void raiseMaxHp(int amount) {
        maxHp += amount;
        hp = maxHp;
    }

    /**
     * Xử lý khi hết máu. Mặc định: isAlive = false.
     * Với Player, isAlive = false nghĩa là THUA (GamePanel chuyển sang GAME_OVER, không xóa khỏi game).
     */
    protected void onDeath() {
        isAlive = false;
    }

    /** true nếu chết do hết máu (khác với bị destroy() do ra khỏi màn hình). */
    public boolean isDead() { return hp <= 0; }

    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public float getHpRatio() { return maxHp <= 0 ? 0f : (float) hp / maxHp; }
}
