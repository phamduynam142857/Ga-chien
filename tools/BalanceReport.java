package tools;

import animation.SpriteCatalog;
import gameobject.Player;
import gameobject.data.GameData;
import gameobject.data.WeaponDef;
import gameobject.enemy.Enemy;
import gameobject.manager.BossEncounter;
import gameobject.manager.EndlessRunner;
import gameobject.manager.GameSession;
import gameobject.manager.RunnerState;
import gameobject.manager.SessionConfig;
import gameobject.profile.PlayerProfile;
import gameobject.type.EventType;
import gameobject.type.WeaponType;
import java.util.ArrayList;
import java.util.Random;

/**
 * Báo cáo cân bằng (không mở cửa sổ): chạy "bot hạ quái hoàn hảo" qua từng màn Cốt truyện và hai vòng Vô Tận để đo
 * xu, EXP, thời gian chơi lý tưởng; rồi so với giá vũ khí và chi phí nâng cấp trong shop. Chạy: java -cp out tools.BalanceReport
 * Số đo là CẬN TRÊN (bot không bao giờ trượt, không né đạn): người chơi thật nhận ít hơn và mất nhiều thời gian hơn.
 */
public final class BalanceReport {

    private BalanceReport() { }

    private record Run(int frames, int gold, int exp, int kills, int score) { }

    private static Run play(GameSession s, int maxFrames, int stopCycle) {
        Player p = s.getPlayer();
        p.setWeapon(null);
        int f = 0;
        for (; f < maxFrames; f++) {
            p.activateShield(100000);
            s.attractAllCoins();
            if (s.getRunner() != null && s.getRunner().isWon()) break;
            if (s.getRunner() instanceof EndlessRunner er && er.getCycle() >= stopCycle) break;
            RunnerState st = s.getRunner().getState();
            BossEncounter enc = s.getEncounter();
            for (Enemy e : new ArrayList<>(s.getEnemies())) {
                if (!e.isAlive() || !e.isVisible()) continue;
                boolean member = enc != null && enc.contains(e) && st == RunnerState.BOSS_FIGHT;
                if (member) { if (f % 6 == 0) e.takeDamage(Math.max(1, e.getMaxHp() / 80)); }     // đánh boss mất khoảng 8 giây
                else { e.takeDamage(99999); if (e.claimReward()) s.getEvents().publish(EventType.ENEMY_KILLED, e, 0); }
            }
            s.update();
        }
        return new Run(f, s.getGoldGained(), s.getExpGained(), s.getKillCount(), p.getScore());
    }

    public static void main(String[] args) {
        System.setProperty("java.awt.headless", "true");
        GameData gd = GameData.get();
        gd.load();
        SpriteCatalog.loadAll();

        System.out.println("# Báo cáo cân bằng\n");
        System.out.println("## Vũ khí (cấp nâng cấp 0 và 10)\n");
        System.out.println("| Vũ khí | Giá | Sát thương/s cấp 0 | cấp 5 | cấp 10 | Tổng xu nâng cấp 0→10 | Xu cho 1 điểm DPS (cấp 0) |");
        System.out.println("|---|---:|---:|---:|---:|---:|---:|");
        for (WeaponType t : WeaponType.values()) {
            WeaponDef d = gd.weapon(t);
            if (d.price() <= 0 && t != WeaponType.POPCORN) continue;
            double dps0 = d.damageAt(0) * d.shotsPerSecondAt(0), dps5 = d.damageAt(5) * d.shotsPerSecondAt(5), dps10 = d.damageAt(10) * d.shotsPerSecondAt(10);
            int upg = 0;
            for (int l = 0; l < 10; l++) upg += d.upgradeCostBase() * (l + 1);
            System.out.printf("| %s | %d | %.0f | %.0f | %.0f | %d | %s |%n", d.nameVi(), d.price(), dps0, dps5, dps10, upg, d.price() > 0 ? String.format("%.1f", d.price() / dps0) : "-");
        }

        System.out.println("\n## Bot hoàn hảo qua từng màn Cốt truyện (lần đầu thắng, độ khó Thường)\n");
        System.out.println("| Màn | Thời gian | Xu | EXP | Quái hạ | Điểm |");
        System.out.println("|---|---:|---:|---:|---:|---:|");
        int totalGold = 0;
        for (int stage = 1; stage <= gd.stages().size(); stage++) {
            PlayerProfile pf = PlayerProfile.createDefault();
            GameSession s = new GameSession(SessionConfig.story(pf, stage), new Random(11));
            Run r = play(s, 60000, 99);
            totalGold += r.gold();
            System.out.printf("| %d %s | %ds | %d | %d | %d | %d |%n", stage, gd.stage(stage).nameVi(), r.frames() / 80, r.gold(), r.exp(), r.kills(), r.score());
        }
        System.out.println("\nTổng xu qua 5 màn lần đầu: **" + totalGold + "**. Mua đủ ba vũ khí cần 3300 xu; nâng cấp Hạt Ngô 0→10 cần "
                + upgradeTotal(gd.weapon(WeaponType.POPCORN)) + " xu.\n");

        System.out.println("## Vô Tận (bot hoàn hảo, hai vòng)\n");
        System.out.println("| Vòng | Thời gian | Xu | EXP | Quái hạ |");
        System.out.println("|---|---:|---:|---:|---:|");
        PlayerProfile pf = PlayerProfile.createDefault();
        GameSession s = new GameSession(SessionConfig.endless(pf), new Random(5));
        int prevFrames = 0, prevGold = 0, prevExp = 0, prevKills = 0;
        for (int cycle = 2; cycle <= 3; cycle++) {
            Run r = play(s, 200000, cycle);
            System.out.printf("| %d | %ds | %d | %d | %d |%n", cycle - 1, (r.frames() - prevFrames) / 80 + prevFrames / 80 * 0, r.gold() - prevGold, r.exp() - prevExp, r.kills() - prevKills);
            prevFrames = 0; prevGold = r.gold(); prevExp = r.exp(); prevKills = r.kills();
        }
        System.out.println("\nHệ số theo vòng: máu +" + pct(gd.rules().endlessHpPerCycle()) + ", sát thương +" + pct(gd.rules().endlessDamagePerCycle())
                + ", tốc độ +" + pct(gd.rules().endlessSpeedPerCycle()) + " (tối đa x" + gd.rules().endlessSpeedCap() + "), thưởng +" + pct(gd.rules().endlessRewardPerCycle()) + ".");
    }

    private static int upgradeTotal(WeaponDef d) {
        int upg = 0;
        for (int l = 0; l < 10; l++) upg += d.upgradeCostBase() * (l + 1);
        return upg;
    }

    private static String pct(float v) { return Math.round(v * 100) + "%"; }
}
