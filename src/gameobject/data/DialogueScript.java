package gameobject.data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Kịch bản hội thoại của một file văn bản trong res/data (story_stage1.txt ... story_stage5.txt, story_ending.txt).
 *
 * Định dạng (UTF-8):
 *   # dòng bắt đầu bằng # là ghi chú; dòng trống bị bỏ qua
 *   [PRE]                                  đầu đoạn; tên đoạn tùy file: PRE, MID, POST (màn) hoặc FORGIVE, LEAVE, REVENGE (kết thúc)
 *   Coco|portrait_coco|Nội dung thoại      người nói | mã chân dung | lời thoại (dấu | trong lời thoại vẫn dùng được)
 *   ||Lời dẫn truyện                       không người nói, không chân dung
 *   ?|stage3_mimi|Tha thứ|courage=+2;result=FORGIVE   lựa chọn, gắn vào dòng thoại ngay trước nó
 * Các lựa chọn liên tiếp phải cùng một mã câu hỏi. Hiệu ứng: courage=số nguyên, result=chữ.
 */
public final class DialogueScript {

    private final String name;
    private final Map<String, List<DialogueLine>> sections;

    private DialogueScript(String name, Map<String, List<DialogueLine>> sections) {
        this.name = name;
        this.sections = sections;
    }

    /** Đọc từ các dòng của file. Ném GameDataException nêu tên file và số dòng nếu sai định dạng. */
    public static DialogueScript parse(String fileName, List<String> lines) {
        Map<String, List<Object[]>> raw = new LinkedHashMap<>();       // đoạn -> các {speaker, portrait, text, List<DialogueChoice>}
        List<Object[]> current = null;
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).strip();
            int no = i + 1;
            if (line.isEmpty() || line.startsWith("#")) continue;
            if (line.startsWith("[") && line.endsWith("]")) {
                String key = line.substring(1, line.length() - 1).strip().toUpperCase();
                if (key.isEmpty() || raw.containsKey(key)) throw error(fileName, no, "tên đoạn rỗng hoặc trùng: " + line);
                current = new ArrayList<>();
                raw.put(key, current);
                continue;
            }
            if (current == null) throw error(fileName, no, "dòng thoại nằm trước tên đoạn, ví dụ [PRE]");
            if (line.startsWith("?")) {
                String[] f = line.split("\\|", 4);
                if (f.length < 3) throw error(fileName, no, "dòng lựa chọn cần dạng ?|mã câu hỏi|nội dung|hiệu ứng");
                if (current.isEmpty()) throw error(fileName, no, "lựa chọn phải đứng sau một dòng thoại");
                Object[] owner = current.get(current.size() - 1);
                @SuppressWarnings("unchecked")
                List<DialogueChoice> choices = (List<DialogueChoice>) owner[3];
                String id = f[1].strip();
                if (id.isEmpty()) throw error(fileName, no, "thiếu mã câu hỏi");
                if (!choices.isEmpty() && !choices.get(0).choiceId().equals(id)) throw error(fileName, no, "các lựa chọn của một dòng thoại phải cùng mã câu hỏi");
                int courage = 0;
                String result = String.valueOf(choices.size() + 1);
                if (f.length == 4 && !f[3].isBlank()) {
                    for (String eff : f[3].split(";")) {
                        String[] kv = eff.split("=", 2);
                        if (kv.length != 2) throw error(fileName, no, "hiệu ứng sai: '" + eff + "'");
                        String k = kv[0].strip(), v = kv[1].strip();
                        switch (k) {
                            case "courage" -> {
                                try { courage = Integer.parseInt(v.startsWith("+") ? v.substring(1) : v); }
                                catch (NumberFormatException e) { throw error(fileName, no, "courage phải là số nguyên: '" + v + "'"); }
                            }
                            case "result" -> result = v;
                            default -> throw error(fileName, no, "hiệu ứng không biết: '" + k + "'");
                        }
                    }
                }
                choices.add(new DialogueChoice(id, f[2].strip(), courage, result));
                continue;
            }
            String[] f = line.split("\\|", 3);
            if (f.length < 3) throw error(fileName, no, "dòng thoại cần dạng người nói|mã chân dung|nội dung");
            if (f[2].isBlank()) throw error(fileName, no, "lời thoại rỗng");
            current.add(new Object[]{f[0].strip(), f[1].strip(), f[2].strip(), new ArrayList<DialogueChoice>()});
        }
        Map<String, List<DialogueLine>> out = new LinkedHashMap<>();
        for (Map.Entry<String, List<Object[]>> e : raw.entrySet()) {
            List<DialogueLine> list = new ArrayList<>();
            for (Object[] o : e.getValue()) {
                @SuppressWarnings("unchecked")
                List<DialogueChoice> choices = List.copyOf((List<DialogueChoice>) o[3]);
                if (choices.size() == 1) throw new GameDataException(fileName + ": đoạn [" + e.getKey() + "] có câu hỏi chỉ một lựa chọn: '" + o[2] + "'");
                list.add(new DialogueLine((String) o[0], (String) o[1], (String) o[2], choices));
            }
            out.put(e.getKey(), Collections.unmodifiableList(list));
        }
        return new DialogueScript(fileName, out);
    }

    private static GameDataException error(String file, int line, String msg) {
        return new GameDataException(file + " dòng " + line + ": " + msg);
    }

    /** Các dòng của một đoạn (rỗng nếu file không có đoạn đó). */
    public List<DialogueLine> section(String key) { return sections.getOrDefault(key.toUpperCase(), List.of()); }

    public boolean has(String key) { return !section(key).isEmpty(); }

    public Set<String> sectionNames() { return sections.keySet(); }

    public String getName() { return name; }
}
