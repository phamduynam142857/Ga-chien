package userinterface.screen;

import gameobject.type.EndingType;

/** Yêu cầu mở EndingScreen cho kết thúc type; onDone chạy khi người chơi đóng màn kết thúc. */
public record EndingRequest(EndingType type, Runnable onDone) { }
