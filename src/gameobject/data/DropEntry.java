package gameobject.data;

import gameobject.type.ItemType;

/** Một dòng trong enemy_drops.csv: rơi itemType với xác suất chancePct (%), mỗi lần rơi count cái. */
public record DropEntry(ItemType itemType, int chancePct, int count) { }
