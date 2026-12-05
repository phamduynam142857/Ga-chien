package gameobject.boss;

import gameobject.enemy.Enemy;
import gameobject.type.EnemyType;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * GỌI QUÁI HỘ TỐNG (SPAWN_ESCORT, SPAWN_G_OCCASIONAL): mỗi interval frame sinh perBurst quái thường rơi từ trên xuống,
 * nhưng không để số quái do pattern này sinh còn sống vượt maxAlive. Quái hộ tống là quái thường (có EXP, rơi đồ),
 * không thuộc nhóm boss nên không ngăn việc hạ boss.
 */
public class SpawnMinionsPattern extends AttackPattern {

    private static final Random RANDOM = new Random();

    private final EnemyType type;
    private final int perBurst;
    private final int interval;
    private final int maxAlive;
    private final List<Enemy> spawned = new ArrayList<>();
    private int timer;

    public SpawnMinionsPattern(Boss boss, BossContext ctx, EnemyType type, int perBurst, int intervalFrames, int maxAlive, int firstDelayFrames) {
        super(boss, ctx);
        this.type = type;
        this.perBurst = Math.max(1, perBurst);
        this.interval = Math.max(1, intervalFrames);
        this.maxAlive = Math.max(1, maxAlive);
        this.timer = Math.max(0, firstDelayFrames);
    }

    @Override
    protected void onUpdate() {
        if (!boss.canAttack()) return;
        if (timer > 0) { timer--; return; }
        spawned.removeIf(e -> !e.isAlive());
        int room = maxAlive - spawned.size();
        if (room <= 0) { timer = 60; return; }
        int n = Math.min(perBurst, room);
        for (int i = 0; i < n; i++) {
            float x = 120 + RANDOM.nextInt(700) + i * 40;
            spawned.add(ctx.spawnMinion(type, Math.min(x, 880)));
        }
        timer = interval;
    }

    public EnemyType getType() { return type; }
    public int getAliveCount() { spawned.removeIf(e -> !e.isAlive()); return spawned.size(); }
}
