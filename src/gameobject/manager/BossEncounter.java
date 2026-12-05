package gameobject.manager;

import animation.GameConfig;
import gameobject.boss.ChainStep;
import gameobject.enemy.Enemy;
import gameobject.enemy.EnemyFactory;
import gameobject.type.BossType;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Nhóm thành viên của một trận boss: boss chính, captain tách đôi, chuỗi quái nhỏ...
 * Các thành viên chia theo THẾ HỆ: thế hệ hiện tại là những con đang phải hạ. Khi boss chính tách đôi thì nó được "nghỉ hưu"
 * (retire, không tính là bị hạ) và 2 captain thành thế hệ mới. Hạ hết thế hệ hiện tại mà còn chuỗi đang chờ thì sinh bước kế
 * (update). Trận chỉ thắng khi thế hệ hiện tại đã chết hết và không còn bước nào chờ (isCleared).
 * Thưởng EXP/rơi đồ của thành viên không tính theo bảng quái thường: thưởng tính một lần cho cả trận (GameSession.onBossDefeated).
 */
public class BossEncounter {

    private final BossType bossType;
    private final List<Enemy> all = new ArrayList<>();
    private final List<Enemy> generation = new ArrayList<>();
    private final Deque<ChainStep> chain = new ArrayDeque<>();
    private Enemy main;

    public BossEncounter(BossType bossType) { this.bossType = bossType; }

    public void add(Enemy e) {
        all.add(e);
        generation.add(e);
        if (main == null) main = e;
    }

    public boolean contains(Enemy e) { return all.contains(e); }

    /** Boss chính tách thành quái khác: bỏ khỏi thế hệ hiện tại. */
    public void retire(Enemy e) { generation.remove(e); }

    public void queueChain(List<ChainStep> steps) { chain.addAll(steps); }

    /** Gọi mỗi frame sau va chạm: hạ hết thế hệ hiện tại thì sinh bước kế của chuỗi (đúng frame đó, không có khoảng trống). */
    public void update(GameSession s) {
        if (chain.isEmpty() || !generationDead()) return;
        ChainStep step = chain.poll();
        generation.clear();
        for (int i = 0; i < step.count(); i++) {
            float x = GameConfig.SCREEN_WIDTH * (i + 1) / (step.count() + 1f) - 36;
            Enemy e = EnemyFactory.createWithHits(step.type(), x, -80, step.hits(), s.getPlayer(), s.getStatScale());
            s.spawnEncounterMember(e);
        }
    }

    private boolean generationDead() {
        for (Enemy e : generation) if (e.isAlive()) return false;
        return true;
    }

    /** Đã có thành viên, thế hệ hiện tại chết hết và không còn bước nào chờ. */
    public boolean isCleared() { return !all.isEmpty() && !generation.isEmpty() && chain.isEmpty() && generationDead(); }

    public Enemy getMainBoss() { return main; }

    public BossType getBossType() { return bossType; }

    public List<Enemy> getMembers() { return List.copyOf(all); }

    public int getPendingChainCount() { return chain.size(); }

    /** Máu còn lại / máu tối đa của thế hệ hiện tại (cho thanh máu boss). */
    public float getHpRatio() {
        int hp = 0, max = 0;
        for (Enemy e : generation) { hp += e.getHp(); max += e.getMaxHp(); }
        return max == 0 ? 0f : hp / (float) max;
    }
}
