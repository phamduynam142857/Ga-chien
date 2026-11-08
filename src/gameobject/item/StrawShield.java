package gameobject.item;

import gameobject.Player;

import java.awt.Color;

/** Khiên rơm: chặn mọi sát thương trong 300 frame (3,75 giây ở 80 FPS). */
public class StrawShield extends Item {
    private static final int SIZE = 26;

    public StrawShield(float centerX, float centerY) {
        super(ItemType.STRAW_SHIELD, centerX - SIZE / 2f, centerY - SIZE / 2f, SIZE, SIZE, 2f, 300);
        this.color = Color.CYAN;
        this.label = "S";
    }

    @Override
    public void applyEffect(Player player) {
        player.activateShield(value);        // khiên 300 frame (3,75 giây)
    }
}
