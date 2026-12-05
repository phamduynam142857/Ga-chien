package gameobject.data;

import java.util.List;

/**
 * Một dòng thoại. speaker và portraitId để trống là lời dẫn truyện. Nếu có choices thì sau dòng này người chơi phải chọn
 * một lựa chọn (không bỏ qua được).
 */
public record DialogueLine(String speaker, String portraitId, String text, List<DialogueChoice> choices) {

    public boolean isNarration() { return speaker.isEmpty() && portraitId.isEmpty(); }

    public boolean hasChoices() { return !choices.isEmpty(); }
}
