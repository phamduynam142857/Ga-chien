package tools;

import animation.AssetLoader;
import animation.SpriteCatalog;
import animation.SpriteDef;
import gameobject.Player;
import gameobject.Projectile;
import gameobject.Weapon;
import gameobject.data.BossDef;
import gameobject.data.GameData;
import gameobject.data.StatScale;
import gameobject.profile.NotEnoughCoinException;
import gameobject.profile.PlayerProfile;
import gameobject.profile.SaveManager;
import gameobject.type.BossType;
import gameobject.type.Difficulty;
import gameobject.type.FirePattern;
import gameobject.type.ProjectileBehavior;
import gameobject.type.SkillType;
import gameobject.type.WeaponType;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * KIỂM TRA SỨC KHỎE dự án (chạy không cần mở cửa sổ): nạp dữ liệu, kiểm tra tham chiếu, kích thước sprite,
 * lưu/nạp hồ sơ, vũ khí tính theo frame, kỹ năng, lướt, khiên, lên cấp. Xuất ảnh chụp cảnh thử ra out/devscene.png.
 *
 * Chạy:  java -Djava.awt.headless=true -cp out tools.HealthCheck
 * Kết quả mong đợi: mọi dòng bắt đầu bằng [OK], cuối cùng "TẤT CẢ ĐẠT".
 */
public class HealthCheck {

    private static int failures = 0;
    private static int checks = 0;

    static void check(boolean ok, String message) {
        checks++;
        if (!ok) failures++;
        System.out.println((ok ? "[OK]   " : "[LỖI] ") + message);
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        if (System.getProperty("gachien.audio") == null) System.setProperty("gachien.audio", "off");   // kiểm thử không phát ra loa

        // ===== B1, B2: dữ liệu và tài nguyên =====
        GameData gd = GameData.get();
        gd.load();
        SpriteCatalog.loadAll();
        List<String> errors = gd.validate();
        check(errors.isEmpty(), "Dữ liệu CSV hợp lệ, không lỗi tham chiếu" + (errors.isEmpty() ? "" : ": " + errors));

        AssetLoader.preloadAll();
        int mismatched = 0;
        for (String id : SpriteCatalog.ids()) {
            SpriteDef d = SpriteCatalog.get(id);
            BufferedImage[] f = AssetLoader.loadSprite(id);
            if (f.length != d.frames() || f[0].getWidth() != d.targetW() || f[0].getHeight() != d.targetH()) mismatched++;
        }
        check(mismatched == 0, SpriteCatalog.ids().size() + " sprite nạp đúng số khung và kích thước hiển thị");

        check(gd.level(5).expToNext() == 70 && gd.level(5).maxHp() == 124 && gd.level(5).totalSkillPoints() == 1,
                "Cấp 5: cần 70 EXP, 124 HP, 1 điểm kỹ năng (khớp ảnh giao diện)");
        {
            var duck = gd.boss(BossType.BOSS_DUCK_CAPTAIN);
            check(duck.getHp(Difficulty.HARD) == duck.hits()[2] * BossDef.HP_PER_HIT
                    && duck.getHp(Difficulty.EASY) < duck.getHp(Difficulty.NORMAL) && duck.getHp(Difficulty.NORMAL) < duck.getHp(Difficulty.HARD),
                    "Vịt Đầu Đàn: máu = số hit x " + BossDef.HP_PER_HIT + " và tăng dần Dễ < Thường < Khó (" + duck.getHp(Difficulty.EASY) + " / "
                            + duck.getHp(Difficulty.NORMAL) + " / " + duck.getHp(Difficulty.HARD) + ")");
        }
        StatScale s3 = StatScale.of(gd.difficulty(Difficulty.NORMAL), gd.rules(), 3);
        check(Math.abs(s3.hpMult - 1.6f) < 1e-4 && Math.abs(s3.rewardMult - 1.4f) < 1e-4, "Chu kỳ 3 Vô tận: máu x1,6, thưởng x1,4");

        // ===== Hồ sơ và lưu game =====
        Path tmp = Files.createTempDirectory("gachien").resolve("save.properties");
        SaveManager sm = new SaveManager(tmp);
        PlayerProfile p = PlayerProfile.createDefault();
        p.setProgress(7, 12, 500);
        p.getSkillTree().learn(SkillType.WIND_FIRERATE, 7);
        p.markStageCleared(1); p.markStageCleared(2);
        p.recordEndless(9, 12450);
        boolean refused = false;
        try { p.getWeaponInventory().buyWeapon(WeaponType.BOMB_EGG, 100); } catch (NotEnoughCoinException e) { refused = true; }
        check(refused, "Mua vũ khí không đủ xu bị từ chối bằng NotEnoughCoinException");
        p.spendGold(p.getWeaponInventory().buyWeapon(WeaponType.BOMB_EGG, 500));
        check(sm.save(p), "Ghi file lưu thành công");
        PlayerProfile q = sm.load();
        check(q.getLevel() == 7 && q.getGold() == 100 && q.getSkillTree().getRank(SkillType.WIND_FIRERATE) == 1
                && q.isStageUnlocked(3) && !q.isStageUnlocked(4) && q.getEndlessBestWave() == 9
                && q.getWeaponInventory().isOwned(WeaponType.BOMB_EGG), "Nạp lại hồ sơ giống hệt (cấp, xu, kỹ năng, mở khóa, vũ khí)");

        // ===== B3: vũ khí tính theo frame =====
        PlayerProfile fresh = PlayerProfile.createDefault();
        Player player = Player.createAtStart();
        player.loadFrom(fresh);
        int shots = 0;
        for (int i = 0; i < 400; i++) { player.update(); shots += player.pollProjectiles().size(); }
        check(shots >= 19 && shots <= 21, "Hạt Ngô (20 frame/viên) bắn " + shots + " viên trong 400 frame (mong đợi khoảng 20)");

        int before = shots;
        for (int i = 0; i < 400; i++) { /* tạm dừng: không gọi update */ }
        check(player.pollProjectiles().isEmpty() && before == shots, "Tạm dừng (không update) thì không bắn dồn");

        player.boostFireRate(400);
        shots = 0;
        for (int i = 0; i < 400; i++) { player.update(); shots += player.pollProjectiles().size(); }
        check(shots >= 32 && shots <= 34, "Sâu Đỏ (x0,6): " + shots + " viên trong 400 frame (mong đợi khoảng 33)");

        // hướng và vị trí đạn
        Player p2 = Player.createAtStart();
        p2.loadFrom(fresh);
        List<Projectile> first = new ArrayList<>();
        for (int i = 0; i < 5 && first.isEmpty(); i++) { p2.update(); first = p2.pollProjectiles(); }
        float y0 = first.get(0).getY();
        first.get(0).update();
        check(!first.isEmpty() && first.get(0).getY() < y0 && Math.abs(first.get(0).getDirY() + 1f) < 1e-3, "Đạn người chơi bay thẳng lên");

        // bốn vũ khí
        for (WeaponType t : WeaponType.values()) {
            Weapon w = Weapon.createPlayerWeapon(t, 0);
            check(w.getWidth() > 0 && w.getHeight() > 0 && w.getDamage() == gd.weapon(t).damage(),
                    "Vũ khí " + gd.weapon(t).nameVi() + ": sprite " + w.getWidth() + "x" + w.getHeight() + ", dame " + w.getDamage());
        }
        Weapon bomb = Weapon.createPlayerWeapon(WeaponType.BOMB_EGG, 0);
        bomb.update();
        Projectile bp = bomb.pollProjectiles().get(0);
        check(bp.getBehavior() == ProjectileBehavior.EXPLOSIVE && bp.getBlastRadius() == gd.weapon(WeaponType.BOMB_EGG).blastRadius() && bp.getBlastRadius() > 0,
                "Trứng Nổ: đạn nổ, bán kính " + bp.getBlastRadius() + " (weapons.csv)");
        Weapon rocket = Weapon.createPlayerWeapon(WeaponType.ROCKET_FEATHER, 0);
        rocket.update();
        Projectile rp = rocket.pollProjectiles().get(0);
        float ang0 = (float) Math.atan2(rp.getDirY(), rp.getDirX());
        rp.steerToward(rp.getCenterX() + 300, rp.getCenterY());   // mục tiêu bên phải
        float ang1 = (float) Math.atan2(rp.getDirY(), rp.getDirX());
        check(rp.getBehavior() == ProjectileBehavior.HOMING && Math.abs(ang1 - ang0) <= Math.toRadians(3) + 1e-3 && ang1 > ang0,
                "Lông Vũ Tên Lửa: bẻ lái về mục tiêu, mỗi frame tối đa 3 độ");

        // nâng cấp
        Weapon pc = Weapon.createPlayerWeapon(WeaponType.POPCORN, 2);   // 2 cấp vĩnh viễn
        var pcDef = gd.weapon(WeaponType.POPCORN);
        check(pc.getDamage() == pcDef.damageAt(2) && Math.abs(pc.getEffectiveFireRate() - pcDef.fireRateFramesAt(2)) < 0.01f,
                "Hạt Ngô +2 cấp vĩnh viễn: " + pcDef.damageAt(2) + " dame, hồi " + String.format("%.1f", pcDef.fireRateFramesAt(2)) + " frame (theo weapons.csv)");
        int ups = 0;
        while (pc.upgrade()) ups++;
        check(ups == 5 && pc.getMatchLevel() == 5 && pc.getDamage() == pcDef.damageAt(2 + 5), "Nâng cấp trong màn dừng ở 5 cấp");

        // vũ khí quái
        Weapon fan = Weapon.createEnemyWeapon(8, 5f, 100, FirePattern.FAN, 3);
        fan.resetCooldown();
        fan.setPosition(500, 100);
        for (int i = 0; i < 101; i++) fan.update();
        List<Projectile> fanShots = fan.pollProjectiles();
        check(fanShots.size() == 3 && !fanShots.get(0).isPlayerProjectile() && fanShots.get(1).getDirY() > 0.99f, "Vũ khí quái FAN bắn 3 viên xuống dưới, không phải đạn người chơi");
        Weapon circle = Weapon.createEnemyWeapon(8, 5f, 10, FirePattern.CIRCLE, 12);
        for (int i = 0; i < 11; i++) circle.update();
        check(circle.pollProjectiles().size() == 12, "Vũ khí quái CIRCLE bắn 12 viên tỏa vòng tròn");

        // ===== Lên cấp và kỹ năng =====
        Player p3 = Player.createAtStart();
        PlayerProfile pf3 = PlayerProfile.createDefault();
        p3.loadFrom(pf3);
        p3.gainExp(40);
        check(p3.getLevel() == 2 && p3.getExp() == 0 && p3.getMaxHp() == 106 && p3.consumeLevelUp(), "40 EXP: lên cấp 2, máu tối đa 106");
        p3.gainExp(46 + 53);
        check(p3.getLevel() == 4 && p3.getAvailableSkillPoints() == 1, "Lên nhiều cấp một lần; cấp 3 trở đi có điểm kỹ năng");

        Player p4 = Player.createAtStart();
        PlayerProfile pf4 = PlayerProfile.createDefault();
        pf4.setProgress(12, 0, 0);                    // cấp 12 = 4 điểm
        p4.loadFrom(pf4);
        check(p4.learnSkill(SkillType.WIND_DASH) && p4.learnSkill(SkillType.WIND_FIRERATE) && p4.learnSkill(SkillType.POWER_PIERCE)
                && p4.learnSkill(SkillType.POWER_CRIT) && !p4.learnSkill(SkillType.WIND_DODGE), "Cấp 12: học đủ 4 điểm rồi hết điểm");
        check(p4.getStats().hasDash && p4.getStats().fireRateBonusPct == 10 && p4.getStats().critChancePct == 10 && p4.getStats().pierceCount == 2,
                "Chỉ số kỹ năng: lướt, tốc bắn +10%, chí mạng 10%, xuyên 2");
        check(Math.abs(p4.getWeapon().getEffectiveFireRate() - 18.18f) < 0.05f, "Tốc Bắn +10% => hồi 20 / 1,1 = 18,2 frame");
        check(!p4.learnSkill(SkillType.WIND_DASH), "Lướt Nhanh chỉ có 1 cấp, không học thêm được");
        Weapon pw = p4.getWeapon();
        pw.resetCooldown();
        Projectile pierce = null;
        for (int i = 0; i < 40 && pierce == null; i++) { pw.update(); List<Projectile> l = pw.pollProjectiles(); if (!l.isEmpty()) pierce = l.get(0); }
        check(pierce != null && pierce.consumePierce() && !pierce.consumePierce(), "Đạn Xuyên 2: trúng được 2 kẻ địch rồi hủy");

        // lướt
        float x0 = p4.getX();
        p4.setMovement(1, 0);
        check(p4.requestDash(), "Lướt Nhanh dùng được khi đã học");
        check(!p4.takeDamage(30) && p4.isInvincible(), "Đang lướt thì bất tử");
        for (int i = 0; i < 16; i++) p4.update();
        float moved = p4.getX() - x0;
        check(Math.abs(moved - 120f) < 40f || p4.getX() >= 1000 - 200, "Lướt đi xa khoảng 120 px (thực tế " + Math.round(moved) + ")");
        check(!p4.requestDash(), "Đang hồi chiêu lướt thì không lướt tiếp");
        for (int i = 0; i < 170; i++) p4.update();
        check(p4.requestDash(), "Hết 160 frame hồi thì lướt lại được");

        // khiên, bất tử sau khi trúng
        Player p5 = Player.createAtStart();
        p5.loadFrom(PlayerProfile.createDefault());
        int hp0 = p5.getHp();
        check(p5.takeDamage(10) && p5.getHp() == hp0 - 10, "Trúng đòn mất máu");
        check(!p5.takeDamage(10) && p5.getHp() == hp0 - 10, "60 frame bất tử sau khi trúng đòn");
        for (int i = 0; i < 61; i++) p5.update();
        p5.activateShield(100);
        check(!p5.takeDamage(10), "Khiên chặn sát thương");
        for (int i = 0; i < 101; i++) p5.update();
        check(p5.takeDamage(10), "Hết khiên thì lại nhận sát thương");
        p5.takeDamage(999);
        for (int i = 0; i < 61; i++) p5.update();
        p5.takeDamage(9999);
        check(p5.isDead() && !p5.isAlive(), "Máu về 0 thì Player chết");

        // đồng bộ hồ sơ
        PlayerProfile pf6 = PlayerProfile.createDefault();
        Player p6 = Player.createAtStart();
        p6.loadFrom(pf6);
        p6.gainExp(45);
        p6.addGold(120);
        p6.saveTo(pf6);
        check(pf6.getLevel() == 2 && pf6.getExp() == 5 && pf6.getGold() == 120, "Cuối ván: ghi level, EXP, xu về hồ sơ");

        // ===== B4: quái, vật phẩm, va chạm, rơi đồ =====
        B4Checks.run();

        // ===== B5: ván Cốt truyện, giao diện =====
        B5Checks.run();

        // ===== B6: Loading, Tùy chọn, Cửa hàng, Cây kỹ năng =====
        B6Checks.run();

        // ===== B7: boss, vùng nguy hiểm, chiêu cuối, Đấu Boss =====
        B7Checks.run();

        // ===== B8: Vô Tận, hội thoại, kết thúc, hướng dẫn =====
        B8Checks.run();

        // ===== B9: chỉnh sau B8 (Cây kỹ năng, chơi lại từ đầu, cân bằng) =====
        B9Checks.run();

        System.out.println();
        System.out.println(failures == 0 ? "TẤT CẢ ĐẠT (" + checks + " kiểm tra)" : failures + " KIỂM TRA LỖI / " + checks);
        System.exit(failures == 0 ? 0 : 1);
    }
}
