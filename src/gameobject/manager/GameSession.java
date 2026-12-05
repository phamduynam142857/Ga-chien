package gameobject.manager;

import animation.GameConfig;
import animation.fx.EffectManager;
import animation.fx.FloatingText;
import animation.fx.BurstEffect;
import animation.fx.LevelUpBurst;
import animation.fx.ScreenFlash;
import animation.fx.ScreenShake;
import gameobject.Player;
import gameobject.Projectile;
import gameobject.boss.BossContext;
import gameobject.boss.ChainStep;
import gameobject.data.BossDef;
import gameobject.data.BossRewardDef;
import gameobject.data.GameData;
import gameobject.data.StageDef;
import gameobject.data.StatScale;
import gameobject.enemy.Enemy;
import gameobject.enemy.EnemyFactory;
import gameobject.hazard.Hazard;
import gameobject.item.Item;
import gameobject.type.Difficulty;
import gameobject.type.EnemyType;
import gameobject.type.BossType;
import gameobject.type.EventType;
import gameobject.type.GameMode;
import gameobject.type.ProjectileBehavior;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * "THẾ GIỚI" của một ván: Player, quái, đạn, vật phẩm, hiệu ứng, kênh sự kiện, va chạm, rơi đồ.
 * update() chạy đúng thứ tự trong PIPELINE mục 3.1; renderWorld() vẽ đúng thứ tự dưới lên trên.
 * StageRunner (B5) sẽ đứng trên GameSession để sinh quái theo wave/boss.
 *
 * Khi Player chết, thế giới đóng băng (chỉ hiệu ứng còn chạy) để màn Game Over hiển thị nền tĩnh.
 */
public class GameSession implements BossContext {

    private final SessionConfig config;
    private final Player player;
    private final List<Enemy> enemies = new ArrayList<>();
    private final List<Projectile> projectiles = new ArrayList<>();
    private final List<Item> items = new ArrayList<>();
    private final List<Hazard> hazards = new ArrayList<>();
    private final EffectManager effects = new EffectManager();
    private boolean deathFxDone;
    private final EventBus events = new EventBus();
    private final CollisionManager collision = new CollisionManager();
    private final DropManager dropManager;

    private int cycle = 1;
    private int waveNumber = 1;
    private int remainingInWave = -1;       // -1: tự tính theo số quái đang sống
    private StatScale scale;             // độ khó x chu kỳ: dùng cho boss
    private StatScale enemyScale;        // scale x hệ số theo màn hoặc nền Vô Tận: dùng cho quái thường
    private float rewardMultiplier;
    private int killCount = 0;
    private int expGained = 0;
    private int goldAtStart;
    private int levelAtStart;
    private boolean startedAsReplay;
    private StageRunner runner;
    private BossEncounter encounter;
    private StageEffectSpawner effectSpawner;
    private boolean stageEffectsActive = false;

    public GameSession(SessionConfig config) { this(config, new Random()); }

    /** Bản có tiêm Random để kiểm thử cho kết quả lặp lại được. */
    public GameSession(SessionConfig config, Random random) { this(config, random, true); }

    /** useRunner = false: không có StageRunner (kiểm thử đơn vị quái, đạn, rơi đồ mà không bị wave tự sinh quái xen vào). */
    public GameSession(SessionConfig config, Random random, boolean useRunner) {
        this.config = config;
        this.dropManager = new DropManager(random);
        this.player = Player.createAtStart();
        this.player.loadFrom(config.profile);
        this.goldAtStart = player.getGold();
        this.levelAtStart = player.getLevel();
        this.startedAsReplay = isReplay(config);
        refreshScaling();
        events.subscribe(EventType.ENEMY_KILLED, e -> onEnemyKilled((Enemy) e.source()));
        if (useRunner && config.mode == GameMode.STORY) {
            effectSpawner = new StageEffectSpawner(config.stageId, random);
            runner = new StoryRunner(this, GameData.get().stage(config.stageId));
            runner.start();
        } else if (useRunner && config.mode == GameMode.BOSS) {
            runner = new BossRunner(this, config.bossType);
            runner.start();
        } else if (useRunner && config.mode == GameMode.ENDLESS) {
            runner = new EndlessRunner(this);
            runner.start();
        }
    }

    private void refreshScaling() {
        scale = StatScale.of(GameData.get().difficulty(config.difficulty), GameData.get().rules(), cycle);
        if (config.mode == GameMode.STORY) {
            StageDef sd = GameData.get().stage(config.stageId);
            enemyScale = scale.withEnemyMultipliers(sd.hpMult(), sd.damageMult());
        } else if (config.mode == GameMode.ENDLESS) {
            enemyScale = scale.withEnemyMultipliers(GameData.get().rules().endlessEnemyHpMult(), GameData.get().rules().endlessEnemyDamageMult());
        } else {
            enemyScale = scale;
        }
        rewardMultiplier = RewardSystem.computeRewardMultiplier(config, config.profile, cycle);
        player.setRewardMultiplier(rewardMultiplier);
    }

    // ===== SINH ĐỐI TƯỢNG =====

    /** Sinh quái theo loại tại cột x, phía trên màn hình, với hệ số độ khó/chu kỳ hiện tại, nhắm vào Player. */
    public Enemy spawnEnemy(EnemyType type, float x) {
        Enemy e = EnemyFactory.create(type, x, player, enemyScale);
        enemies.add(e);
        return e;
    }

    public void spawnEnemy(Enemy e) {
        e.setTarget(player);
        enemies.add(e);
    }

    public void spawnItems(List<Item> list) { items.addAll(list); }

    @Override
    public void spawnProjectiles(List<Projectile> list) { projectiles.addAll(list); }

    /** Hút mọi Coin còn trên màn về người chơi (sau khi hạ boss ở Cốt truyện và Đấu Boss). */
    public void attractAllCoins() {
        for (Item it : items) {
            if (it.getType() == gameobject.type.ItemType.COIN) it.attractTo(player);
        }
    }

    // ===== MỖI FRAME =====

    public void update() {
        if (!player.isAlive()) {                       // chết: đóng băng thế giới, chỉ hiệu ứng chạy tiếp
            if (!deathFxDone) {
                deathFxDone = true;
                effects.add(new BurstEffect(player.getCenterX(), player.getCenterY(), 38f, 5));
                shake(30);
            }
            effects.update();
            return;
        }
        player.update();
        List<Projectile> shots = player.pollProjectiles();
        if (!shots.isEmpty()) {
            projectiles.addAll(shots);
            events.publish(EventType.PLAYER_SHOT, player, player.getWeapon() == null ? 0 : player.getWeapon().getType().ordinal());
        }
        if (runner != null) runner.update();
        if (effectSpawner != null && stageEffectsActive) effectSpawner.update(this);

        for (int i = 0; i < enemies.size(); i++) {         // chỉ số, vì boss có thể sinh thêm quái ngay trong update()
            Enemy e = enemies.get(i);
            e.update();
            projectiles.addAll(e.pollProjectiles());
        }
        steerHomingProjectiles();
        for (Projectile p : projectiles) p.update();
        for (Item it : items) it.update();
        for (int i = 0; i < hazards.size(); i++) hazards.get(i).update();

        collision.checkAll(this);
        if (encounter != null) encounter.update(this);

        while (player.consumeLevelUp()) {
            events.publish(EventType.PLAYER_LEVEL_UP, player, player.getLevel());
            effects.add(new LevelUpBurst(player.getCenterX(), player.getCenterY()));
            effects.add(new FloatingText("LÊN CẤP " + player.getLevel() + "!", player.getCenterX(), player.getY() - 24,
                    new Color(255, 240, 120)));
        }
        effects.update();
        cleanup();
    }

    /** Tên lửa bẻ lái về quái gần nhất đang hiện trên màn hình; không có quái thì bay thẳng. */
    private void steerHomingProjectiles() {
        for (Projectile p : projectiles) {
            if (!p.isAlive() || !p.isPlayerProjectile() || p.getBehavior() != ProjectileBehavior.HOMING) continue;
            Enemy best = null;
            float bestD = Float.MAX_VALUE;
            for (Enemy e : enemies) {
                if (!e.isAlive() || !e.isVisible()) continue;
                float dx = e.getCenterX() - p.getCenterX(), dy = e.getCenterY() - p.getCenterY();
                float d = dx * dx + dy * dy;
                if (d < bestD) { bestD = d; best = e; }
            }
            if (best != null) p.steerToward(best.getCenterX(), best.getCenterY());
        }
    }

    private void cleanup() {
        enemies.removeIf(e -> !e.isAlive());
        projectiles.removeIf(p -> !p.isAlive());
        items.removeIf(i -> !i.isAlive());
        hazards.removeIf(h -> !h.isAlive());
    }

    // ===== QUÁI CHẾT =====

    /** Nhận ENEMY_KILLED: cộng EXP (x hệ số thưởng) và điểm, rồi cho DropManager quyết định rơi gì. */
    private void onEnemyKilled(Enemy e) {
        killCount++;
        if (encounter != null && encounter.contains(e)) return;   // thành viên boss: thưởng riêng khi hạ cả trận
        int exp = Math.max(1, Math.round(e.getRewardExp() * rewardMultiplier));
        expGained += exp;
        player.gainExp(exp);
        player.addScore(e.getRewardScore());
        effects.add(new FloatingText("+" + exp + " EXP", e.getCenterX(), e.getY(), new Color(130, 200, 255)));

        int remaining = remainingInWave >= 0 ? remainingInWave : countAliveEnemies() + 1;
        DropContext ctx = new DropContext(config.mode, waveNumber, cycle, player.getHpRatio(),
                player.isWeaponAtMatchMax(), remaining);
        items.addAll(dropManager.rollEnemyDrops(e, ctx));
    }

    public int countAliveEnemies() {
        int n = 0;
        for (Enemy e : enemies) if (e.isAlive()) n++;
        return n;
    }

    // ===== BOSS =====

    /** Thêm thành viên của trận boss (boss chính, captain tách đôi, chuỗi quái nhỏ...). */
    @Override
    public void spawnEncounterMember(Enemy e) {
        if (encounter == null) {
            BossType bt = runner != null ? runner.getBossType() : config.bossType;
            encounter = new BossEncounter(bt);
        }
        encounter.add(e);
        spawnEnemy(e);
    }

    /** Vô tận có nhiều trận boss nối nhau: bỏ trận cũ trước khi boss mới vào. */
    public void resetEncounter() { encounter = null; }

    @Override
    public Enemy spawnMinion(EnemyType type, float x) { return spawnEnemy(type, x); }

    @Override
    public void retireMember(Enemy e) { if (encounter != null) encounter.retire(e); }

    @Override
    public void queueChain(List<ChainStep> steps) { if (encounter != null) encounter.queueChain(steps); }

    // ===== VÙNG NGUY HIỂM, HIỆU ỨNG =====

    @Override
    public void spawnHazard(Hazard h) { hazards.add(h); }

    /** Xóa mọi vùng nguy hiểm đang có (vào trận boss). */
    public void clearHazards() { for (Hazard h : hazards) h.destroy(); }

    /** StageRunner bật hiệu ứng riêng của màn chỉ trong lúc đánh quái thường. */
    public void setStageEffectsActive(boolean active) { this.stageEffectsActive = active; }

    @Override
    public void flash(int frames) { effects.add(new ScreenFlash(frames)); }

    @Override
    public void publish(EventType type, Object source, int value) { events.publish(type, source, value); }

    @Override
    public Difficulty getDifficulty() { return config.difficulty; }

    /**
     * Hạ cả trận boss: xóa đạn và quái còn lại (không thưởng), cộng EXP/điểm của boss, rơi phần thưởng chắc chắn
     * (boss_rewards.csv) và bonus vàng. Việc hút xu do StageRunner làm sau một lúc.
     */
    public void onBossDefeated(BossType type) {
        float cx = GameConfig.SCREEN_WIDTH / 2f, cy = 160;
        if (encounter != null && encounter.getMainBoss() != null) {
            cx = encounter.getMainBoss().getCenterX();
            cy = encounter.getMainBoss().getCenterY();
        }
        for (Projectile p : projectiles) if (!p.isPlayerProjectile()) p.destroy();
        for (Enemy e : enemies) if (e.isAlive()) e.destroy();

        BossDef def = GameData.get().boss(type);
        BossRewardDef rw = GameData.get().bossReward(type);
        int exp = Math.max(1, Math.round(def.rewardExp() * rewardMultiplier));
        expGained += exp;
        player.gainExp(exp);
        player.addScore(def.rewardScore());
        int bonus = Math.round(rw.bonusGold() * rewardMultiplier);
        if (bonus > 0) player.addGold(bonus);
        items.addAll(dropManager.rollBossRewards(type, config.mode == GameMode.ENDLESS ? cycle : 0, cx, cy));
        effects.add(new FloatingText("BOSS HẠ GỤC! +" + exp + " EXP", cx, cy - 30, new Color(255, 240, 120)));
        effects.add(new BurstEffect(cx, cy, 90f, 9));
        flash(8);
        shake(45);
        events.publish(EventType.BOSS_DEFEATED, type, exp);
    }

    public boolean hasCoinsOnScreen() {
        for (Item it : items) if (it.isAlive() && it.getType() == gameobject.type.ItemType.COIN) return true;
        return false;
    }

    /** Rung màn hình (khi boss vào sân, đổi giai đoạn). */
    @Override
    public void shake(int frames) { effects.add(new ScreenShake(frames, 6f)); }

    // ===== KẾT QUẢ =====

    private static boolean isReplay(SessionConfig c) {
        return switch (c.mode) {
            case STORY -> c.profile.isStageCleared(c.stageId);
            case BOSS -> c.bossType != null && c.profile.isBossCleared(c.bossType);
            case ENDLESS -> false;
        };
    }

    /** Tổng kết ván. Gọi TRƯỚC RewardSystem.settle (cần biết đây có phải lần thắng đầu). */
    public StageResult buildResult(boolean won) {
        StageResult r = new StageResult();
        r.won = won;
        r.mode = config.mode;
        r.stageId = config.stageId;
        r.bossType = config.bossType;
        if (config.mode == GameMode.STORY) {
            StageDef sd = GameData.get().stage(config.stageId);
            r.stageName = sd.nameVi();
            if (runner != null) r.bossType = runner.getBossType();
        } else if (config.mode == GameMode.ENDLESS) {
            r.stageName = "Vô Tận";
        } else if (config.mode == GameMode.BOSS && config.bossType != null) {
            r.stageName = GameData.get().boss(config.bossType).nameVi();
            r.stageId = config.bossType.ordinal() + 1;           // màn Cốt truyện tương ứng (để chọn hình nền)
        }
        r.score = player.getScore();
        r.expGained = expGained;
        r.goldGained = getGoldGained();
        r.kills = killCount;
        r.wavesCleared = runner == null ? 0 : runner.getWavesCleared();
        r.cycle = cycle;
        r.rewardMultiplier = rewardMultiplier;
        r.firstClear = won && !startedAsReplay;
        r.levelBefore = levelAtStart;
        r.levelAfter = player.getLevel();
        r.newlyUnlockedStage = (won && r.firstClear && config.mode == GameMode.STORY && config.stageId < GameData.get().stages().size())
                ? config.stageId + 1 : 0;
        return r;
    }

    // ===== VẼ =====

    /**
     * Vẽ thế giới theo thứ tự dưới lên trên: vùng nguy hiểm dưới đất, vật phẩm, quái, đạn quái, đạn người chơi, người chơi,
     * vùng nguy hiểm phủ trên (sét, vạch báo trước), hiệu ứng. HUD do userinterface vẽ.
     */
    public void renderWorld(Graphics2D g) {
        for (Hazard h : hazards) if (!h.isOverlay()) h.render(g);
        for (Item it : items) it.render(g);
        for (Enemy e : enemies) e.render(g);
        for (Projectile p : projectiles) if (!p.isPlayerProjectile()) p.render(g);
        for (Projectile p : projectiles) if (p.isPlayerProjectile()) p.render(g);
        player.render(g);
        for (Hazard h : hazards) if (h.isOverlay()) h.render(g);
        effects.render(g);
    }

    // ===== TRẠNG THÁI =====

    public boolean isPlayerDead() { return !player.isAlive(); }

    /** Chu kỳ Vô tận (1 là chu kỳ đầu). Đổi chu kỳ thì tính lại hệ số quái và hệ số thưởng. */
    public void setCycle(int cycle) { this.cycle = Math.max(1, cycle); refreshScaling(); }

    /** StageRunner báo wave hiện tại và số quái còn lại (để DropManager rải đồ đảm bảo). */
    public void setWaveInfo(int waveNumber, int remainingInWave) {
        this.waveNumber = waveNumber;
        this.remainingInWave = remainingInWave;
    }

    public SessionConfig getConfig() { return config; }
    @Override
    public Player getPlayer() { return player; }
    public List<Enemy> getEnemies() { return enemies; }
    public List<Projectile> getProjectiles() { return projectiles; }
    public List<Item> getItems() { return items; }

    /** Các vùng nguy hiểm đang có (chỉ đọc; thêm bằng spawnHazard). */
    @Override
    public List<Hazard> getHazards() { return Collections.unmodifiableList(hazards); }
    public EffectManager getEffects() { return effects; }
    public EventBus getEvents() { return events; }
    public DropManager getDropManager() { return dropManager; }
    public StageRunner getRunner() { return runner; }
    public BossEncounter getEncounter() { return encounter; }
    public boolean isReplay() { return startedAsReplay; }
    @Override
    public StatScale getStatScale() { return scale; }
    public float getRewardMultiplier() { return rewardMultiplier; }
    public int getCycle() { return cycle; }
    public int getWaveNumber() { return waveNumber; }
    public int getKillCount() { return killCount; }
    public int getExpGained() { return expGained; }
    public int getGoldGained() { return player.getGold() - goldAtStart; }
    public int getScore() { return player.getScore(); }
}
