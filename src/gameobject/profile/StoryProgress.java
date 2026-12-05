package gameobject.profile;

import gameobject.type.EndingType;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

/**
 * Tiến trình cốt truyện: điểm Lòng Dũng Cảm, các lựa chọn thoại, thoại đã xem, kết thúc đã mở.
 *
 * Chọn kết thúc (computeEnding), luật ĐỀ XUẤT chờ nhóm chốt:
 *   - câu hỏi cuối màn 5 ("stage5_final") chọn Trả thù (REVENGE)            -> kết thúc C: Trả thù
 *   - chọn Tha thứ (FORGIVE) và Lòng Dũng Cảm >= ending_forgive_min_courage  -> kết thúc A: Tha thứ
 *   - các trường hợp còn lại (Ra đi, hoặc Tha thứ nhưng chưa đủ dũng cảm)     -> kết thúc B: Ra đi
 */
public class StoryProgress implements Saveable {

    private int courage = 0;
    private final Map<String, String> choices = new LinkedHashMap<>();
    private final Map<String, Integer> choiceDeltas = new LinkedHashMap<>();   // điểm dũng cảm mà từng câu trả lời đã cộng
    private final Set<String> seenDialogues = new HashSet<>();
    private final Set<EndingType> unlockedEndings = new HashSet<>();

    public int getCourage() { return courage; }

    public void addCourage(int delta) { courage += delta; }

    public void recordChoice(String choiceId, String option) { choices.put(choiceId, option); }

    /**
     * Trả lời một câu hỏi hội thoại: ghi kết quả và cộng điểm dũng cảm.
     * Trả lời lại cùng câu hỏi thì thay kết quả cũ và hoàn lại điểm cũ, nên điểm không bị cộng dồn.
     */
    public void answer(String choiceId, String result, int courageDelta) {
        courage += courageDelta - choiceDeltas.getOrDefault(choiceId, 0);
        choiceDeltas.put(choiceId, courageDelta);
        choices.put(choiceId, result);
    }

    public String getChoice(String choiceId) { return choices.get(choiceId); }

    public boolean hasSeen(String key) { return seenDialogues.contains(key); }

    public void markSeen(String key) { seenDialogues.add(key); }

    /** Mã câu hỏi cuối màn 5 trong story_stage5.txt, giá trị trả lời là tên EndingType. */
    public static final String FINAL_CHOICE_ID = "stage5_final";

    public EndingType computeEnding() {
        String pick = choices.getOrDefault(FINAL_CHOICE_ID, "");
        if (pick.equals(EndingType.REVENGE.name())) return EndingType.REVENGE;
        int need = gameobject.data.GameData.get().rules().endingForgiveMinCourage();
        if (pick.equals(EndingType.FORGIVE.name()) && courage >= need) return EndingType.FORGIVE;
        return EndingType.LEAVE;
    }

    public void unlockEnding(EndingType e) { unlockedEndings.add(e); }

    public boolean isEndingUnlocked(EndingType e) { return unlockedEndings.contains(e); }

    @Override
    public void toProperties(Properties p, String prefix) {
        p.setProperty(prefix + "courage", String.valueOf(courage));
        for (Map.Entry<String, String> e : choices.entrySet()) p.setProperty(prefix + "choice." + e.getKey(), e.getValue());
        for (Map.Entry<String, Integer> e : choiceDeltas.entrySet()) p.setProperty(prefix + "choicedelta." + e.getKey(), String.valueOf(e.getValue()));
        p.setProperty(prefix + "seen", Util.join(seenDialogues));
        p.setProperty(prefix + "endings", Util.join(unlockedEndings));
    }

    @Override
    public void fromProperties(Properties p, String prefix) {
        courage = Util.intOf(p, prefix + "courage", 0);
        choices.clear();
        choiceDeltas.clear();
        String cp = prefix + "choice.", dp = prefix + "choicedelta.";
        for (String key : p.stringPropertyNames()) {
            if (key.startsWith(cp)) choices.put(key.substring(cp.length()), p.getProperty(key));
            else if (key.startsWith(dp)) choiceDeltas.put(key.substring(dp.length()), Util.intOf(p, key, 0));
        }
        seenDialogues.clear();
        String seen = p.getProperty(prefix + "seen", "");
        for (String s : seen.split(",")) if (!s.isBlank()) seenDialogues.add(s.trim());
        unlockedEndings.clear();
        unlockedEndings.addAll(Util.enumListOf(p, prefix + "endings", EndingType.class));
    }
}
