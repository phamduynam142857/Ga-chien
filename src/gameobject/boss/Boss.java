package gameobject.boss;

import animation.GameConfig;
import gameobject.GameObject;
import gameobject.data.BossDef;
import gameobject.data.GameData;
import gameobject.data.StatScale;
import gameobject.enemy.Enemy;
import gameobject.type.BossMode;
import gameobject.type.BossType;
import gameobject.type.EventType;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * BOSS (abstract): một Enemy đặc biệt có nhiều GIAI ĐOẠN theo % máu, mỗi giai đoạn chạy một nhóm {@link AttackPattern}.
 *
 * move() là TEMPLATE (final): bay vào sân, rồi mỗi frame: cập nhật giai đoạn theo máu, di chuyển (moveBoss, riêng từng boss),
 * chạy các pattern. Đổi giai đoạn thì chớp sáng, rung màn hình, phát BOSS_PHASE_CHANGED và đứng khựng một thoáng.
 * Máu = số hit theo độ khó x 10 (bosses.csv). Lớp con chỉ viết moveBoss() và (nếu cần) onEntered().
 */
public abstract class Boss extends Enemy {

    public static final float ENTER_SPEED = 2.5f;
    public static final float REST_Y = 90f;
    /** Đứng khựng sau khi đổi giai đoạn (frame). */
    public static final int PHASE_PAUSE_FRAMES = 30;
    private static final int PHASE_FLASH_FRAMES = 12;
    private static final int PHASE_SHAKE_FRAMES = 24;

    protected final BossType bossType;
    protected final BossMode mode;
    protected final BossDef def;
    protected final BossContext ctx;
    protected final StatScale scale;
    protected final int difficultyIndex;
    protected int tick = 0;
    protected int patrolDir = 1;
    protected float patrolMinX = 20f;
    protected float patrolMaxX = GameConfig.SCREEN_WIDTH - 20f;

    private final List<BossPhase> phases;
    private final List<AttackPattern> patterns = new ArrayList<>();
    private int phaseIndex = -1;
    private int pauseTimer = 0;
    private boolean entering = true;
    private boolean invulnerable = false;
    private boolean moveSuspended = false;
    private boolean stationary = false;
    private float restY = REST_Y;

    /**
     * @param drawScale 1 = kích thước theo animations.csv; nhỏ hơn 1 cho captain tách đôi
     * @param hp        máu tối đa (số hit x 10)
     */
    protected Boss(BossType type, BossContext ctx, BossMode mode, List<BossPhase> phases, float x, float y, float drawScale,
                   float baseSpeed, int hp, boolean showHealthBar) {
        super(x, y, Math.round(animation.SpriteCatalog.get(GameData.get().boss(type).sprite()).targetW() * drawScale),
                Math.round(animation.SpriteCatalog.get(GameData.get().boss(type).sprite()).targetH() * drawScale),
                baseSpeed * ctx.getStatScale().speedMult, hp,
                Math.round(GameData.get().boss(type).contactDamage() * ctx.getStatScale().damageMult),
                GameData.get().boss(type).sprite(), showHealthBar);
        this.bossType = type;
        this.mode = mode;
        this.def = GameData.get().boss(type);
        this.ctx = ctx;
        this.scale = ctx.getStatScale();
        this.difficultyIndex = ctx.getDifficulty().ordinal();
        this.phases = List.copyOf(phases);
        setTarget(ctx.getPlayer());
    }

    // ===== TIỆN ÍCH CHO CONSTRUCTOR CỦA LỚP CON =====

    protected static int baseW(BossType t) { return animation.SpriteCatalog.get(GameData.get().boss(t).sprite()).targetW(); }

    protected static int baseH(BossType t) { return animation.SpriteCatalog.get(GameData.get().boss(t).sprite()).targetH(); }

    /** Cột xuất phát: giữa màn hình. */
    protected static float startX(BossType t, float drawScale) { return (GameConfig.SCREEN_WIDTH - baseW(t) * drawScale) / 2f; }

    /** Xuất phát ngay phía trên mép màn hình. */
    protected static float startY(BossType t, float drawScale) { return -baseH(t) * drawScale; }

    /** Máu theo số hit của độ khó hiện tại (bosses.csv). */
    protected static int hpOf(BossType t, BossContext ctx) {
        return Math.max(1, Math.round(GameData.get().boss(t).getHp(ctx.getDifficulty()) * cycleHpFactor(ctx)));
    }

    /**
     * Phần máu tăng thêm theo chu kỳ Vô tận (1,0 ở chu kỳ đầu và ở các chế độ khác). Boss dùng số hit riêng theo độ khó
     * (bosses.csv) nên không nhân enemy_hp_mult của độ khó; chỉ lấy phần của chu kỳ.
     */
    protected static float cycleHpFactor(BossContext ctx) {
        float diff = GameData.get().difficulty(ctx.getDifficulty()).enemyHpMult();
        return diff > 0f ? ctx.getStatScale().hpMult / diff : 1f;
    }

    // ===== MỖI FRAME (template) =====

    @Override
    protected final void move() {
        if (isHeld()) return;
        if (entering) {
            y += ENTER_SPEED;
            if (y >= restY) {
                y = restY;
                entering = false;
                onEntered();
            }
            return;
        }
        tick++;
        if (pauseTimer > 0) { pauseTimer--; return; }
        updatePhase();
        if (!moveSuspended && !stationary) {
            y += Math.max(-1.5f, Math.min(1.5f, restY - y));      // bị đẩy lùi thì từ từ trở về độ cao nghỉ
            moveBoss();
        }
        for (AttackPattern p : new ArrayList<>(patterns)) p.update();
    }

    /** Boss đang bị giữ ngoài màn hình (Vịt Đầu Đàn chờ hạ Gà tẩy não mở màn): không làm gì cả. */
    protected boolean isHeld() { return false; }

    /** Quỹ đạo di chuyển riêng của từng boss. */
    protected abstract void moveBoss();

    /** Gọi một lần khi boss vừa bay vào sân xong (kể cả lần vào lại sau khi lướt). */
    protected void onEntered() { }

    /** Gọi một lần ngay sau khi boss được thêm vào ván. */
    public void onSpawned() { }

    private void updatePhase() {
        int idx = -1;
        float ratio = getHpRatio();
        for (int i = 0; i < phases.size(); i++) if (phases.get(i).contains(ratio)) { idx = i; break; }
        if (idx < 0 && !phases.isEmpty()) idx = ratio <= 0f ? phases.size() - 1 : 0;
        if (idx < 0 || idx == phaseIndex) return;
        boolean first = phaseIndex < 0;
        stopPatterns();
        phaseIndex = idx;
        BossPhase ph = phases.get(idx);
        for (String key : ph.getPatterns()) {
            AttackPattern p = AttackPatternFactory.create(key, ph, this, ctx);
            if (p != null) patterns.add(p);
        }
        if (!first) {
            ctx.flash(PHASE_FLASH_FRAMES);
            ctx.shake(PHASE_SHAKE_FRAMES);
            ctx.publish(EventType.BOSS_PHASE_CHANGED, this, ph.getNumber());
            pauseTimer = PHASE_PAUSE_FRAMES;
        }
        for (AttackPattern p : new ArrayList<>(patterns)) p.start();
    }

    private void stopPatterns() {
        for (AttackPattern p : patterns) p.stop();
        patterns.clear();
    }

    @Override
    protected void onDeath() {
        stopPatterns();
        super.onDeath();
    }

    /** Boss không bao giờ tự hủy vì bay khỏi màn hình (lướt ra ngoài là chủ ý). */
    @Override
    protected void checkOffScreen() { }

    // ===== DI CHUYỂN TIỆN ÍCH CHO LỚP CON =====

    /** Đi ngang qua lại trong [patrolMinX, patrolMaxX]; bobAmplitude > 0 thì nhấp nhô lên xuống quanh độ cao nghỉ. */
    protected void patrol(float spd, float bobAmplitude) {
        x += patrolDir * spd;
        if (x <= patrolMinX) { x = patrolMinX; patrolDir = 1; }
        else if (x + width >= patrolMaxX) { x = patrolMaxX - width; patrolDir = -1; }
        if (bobAmplitude > 0) y = restY + (float) Math.sin(tick * 0.03) * bobAmplitude;
    }

    // ===== ĐIỀU KHIỂN TỪ PATTERN =====

    public void setInvulnerable(boolean v) { invulnerable = v; }

    /** true = boss đứng yên tại chỗ (đang lướt, đang giữ vị trí cố định...). */
    public void setMoveSuspended(boolean v) { moveSuspended = v; }

    /** Đứng yên ở độ cao cố định (giai đoạn cuối Thiên Ưng). */
    public void setStationary(boolean v) { stationary = v; }

    public void setPosition(float nx, float ny) { x = nx; y = ny; }

    /** Boss bay vào sân lại từ phía trên (sau khi lướt ra khỏi màn). */
    public void reenter() {
        y = -height;
        entering = true;
        moveSuspended = false;
        invulnerable = false;
    }

    public void setRestY(float v) { restY = v; }

    /** Không bay vào sân (captain tách ra giữa sân, đã ở trong màn hình). */
    public void skipEntering() { entering = false; }

    /** Boss chỉ lùi một phần khi bị chiêu cuối đẩy. */
    @Override
    public void knockback(float pixels) { y = Math.max(restY - 24f, y - pixels * 0.4f); }

    // ===== TRẠNG THÁI =====

    @Override
    public boolean isInvulnerable() { return invulnerable || entering || isHeld(); }

    @Override
    public boolean isBoss() { return true; }

    /** Boss có đang ở thế bắn được không (đã vào sân, không bị giữ, không bất tử vì lướt, không đang khựng). */
    public boolean canAttack() { return !entering && !invulnerable && !moveSuspended && pauseTimer == 0 && !isHeld() && isVisible(); }

    public boolean isEntering() { return entering; }
    public boolean isStationary() { return stationary; }
    public BossType getBossType() { return bossType; }
    public BossMode getMode() { return mode; }
    public int getCurrentPhaseNumber() { return phaseIndex < 0 ? 0 : phases.get(phaseIndex).getNumber(); }
    public int getPhaseCount() { return phases.size(); }
    public List<AttackPattern> getPatterns() { return List.copyOf(patterns); }
    public int getTick() { return tick; }
    public float getRestY() { return restY; }

    /** Đạn của boss: sát thương = bullet_damage x hệ số độ khó/chu kỳ. */
    public int getBulletDamage() { return Math.max(1, Math.round(def.bulletDamage() * scale.damageMult)); }

    public float getBulletSpeed() { return def.bulletSpeed(); }

    public int getVolleyCount() { return def.getVolley(ctx.getDifficulty()); }

    public int getFireCooldownFrames() { return def.fireCooldownFrames(); }

    public float getMuzzleX() { return x + width / 2f; }

    public float getMuzzleY() { return y + height * 0.85f; }

    // ===== VẼ =====

    /** Vẽ khung hiện tại co giãn theo kích thước boss (captain nhỏ hơn bản gốc). */
    @Override
    protected boolean drawSprite(Graphics g) {
        BufferedImage f = animator == null ? null : animator.getCurrentFrame();
        if (f == null) return false;
        g.drawImage(f, Math.round(x), Math.round(y), width, height, null);
        return true;
    }

    @Override
    protected void drawPlaceholder(Graphics g) {
        g.setColor(new Color(150, 60, 60));
        g.fillRect(Math.round(x), Math.round(y), width, height);
    }

    /** Đạn nhắm/bắn từ boss dùng chung hàm của Shots. */
    protected GameObject player() { return ctx.getPlayer(); }
}
