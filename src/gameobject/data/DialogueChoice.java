package gameobject.data;

/**
 * Một lựa chọn trong hội thoại. choiceId nhóm các lựa chọn của cùng một câu hỏi (ví dụ "stage3_mimi");
 * courageDelta cộng vào điểm Lòng Dũng Cảm; result là giá trị ghi lại cho câu hỏi đó (mặc định là số thứ tự 1, 2, 3...).
 */
public record DialogueChoice(String choiceId, String text, int courageDelta, String result) { }
