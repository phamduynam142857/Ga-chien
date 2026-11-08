package gameobject;

/** Ba nhánh của cây kỹ năng theo kịch bản. */
public enum SkillBranch {
    IRON_SPUR  ("Cựa Sắt"),     // sát thương
    WIND_WING  ("Cánh Gió"),    // tốc độ, né
    GOLDEN_EGG ("Trứng Vàng");  // hỗ trợ

    private final String displayName;

    SkillBranch(String displayName) { this.displayName = displayName; }

    public String getDisplayName() { return displayName; }
}
