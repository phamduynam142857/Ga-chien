package gameobject.item;

import gameobject.Player;
import gameobject.type.ItemType;

/** KHIÊN RƠM: chặn mọi sát thương trong value frame (300 frame, khoảng 3,75 giây ở 80 FPS). */
public class StrawShield extends Item {

    public StrawShield(float centerX, float centerY) { super(ItemType.STRAW_SHIELD, centerX, centerY); }

    @Override
    public void applyEffect(Player player) { player.activateShield(value); }
}
