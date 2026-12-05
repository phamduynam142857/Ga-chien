package gameobject.data;

import java.util.List;

/**
 * Một dòng trong endless_drops.csv. waves rỗng = áp dụng cho wave thường chu kỳ 2 trở đi.
 * dropChancePct = -1 khi xác suất là công thức (xem dropChanceFormula).
 * weights: trọng số chọn Thóc, Sâu Đỏ, Khiên, Sao theo thứ tự đó.
 */
public record EndlessDropRule(String scenario, List<Integer> waves, int dropChancePct, String dropChanceFormula,
                              int[] weights, String guaranteed) { }
