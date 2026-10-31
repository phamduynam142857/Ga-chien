package gameobject.item;

import gameobject.Player;

import java.awt.Color;

public class Star extends Item {
    private static final int SIZE = 28;

    public Star(float centerX, float centerY) {
        super(centerX - SIZE / 2f, centerY - SIZE / 2f, SIZE, SIZE, 1.5f, 1);
        this.color = Color.MAGENTA;
        this.label = "*";
    }

    @Override
    public void applyEffect(Player player) {
        player.upgradeWeapons();            // +1 cấp đạn
    }
}
