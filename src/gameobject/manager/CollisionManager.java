package gameobject.manager;

import animation.fx.ExplosionEffect;
import animation.fx.FloatingText;
import animation.fx.HitSpark;
import gameobject.Player;
import gameobject.Projectile;
import gameobject.ThunderCrow;
import gameobject.enemy.Enemy;
import gameobject.hazard.Hazard;
import gameobject.item.Item;
import gameobject.type.EventType;
import gameobject.type.ProjectileBehavior;
import java.awt.Color;
import java.awt.Rectangle;

/**
 * Xử lý va chạm mỗi frame theo THỨ TỰ CỐ ĐỊNH (xem PIPELINE mục 6):
 *  0. đạn người chơi chạm vùng chặn đạn (lá sen) thì bị hủy
 *  1. đạn người chơi trúng quái (có xuyên, nổ)
 *  2. đạn quái trúng người chơi
 *  3. quái chạm người chơi (có thời gian hồi va chạm)
 *  4. vật phẩm: hút theo bán kính Hút Xu, nhặt khi chạm
 *  5. vùng nguy hiểm tác dụng lên người chơi (làm chậm, gió đẩy, sét, vùng sát thương)
 *  6. chiêu cuối Quạ Sấm: trừ máu quái trong vòng, xóa đạn quái
 * Lớp này không cộng thưởng: quái chết thì chỉ phát sự kiện ENEMY_KILLED, GameSession lo phần thưởng và rơi đồ.
 */
public class CollisionManager {

    private static final Color CRIT_COLOR = new Color(255, 220, 60);

    public void checkAll(GameSession s) {
        bulletsVsBlockers(s);
        playerProjectilesVsEnemies(s);
        enemyProjectilesVsPlayer(s);
        enemiesVsPlayer(s);
        itemsVsPlayer(s);
        hazardsVsPlayer(s);
        thunderCrow(s);
    }

    // ===== 0. ĐẠN NGƯỜI CHƠI vs VÙNG CHẶN ĐẠN (lá sen) =====

    private void bulletsVsBlockers(GameSession s) {
        if (s.getHazards().isEmpty()) return;
        for (Projectile p : s.getProjectiles()) {
            if (!p.isAlive() || !p.isPlayerProjectile()) continue;
            Rectangle pb = p.getBounds();
            for (Hazard h : s.getHazards()) {
                if (!h.blocksBullets() || !pb.intersects(h.getBounds())) continue;
                s.getEffects().add(new HitSpark(p.getCenterX(), p.getCenterY(), new Color(120, 220, 140)));
                p.destroy();
                break;
            }
        }
    }

    // ===== 1. ĐẠN NGƯỜI CHƠI vs QUÁI =====

    private void playerProjectilesVsEnemies(GameSession s) {
        for (Projectile p : s.getProjectiles()) {
            if (!p.isAlive() || !p.isPlayerProjectile()) continue;
            Rectangle pb = p.getBounds();
            for (Enemy e : s.getEnemies()) {
                if (!e.isAlive() || !e.isVisible() || e.isInvulnerable() || p.hasHit(e)) continue;
                if (!pb.intersects(e.getBounds())) continue;

                p.registerHit(e);
                hitEnemy(s, e, p.getDamage(), p.isCritical(), p.getCenterX(), p.getCenterY());
                if (p.getBlastRadius() > 0) explode(s, p, e);

                // đạn nổ luôn hủy sau khi nổ; đạn thường còn lượt xuyên thì bay tiếp
                boolean keepFlying = p.getBehavior() != ProjectileBehavior.EXPLOSIVE && p.consumePierce();
                if (!keepFlying) {
                    p.destroy();
                    break;
                }
            }
        }
    }

    /** Nổ tại điểm đạn trúng: mọi quái khác trong bán kính chịu sát thương x tỉ lệ nổ (một lần). */
    private void explode(GameSession s, Projectile p, Enemy directHit) {
        float cx = p.getCenterX(), cy = p.getCenterY();
        int radius = p.getBlastRadius();
        int dmg = Math.max(1, Math.round(p.getDamage() * p.getBlastDamageRatio()));
        s.getEffects().add(new ExplosionEffect(cx, cy, radius));
        for (Enemy e : s.getEnemies()) {
            if (e == directHit || !e.isAlive() || !e.isVisible() || e.isInvulnerable()) continue;
            float dx = e.getCenterX() - cx, dy = e.getCenterY() - cy;
            if (dx * dx + dy * dy <= (float) radius * radius) hitEnemy(s, e, dmg, false, e.getCenterX(), e.getCenterY());
        }
    }

    private void hitEnemy(GameSession s, Enemy e, int damage, boolean crit, float hx, float hy) {
        if (!e.takeDamage(damage)) return;
        s.getEffects().add(new HitSpark(hx, hy, crit ? CRIT_COLOR : Color.WHITE));
        if (crit) s.getEffects().add(new FloatingText(damage + "!", hx, hy - 8, CRIT_COLOR));
        if (e.claimReward()) s.getEvents().publish(EventType.ENEMY_KILLED, e, damage);
    }

    // ===== 2. ĐẠN QUÁI vs NGƯỜI CHƠI =====

    private void enemyProjectilesVsPlayer(GameSession s) {
        Player pl = s.getPlayer();
        if (!pl.isAlive()) return;
        Rectangle body = pl.getBounds();
        for (Projectile p : s.getProjectiles()) {
            if (!p.isAlive() || p.isPlayerProjectile()) continue;
            if (!p.getBounds().intersects(body)) continue;
            p.destroy();                                   // đạn luôn bị hủy, kể cả khi người chơi bất tử/có khiên
            damagePlayer(s, p.getDamage());
        }
    }

    // ===== 3. QUÁI CHẠM NGƯỜI CHƠI =====

    private void enemiesVsPlayer(GameSession s) {
        Player pl = s.getPlayer();
        if (!pl.isAlive()) return;
        Rectangle body = pl.getBounds();
        for (Enemy e : s.getEnemies()) {
            if (!e.isAlive() || !e.isVisible() || !e.isContactReady()) continue;
            if (!e.getBounds().intersects(body)) continue;
            e.startContactCooldown();                       // dù có mất máu hay không cũng chờ hết hồi mới tính lần sau
            damagePlayer(s, e.getDamage());
        }
    }

    private void damagePlayer(GameSession s, int damage) {
        Player pl = s.getPlayer();
        if (pl.takeDamage(damage)) {
            s.getEvents().publish(EventType.PLAYER_DAMAGED, pl, damage);
            s.getEffects().add(new FloatingText("-" + damage, pl.getCenterX(), pl.getY() - 6, new Color(255, 90, 90)));
        }
    }

    // ===== 4. VẬT PHẨM =====

    private void itemsVsPlayer(GameSession s) {
        Player pl = s.getPlayer();
        if (!pl.isAlive()) return;
        float radius = pl.getMagnetRadius();
        for (Item it : s.getItems()) {
            if (!it.isAlive() || it.isCollected()) continue;
            if (radius > 0 && !it.isMagnetized()) {
                float dx = pl.getCenterX() - it.getCenterX(), dy = pl.getCenterY() - it.getCenterY();
                if (dx * dx + dy * dy <= radius * radius) it.attractTo(pl);
            }
            if (it.checkPlayerCollision(pl)) {
                it.collect(pl);
                s.getEvents().publish(EventType.ITEM_COLLECTED, it, it.getValue());
                s.getEffects().add(new FloatingText(pickupLabel(it, pl), pl.getCenterX(), pl.getY() - 6, labelColor(it)));
            }
        }
    }

    // ===== 5. VÙNG NGUY HIỂM vs NGƯỜI CHƠI =====

    private void hazardsVsPlayer(GameSession s) {
        Player pl = s.getPlayer();
        if (!pl.isAlive()) return;
        pl.setSpeedMultiplier(1f);                         // vùng làm chậm đặt lại hệ số MỖI frame
        Rectangle body = pl.getBounds();
        for (Hazard h : s.getHazards()) {
            if (!h.isActive() || !h.getBounds().intersects(body)) continue;
            int dmg = h.applyTo(pl);
            if (dmg > 0) damagePlayer(s, dmg);
        }
    }

    // ===== 6. CHIÊU CUỐI QUẠ SẤM =====

    private void thunderCrow(GameSession s) {
        if (!(s.getPlayer().getSpecialSkill() instanceof ThunderCrow tc) || !tc.isActive()) return;
        for (Enemy e : s.getEnemies()) {
            if (!e.isAlive() || !e.isVisible() || e.isInvulnerable() || !tc.affects(e)) continue;
            tc.markHit(e);
            hitEnemy(s, e, tc.damageFor(e), false, e.getCenterX(), e.getCenterY());
            if (e.isAlive()) e.knockback(ThunderCrow.KNOCKBACK);
        }
        for (Projectile p : s.getProjectiles()) {
            if (p.isAlive() && !p.isPlayerProjectile() && tc.contains(p.getCenterX(), p.getCenterY())) p.destroy();
        }
    }

    private static String pickupLabel(Item it, Player pl) {
        return switch (it.getType()) {
            case COIN -> "+" + Math.max(1, Math.round(it.getValue() * pl.getRewardMultiplier())) + " xu";
            case PADDY -> "+" + it.getValue() + " máu";
            case RED_WORM -> "Tốc bắn!";
            case STRAW_SHIELD -> "Khiên!";
            case STAR -> "Sao!";
        };
    }

    private static Color labelColor(Item it) {
        return switch (it.getType()) {
            case COIN -> new Color(255, 215, 0);
            case PADDY -> new Color(120, 230, 120);
            case RED_WORM -> new Color(255, 110, 90);
            case STRAW_SHIELD -> new Color(110, 220, 255);
            case STAR -> new Color(255, 130, 230);
        };
    }
}
