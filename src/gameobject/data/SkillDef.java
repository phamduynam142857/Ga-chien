package gameobject.data;

import gameobject.type.SkillBranch;
import gameobject.type.SkillType;
import java.util.Map;

/**
 * Một dòng trong skills.csv.
 * effects: khóa -> mảng giá trị. Khóa có nhiều giá trị (a|b|c) là giá trị THEO TỪNG CẤP;
 * khóa chỉ có một giá trị là hằng số (nếu là phần thưởng theo cấp như crit_chance_pct thì nơi dùng tự nhân với cấp).
 */
public record SkillDef(SkillType type, SkillBranch branch, String nameVi, int row, int col, int maxRank,
                       String descriptionVi, Map<String, float[]> effects) {

    /** Giá trị của khóa ở cấp rank (1..maxRank). Cấp 0 hoặc khóa không tồn tại trả 0. */
    public float value(String key, int rank) {
        float[] v = effects.get(key);
        if (v == null || rank <= 0) return 0f;
        return v[Math.min(rank, v.length) - 1];
    }

    public boolean has(String key) { return effects.containsKey(key); }
}
