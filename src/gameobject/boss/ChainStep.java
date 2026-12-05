package gameobject.boss;

import gameobject.type.EnemyType;

/** Một bước trong chuỗi quái nhỏ của Vịt Đầu Đàn (chế độ Đấu Boss): hạ hết nhóm trước thì sinh {@code count} quái loại {@code type}, mỗi con {@code hits} hit. */
public record ChainStep(EnemyType type, int count, int hits) { }
