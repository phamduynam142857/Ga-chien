package gameobject.item;

import gameobject.Player;
import gameobject.type.ItemType;

/** HẠT THÓC: hồi máu. */
public class Paddy extends Item {

    public Paddy(float centerX, float centerY) { super(ItemType.PADDY, centerX, centerY); }

    @Override
    public void applyEffect(Player player) { player.heal(value); }
}
