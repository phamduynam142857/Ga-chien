package gameobject.item;

import gameobject.Player;

import java.awt.Color;

public class RedWorm extends Item {
    private static final int SIZE = 24;

    public RedWorm(float centerX, float centerY) {
        super(centerX - SIZE / 2f, centerY - SIZE / 2f, SIZE, SIZE, 2f, 400);
        this.color = Color.RED;
        this.label = "F";
    }

    @Override
    public void applyEffect(Player player) {
        player.boostFireRate(value);        // buff 400 frame
    }
}
