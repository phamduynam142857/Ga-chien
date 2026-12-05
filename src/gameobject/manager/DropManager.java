package gameobject.manager;

import gameobject.data.DropEntry;
import gameobject.data.EndlessDropRule;
import gameobject.data.GameData;
import gameobject.data.GameRules;
import gameobject.enemy.Enemy;
import gameobject.item.Item;
import gameobject.item.ItemFactory;
import gameobject.type.BossType;
import gameobject.type.GameMode;
import gameobject.type.ItemType;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Quyết định rơi vật phẩm khi quái chết. Quy tắc (số liệu trong enemy_drops.csv, endless_drops.csv, rules.properties):
 *  - XU (Coin): mọi chế độ, theo bảng của từng loại quái.
 *  - ĐỒ KHÁC (Thóc, Sâu Đỏ, Khiên, Sao): Cốt truyện và Đấu Boss theo bảng của từng loại quái;
 *    Vô tận theo bảng wave (xác suất rơi rồi chọn theo trọng số) cộng đồ đảm bảo của wave.
 *  - Cứu nguy: máu dưới low_hp_ratio thì Thóc dễ rơi gấp low_hp_paddy_weight_mult lần.
 *  - Bảo hiểm (pity): pity_after_no_drop quái liên tiếp không rơi gì thì quái kế tiếp chắc chắn rơi một vật phẩm.
 *  - Tối đa max_shield_per_wave Khiên mỗi wave.
 */
public class DropManager {

    private static final Pattern GUARANTEE = Pattern.compile("(\\d+)\\s+([A-Z_]+)");
    private static final ItemType[] POWER_UPS = {ItemType.PADDY, ItemType.RED_WORM, ItemType.STRAW_SHIELD, ItemType.STAR};
    private static final int[] DEFAULT_WEIGHTS = {40, 25, 20, 15};
    private static final int WAVES_PER_CYCLE = 15;

    private final Random random;
    private final GameData data = GameData.get();
    private int noDropCounter = 0;
    private int shieldsThisWave = 0;
    private final List<ItemType> pendingGuaranteed = new ArrayList<>();

    public DropManager() { this(new Random()); }

    public DropManager(Random random) { this.random = random; }

    // ===== WAVE =====

    /** Đặt lại đếm khiên: StageRunner gọi mỗi khi bắt đầu một wave (mọi chế độ). Tối đa max_shield_per_wave Khiên mỗi wave. */
    public void resetWaveLimits() { shieldsThisWave = 0; }

    /** Gọi khi bắt đầu một wave Vô tận: đặt lại giới hạn và nạp đồ đảm bảo của wave theo endless_drops.csv. */
    public void startEndlessWave(int waveNumber, int cycle) {
        resetWaveLimits();
        pendingGuaranteed.clear();
        EndlessDropRule rule = ruleForWave(waveIndex(waveNumber));
        if (rule == null) return;
        Matcher m = GUARANTEE.matcher(rule.guaranteed());
        while (m.find()) {
            ItemType t;
            try { t = ItemType.valueOf(m.group(2)); } catch (IllegalArgumentException e) { continue; }
            if (t == ItemType.STAR && cycle >= 2) t = ItemType.PADDY;       // chu kỳ 2 trở đi: Sao đảm bảo đổi thành Thóc
            for (int i = 0; i < Integer.parseInt(m.group(1)); i++) pendingGuaranteed.add(t);
        }
    }

    public int getPendingGuaranteedCount() { return pendingGuaranteed.size(); }

    /** Đồ đảm bảo của wave hiện tại còn chưa rơi (bản sao). */
    public List<ItemType> getPendingGuaranteed() { return new ArrayList<>(pendingGuaranteed); }

    // ===== QUÁI CHẾT =====

    /** Các vật phẩm rơi ra tại vị trí quái vừa chết (danh sách có thể rỗng). */
    public List<Item> rollEnemyDrops(Enemy e, DropContext c) {
        GameRules rules = data.rules();
        float cx = e.getCenterX(), cy = e.getCenterY();
        List<Item> out = new ArrayList<>();
        boolean endless = c.mode == GameMode.ENDLESS;
        boolean lowHp = c.playerHpRatio < rules.lowHpRatio();

        for (DropEntry entry : data.dropTable(e.getType()).getEntries()) {
            if (endless && entry.itemType() != ItemType.COIN) continue;      // đồ khác của Vô tận theo bảng wave
            int chance = entry.chancePct();
            if (!endless && entry.itemType() == ItemType.PADDY && lowHp) {
                chance = Math.min(100, chance * rules.lowHpPaddyWeightMult());
            }
            if (roll(chance)) add(out, entry.itemType(), entry.count(), cx, cy);
        }

        if (endless) {
            ItemType t = rollEndlessPowerUp(c);
            if (t != null) add(out, t, 1, cx, cy);
            // đồ đảm bảo của wave: xác suất = (số đồ còn lại) / (số quái còn lại) nên chắc chắn rơi hết trước quái cuối
            if (!pendingGuaranteed.isEmpty()) {
                int remaining = Math.max(1, c.remainingInWave);
                if (random.nextInt(remaining) < pendingGuaranteed.size()) {
                    add(out, pendingGuaranteed.remove(0), 1, cx, cy);
                }
            }
        }

        // bảo hiểm: quá nhiều quái liên tiếp không rơi gì thì ép rơi một vật phẩm
        if (out.isEmpty()) {
            if (noDropCounter >= rules.pityAfterNoDrop()) {
                ItemType t = pickPowerUp(DEFAULT_WEIGHTS, c);
                if (t != null) add(out, t, 1, cx, cy);
                noDropCounter = 0;
            } else {
                noDropCounter++;
            }
        } else {
            noDropCounter = 0;
        }
        return out;
    }

    /**
     * Phần thưởng chắc chắn khi hạ boss theo boss_rewards.csv (Sao, Thóc, Coin, Sâu Đỏ, Khiên), tỏa quanh (cx, cy).
     * endlessCycle: chu kỳ Vô tận (0 nếu không phải Vô tận); từ chu kỳ 3 mỗi boss rơi thêm 1 Thóc.
     * bonus_gold của boss do hệ thống thưởng cộng thẳng, không rơi thành vật phẩm.
     */
    public List<Item> rollBossRewards(BossType boss, int endlessCycle, float cx, float cy) {
        var d = data.bossReward(boss);
        List<Item> out = new ArrayList<>();
        float spread = 70f;
        out.addAll(ItemFactory.createMany(ItemType.STAR, cx, cy, d.star(), spread));
        out.addAll(ItemFactory.createMany(ItemType.PADDY, cx, cy, d.paddy() + (endlessCycle >= 3 ? 1 : 0), spread));
        out.addAll(ItemFactory.createMany(ItemType.COIN, cx, cy, d.coinItems(), spread));
        out.addAll(ItemFactory.createMany(ItemType.RED_WORM, cx, cy, d.redWorm(), spread));
        out.addAll(ItemFactory.createMany(ItemType.STRAW_SHIELD, cx, cy, d.strawShield(), spread));
        return out;
    }

    // ===== VÔ TẬN: BẢNG WAVE =====

    private ItemType rollEndlessPowerUp(DropContext c) {
        int idx = waveIndex(c.waveNumber);
        boolean bossWave = data.endlessWave(idx).isBossWave();
        EndlessDropRule rule = (c.cycle >= 2 && !bossWave) ? ruleByName("CYCLE2PLUS") : ruleForWave(idx);
        if (rule == null) return null;
        int chance = rule.dropChancePct() >= 0 ? rule.dropChancePct() : Math.min(16, 10 + (c.cycle - 1));
        if (!roll(chance)) return null;
        return pickPowerUp(rule.weights(), c);
    }

    /** Chọn Thóc / Sâu Đỏ / Khiên / Sao theo trọng số, có cứu nguy, giới hạn khiên, và bỏ Sao khi vũ khí đã tối đa. */
    private ItemType pickPowerUp(int[] baseWeights, DropContext c) {
        GameRules rules = data.rules();
        int[] w = baseWeights.clone();
        if (c.playerHpRatio < rules.lowHpRatio()) w[0] *= rules.lowHpPaddyWeightMult();
        if (shieldsThisWave >= rules.maxShieldPerWave()) w[2] = 0;
        if (c.weaponAtMaxLevel) w[3] = 0;
        int total = 0;
        for (int v : w) total += v;
        if (total <= 0) return null;
        int r = random.nextInt(total);
        for (int i = 0; i < w.length; i++) {
            if (r < w[i]) return POWER_UPS[i];
            r -= w[i];
        }
        return null;
    }

    private EndlessDropRule ruleForWave(int waveIdx) {
        for (EndlessDropRule r : data.endlessDrops()) if (r.waves().contains(waveIdx)) return r;
        return null;
    }

    private EndlessDropRule ruleByName(String name) {
        for (EndlessDropRule r : data.endlessDrops()) if (r.scenario().equals(name)) return r;
        return null;
    }

    /** Wave hiển thị 1, 2, ... 16, 17 -> vị trí trong chu kỳ 1..15. */
    static int waveIndex(int waveNumber) { return ((Math.max(1, waveNumber) - 1) % WAVES_PER_CYCLE) + 1; }

    // ===== HÀM PHỤ =====

    private boolean roll(int chancePct) { return random.nextInt(100) < chancePct; }

    private void add(List<Item> out, ItemType t, int count, float cx, float cy) {
        if (t == ItemType.STRAW_SHIELD) {
            if (shieldsThisWave >= data.rules().maxShieldPerWave()) return;
            shieldsThisWave++;
        }
        out.addAll(ItemFactory.createMany(t, cx, cy, count, 18f));
    }
}
