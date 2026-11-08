package gameobject.manager;

import gameobject.GameObject;
import gameobject.Player;
import gameobject.Projectile;
import gameobject.ProjectileBehavior;
import gameobject.SpecialSkill;
import gameobject.ThunderCrow;
import gameobject.enemy.Enemy;
import gameobject.item.Item;

import java.util.List;

/**
 * QUẢN LÝ VA CHẠM của toàn màn chơi. GamePanel gọi checkAll() mỗi frame sau khi mọi đối tượng đã update().
 *
 * Các luật:
 *  1. Đạn Player trúng quái: NORMAL/HOMING biến mất; PIERCING xuyên (mỗi quái trúng 1 lần); EXPLOSIVE nổ diện rộng.
 *  2. Đạn quái trúng Player: Player mất máu (nếu không bất tử/khiên), đạn biến mất.
 *  3. Quái đâm Player: CẢ HAI mất máu (quái mất sát thương đạn của vũ khí Player, Player mất damage của quái).
 *     Mỗi quái có hồi chiêu va chạm CONTACT_COOLDOWN_FRAMES; Player có khoảng bất tử sau khi trúng đòn.
 *  4. Kỹ năng Tiếng Gáy Thần Sấm: sát thương cố định, xóa đạn quái trong vùng sóng, đẩy lùi quái thường.
 *  5. Player nhặt vật phẩm.
 * Quái chết thì phần thưởng (EXP, vàng, điểm) được cộng cho Player và vật phẩm rơi (nếu có) thêm vào danh sách items.
 * Việc xóa đối tượng đã chết khỏi danh sách do GamePanel làm.
 */
public class CollisionManager {

    /** Bán kính nổ của đạn EXPLOSIVE (tính từ tâm viên đạn). */
    public static final float BLAST_RADIUS = 80f;

    public void checkAll(Player player, List<Enemy> enemies, List<Projectile> projectiles, List<Item> items) {
        steerHomingProjectiles(projectiles, enemies);
        checkPlayerProjectilesVsEnemies(player, enemies, projectiles, items);
        checkEnemyProjectilesVsPlayer(player, projectiles);
        checkEnemiesVsPlayer(player, enemies, items);
        checkSpecialSkill(player, enemies, projectiles, items);
        checkItemsVsPlayer(player, items);
    }

    // ===== 1. ĐẠN PLAYER ↔ QUÁI =====

    /** Đạn HOMING bẻ hướng về quái còn sống gần nhất. */
    private void steerHomingProjectiles(List<Projectile> projectiles, List<Enemy> enemies) {
        for (Projectile p : projectiles) {
            if (!p.isAlive() || !p.isPlayerProjectile() || p.getBehavior() != ProjectileBehavior.HOMING) continue;
            Enemy nearest = null;
            float best = Float.MAX_VALUE;
            for (Enemy e : enemies) {
                if (!e.isAlive()) continue;
                float d = distanceSq(p, e);
                if (d < best) {
                    best = d;
                    nearest = e;
                }
            }
            if (nearest != null) p.steerToward(nearest.getCenterX(), nearest.getCenterY());
        }
    }

    private void checkPlayerProjectilesVsEnemies(Player player, List<Enemy> enemies,
                                                 List<Projectile> projectiles, List<Item> items) {
        for (Projectile p : projectiles) {
            if (!p.isAlive() || !p.isPlayerProjectile()) continue;
            for (Enemy e : enemies) {
                if (!e.isAlive() || p.hasHit(e) || !p.intersects(e)) continue;

                switch (p.getBehavior()) {
                    case EXPLOSIVE -> {
                        explode(p, player, enemies, items);
                        p.destroy();
                    }
                    case PIERCING -> {
                        p.registerHit(e);
                        damageEnemy(e, p.getDamage(), player, items);
                    }
                    default -> {
                        damageEnemy(e, p.getDamage(), player, items);
                        p.destroy();
                    }
                }
                if (!p.isAlive()) break;
            }
        }
    }

    private void explode(Projectile p, Player player, List<Enemy> enemies, List<Item> items) {
        for (Enemy e : enemies) {
            if (e.isAlive() && distanceSq(p, e) <= BLAST_RADIUS * BLAST_RADIUS) {
                damageEnemy(e, p.getDamage(), player, items);
            }
        }
    }

    // ===== 2. ĐẠN QUÁI ↔ PLAYER =====

    private void checkEnemyProjectilesVsPlayer(Player player, List<Projectile> projectiles) {
        if (!player.isAlive()) return;
        for (Projectile p : projectiles) {
            if (!p.isAlive() || p.isPlayerProjectile() || !p.intersects(player)) continue;
            player.takeDamage(p.getDamage());
            p.destroy();
        }
    }

    // ===== 3. QUÁI ĐÂM PLAYER =====

    private void checkEnemiesVsPlayer(Player player, List<Enemy> enemies, List<Item> items) {
        if (!player.isAlive()) return;
        for (Enemy e : enemies) {
            if (!e.isAlive() || !e.isContactReady() || !e.intersects(player)) continue;
            e.startContactCooldown();
            damageEnemy(e, player.getContactDamage(), player, items);
            player.takeDamage(e.getDamage());
        }
    }

    // ===== 4. KỸ NĂNG TIẾNG GÁY THẦN SẤM =====

    private void checkSpecialSkill(Player player, List<Enemy> enemies, List<Projectile> projectiles, List<Item> items) {
        SpecialSkill skill = player.getSpecialSkill();
        // TODO: nếu sau này có kỹ năng khác thì chuyển sang xử lý đa hình (SpecialSkill.apply...)
        if (!(skill instanceof ThunderCrow)) return;
        ThunderCrow crow = (ThunderCrow) skill;
        if (!crow.isActive()) return;

        for (Enemy e : enemies) {
            if (!e.isAlive() || !crow.affects(e)) continue;
            crow.markHit(e);
            int damage = e.isBoss() ? Math.round(ThunderCrow.DAMAGE * ThunderCrow.BOSS_DAMAGE_RATIO)
                                    : ThunderCrow.DAMAGE;
            damageEnemy(e, damage, player, items);
            if (e.isAlive() && !e.isBoss()) e.knockback(ThunderCrow.KNOCKBACK_PIXELS);
        }

        for (Projectile p : projectiles) {
            if (p.isAlive() && !p.isPlayerProjectile() && crow.contains(p.getCenterX(), p.getCenterY())) {
                p.destroy();
            }
        }
    }

    // ===== 5. VẬT PHẨM ↔ PLAYER =====

    private void checkItemsVsPlayer(Player player, List<Item> items) {
        if (!player.isAlive()) return;
        for (Item item : items) {
            if (item.checkPlayerCollision(player)) item.collect(player);
        }
    }

    // ===== HÀM DÙNG CHUNG =====

    /** Gây sát thương cho quái; nếu quái chết thì phát thưởng cho Player. */
    private void damageEnemy(Enemy enemy, int damage, Player player, List<Item> items) {
        enemy.takeDamage(damage);
        if (enemy.claimReward()) {
            player.gainExp(enemy.getRewardExp());
            player.addGold(enemy.getRewardGold());
            player.addScore(enemy.getRewardScore());
            Item drop = enemy.dropItem();
            if (drop != null) items.add(drop);
        }
    }

    private float distanceSq(GameObject a, GameObject b) {
        float dx = a.getCenterX() - b.getCenterX();
        float dy = a.getCenterY() - b.getCenterY();
        return dx * dx + dy * dy;
    }
}
