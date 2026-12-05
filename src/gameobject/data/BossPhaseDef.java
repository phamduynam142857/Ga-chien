package gameobject.data;

import gameobject.type.BossMode;
import gameobject.type.BossType;
import java.util.List;
import java.util.Map;

/**
 * Một dòng trong boss_phases.csv. modes: BOTH (cả hai bản), STORY, hoặc BOSS_MODE.
 * params: giá trị theo độ khó ghi dạng a|b|c (dễ|thường|khó), ví dụ volley=5|7|9.
 */
public record BossPhaseDef(BossType bossType, String modes, int phase, int hpFromPct, int hpToPct,
                           List<String> patterns, Map<String, String> params) {

    public boolean appliesTo(BossMode mode) {
        return "BOTH".equalsIgnoreCase(modes) || modes.equalsIgnoreCase(mode.name());
    }

    /** Lấy tham số theo độ khó (0 = dễ, 1 = thường, 2 = khó). Chỉ có một giá trị thì dùng cho mọi độ khó. Không có thì trả null. */
    public String param(String key, int difficultyIndex) {
        String v = params.get(key);
        if (v == null) return null;
        String[] parts = v.split("\\|");
        return parts[Math.min(difficultyIndex, parts.length - 1)];
    }
}
