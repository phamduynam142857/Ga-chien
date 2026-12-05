package gameobject.manager;

import animation.GameConfig;
import gameobject.Player;
import gameobject.data.GameData;
import gameobject.data.StageEffectDef;
import gameobject.hazard.Hazard;
import gameobject.hazard.LightningStrike;
import gameobject.hazard.SlowZone;
import gameobject.hazard.WindZone;
import java.util.List;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Sinh hiệu ứng riêng của màn trong lúc đánh quái thường (stage_effects.csv): vùng làm chậm (màn 2), sét và gió (màn 4).
 * Chỉ sinh khi StageRunner bật (wave đang đánh), không sinh lúc đánh boss. Số lượng cùng lúc không vượt max_concurrent.
 */
public class StageEffectSpawner {

    private static final Pattern NUMBER = Pattern.compile("-?\\d+(\\.\\d+)?");

    private final List<StageEffectDef> defs;
    private final int[] timers;
    private final Random random;

    public StageEffectSpawner(int stageId) { this(stageId, new Random()); }

    public StageEffectSpawner(int stageId, Random random) {
        this.defs = GameData.get().stageEffects(stageId);
        this.timers = new int[defs.size()];
        this.random = random;
        for (int i = 0; i < timers.length; i++) timers[i] = Math.max(60, defs.get(i).spawnIntervalFrames() / 2);
    }

    public boolean isEmpty() { return defs.isEmpty(); }

    public void update(GameSession s) {
        for (int i = 0; i < defs.size(); i++) {
            if (--timers[i] > 0) continue;
            StageEffectDef d = defs.get(i);
            timers[i] = Math.max(1, d.spawnIntervalFrames());
            if (count(s, d.effect()) >= d.maxConcurrent()) continue;
            spawn(s, d);
        }
    }

    private static int count(GameSession s, String effect) {
        int n = 0;
        for (Hazard h : s.getHazards()) {
            if (h.isDone()) continue;
            if (effect.equals("SLOW_ZONE") && h instanceof SlowZone) n++;
            else if (effect.equals("LIGHTNING_STRIKE") && h instanceof LightningStrike) n++;
            else if (effect.equals("WIND_ZONE") && h instanceof WindZone) n++;
        }
        return n;
    }

    private void spawn(GameSession s, StageEffectDef d) {
        Player p = s.getPlayer();
        float strength = number(d.strength(), 0f);
        switch (d.effect()) {
            case "SLOW_ZONE" -> {
                for (int attempt = 0; attempt < 24; attempt++) {
                    float x = 30 + random.nextInt(GameConfig.SCREEN_WIDTH - 60 - d.sizeW());
                    float y = 150 + random.nextInt(GameConfig.SCREEN_HEIGHT - 210 - d.sizeH());
                    float cx = x + d.sizeW() / 2f, cy = y + d.sizeH() / 2f;
                    if (dist(cx, cy, p.getCenterX(), p.getCenterY()) < 150) continue;
                    if (tooCloseToOtherZone(s, cx, cy)) continue;
                    s.spawnHazard(new SlowZone(x, y, d.sizeW(), d.sizeH(), strength > 0 ? strength : 0.6f, d.telegraphFrames(), d.durationFrames()));
                    return;
                }
            }
            case "LIGHTNING_STRIKE" -> {
                float x = Math.max(40, Math.min(GameConfig.SCREEN_WIDTH - 40, p.getCenterX() + random.nextInt(401) - 200));
                s.spawnHazard(new LightningStrike(x, Math.round(strength > 0 ? strength : 15f), d.telegraphFrames(), d.durationFrames()));
            }
            case "WIND_ZONE" -> {
                float y = 160 + random.nextInt(GameConfig.SCREEN_HEIGHT - 160 - WindZone.BAND - 20);
                s.spawnHazard(new WindZone(true, y, random.nextBoolean() ? 1 : -1, strength > 0 ? strength : 2.5f, d.telegraphFrames(), d.durationFrames()));
            }
            default -> { }
        }
    }

    private static boolean tooCloseToOtherZone(GameSession s, float cx, float cy) {
        for (Hazard h : s.getHazards()) {
            if (h instanceof SlowZone && !h.isDone() && dist(cx, cy, h.getCenterX(), h.getCenterY()) < 200) return true;
        }
        return false;
    }

    private static float dist(float ax, float ay, float bx, float by) {
        float dx = ax - bx, dy = ay - by;
        return (float) Math.sqrt(dx * dx + dy * dy);
    }

    /** Số đầu tiên trong chuỗi ("player_speed_x0.6" -> 0,6; "damage=15" -> 15; "push_2.5px_per_frame" -> 2,5). */
    public static float number(String text, float fallback) {
        if (text == null) return fallback;
        Matcher m = NUMBER.matcher(text);
        return m.find() ? Float.parseFloat(m.group()) : fallback;
    }
}
