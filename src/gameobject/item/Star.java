package gameobject.item;

import gameobject.Player;
import gameobject.data.GameData;
import gameobject.data.GameRules;
import gameobject.type.ItemType;
import java.util.Random;

/**
 * NGÔI SAO: +1 cấp vũ khí trong màn (tối đa 5 cấp). Khi vũ khí đã tối đa thì quy đổi theo xác suất:
 * star_overflow_exp_chance_pct % được +star_overflow_exp EXP, còn lại được star_overflow_gold xu;
 * cả hai đều nhân hệ số thưởng của ván.
 */
public class Star extends Item {

    private static final Random RANDOM = new Random();

    public Star(float centerX, float centerY) { super(ItemType.STAR, centerX, centerY); }

    @Override
    public void applyEffect(Player player) {
        if (player.upgradeWeapon()) return;
        GameRules r = GameData.get().rules();
        float mult = player.getRewardMultiplier();
        if (RANDOM.nextInt(100) < r.starOverflowExpChancePct()) {
            player.gainExp(Math.max(1, Math.round(r.starOverflowExp() * mult)));
        } else {
            player.addGold(Math.max(1, Math.round(r.starOverflowGold() * mult)));
        }
    }
}
