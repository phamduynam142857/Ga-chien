package userinterface.screen;

import gameobject.data.DialogueScript;

/**
 * Yêu cầu mở DialogueScreen.
 *
 * @param script     kịch bản (story_stageN.txt)
 * @param section    đoạn cần chiếu: PRE, MID hoặc POST
 * @param seenKey    khóa ghi "đã xem" vào hồ sơ khi chiếu xong, null nếu không ghi
 * @param background mã hình nền cuộn khi chiếu toàn màn hình; bỏ qua nếu là overlay
 * @param overlay    true: chiếu đè lên màn đang chơi (đoạn MID); false: chiếu toàn màn hình
 * @param onDone     chạy khi chiếu xong hoặc người chơi bỏ qua; có thể null
 */
public record DialogueRequest(DialogueScript script, String section, String seenKey, String background,
                              boolean overlay, Runnable onDone) { }
