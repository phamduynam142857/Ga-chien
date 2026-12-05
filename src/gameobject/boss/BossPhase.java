package gameobject.boss;

import gameobject.data.BossPhaseDef;
import java.util.List;

/**
 * Một giai đoạn của boss: khoảng máu (%), danh sách kiểu tấn công và tham số theo độ khó, lấy từ boss_phases.csv.
 * Giai đoạn n áp dụng khi hpTo% &lt; máu% &lt;= hpFrom% (giai đoạn đầu: 100 xuống 50 gồm cả 100).
 */
public class BossPhase {

    private final BossPhaseDef def;
    private final int difficultyIndex;

    public BossPhase(BossPhaseDef def, int difficultyIndex) {
        this.def = def;
        this.difficultyIndex = difficultyIndex;
    }

    public boolean contains(float hpRatio) {
        float pct = hpRatio * 100f;
        return pct <= def.hpFromPct() + 0.001f && pct > def.hpToPct() + 0.001f;
    }

    public int getNumber() { return def.phase(); }
    public int getHpFromPct() { return def.hpFromPct(); }
    public int getHpToPct() { return def.hpToPct(); }
    public List<String> getPatterns() { return def.patterns(); }
    public boolean hasParam(String key) { return def.params().containsKey(key); }
    public String param(String key) { return def.param(key, difficultyIndex); }

    public int intParam(String key, int fallback) {
        String v = param(key);
        if (v == null || v.isEmpty()) return fallback;
        try { return Integer.parseInt(v.trim()); } catch (NumberFormatException e) { return fallback; }
    }

    public float floatParam(String key, float fallback) {
        String v = param(key);
        if (v == null || v.isEmpty()) return fallback;
        try { return Float.parseFloat(v.trim()); } catch (NumberFormatException e) { return fallback; }
    }
}
