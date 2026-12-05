package gameobject.data;

import animation.DataLoader;
import animation.GameConfig;
import animation.SpriteCatalog;
import gameobject.type.BossMode;
import gameobject.type.BossType;
import gameobject.type.EscortTiming;
import gameobject.type.Difficulty;
import gameobject.type.EnemyType;
import gameobject.type.FirePattern;
import gameobject.type.FormationType;
import gameobject.type.ItemType;
import gameobject.type.ProjectileBehavior;
import gameobject.type.SkillBranch;
import gameobject.type.SkillType;
import gameobject.type.WeaponType;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.regex.Pattern;

/** Đọc các file CSV/properties trong res/data và đổ vào GameData; kiểm tra tham chiếu chéo. */
final class GameDataLoader {

    private static final Pattern COMPOSITION = Pattern.compile("^\\d+[GVQRU](\\+\\d+[GVQRU])*$");
    private static final String DIR = GameConfig.DATA_DIR + "/";

    private GameDataLoader() { }

    // ===== NẠP =====

    static void loadAll(GameData d) {
        d.weapons.clear(); d.enemies.clear(); d.items.clear(); d.enemyDrops.clear(); d.bosses.clear();
        d.bossPhases.clear(); d.bossRewards.clear(); d.stages.clear(); d.stageEffects.clear(); d.skills.clear();
        d.levels.clear(); d.difficulties.clear(); d.endlessWaves.clear(); d.endlessDrops.clear(); d.piDialogue.clear(); d.dialogues.clear(); d.endingScript = null;

        try {
            d.rules = new GameRules(DataLoader.readProperties(DIR + "rules.properties"));
        } catch (IOException e) {
            System.err.println("[GameData] Không đọc được rules.properties, dùng giá trị mặc định: " + e.getMessage());
            d.rules = new GameRules(null);
        }

        for (Row r : rows("weapons.csv")) {
            WeaponType t = r.enumOf(WeaponType.class, "id");
            d.weapons.put(t, new WeaponDef(t, r.str("name_vi"), r.integer("damage"), r.integer("fire_rate_frames"),
                    r.number("projectile_speed"), r.bool("player_only"), r.integer("upgrade_damage"),
                    r.number("upgrade_rate_factor"), r.integer("price"), r.integer("upgrade_cost_base"),
                    r.enumOf(ProjectileBehavior.class, "behavior"), r.integer("blast_radius"),
                    r.number("homing_turn_deg"), r.str("gun_sprite"), r.str("projectile_sprite")));
        }
        for (Row r : rows("enemies.csv")) {
            EnemyType t = r.enumOf(EnemyType.class, "id");
            d.enemies.put(t, new EnemyDef(t, r.str("name_vi"), r.str("sprite"), r.integer("hp"),
                    r.integer("contact_damage"), r.integer("reward_exp"), r.integer("reward_score"),
                    r.number("speed"), r.integer("attack_cooldown_frames"), r.enumOf(FirePattern.class, "fire_pattern"),
                    r.integer("bullet_count"), r.integer("bullet_damage"), r.number("bullet_speed"),
                    r.bool("show_health_bar")));
        }
        for (Row r : rows("items.csv")) {
            ItemType t = r.enumOf(ItemType.class, "id");
            d.items.put(t, new ItemDef(t, r.str("name_vi"), r.str("sprite"), r.integer("size"),
                    r.number("fall_speed"), r.integer("value"), r.str("effect")));
        }
        for (Row r : rows("enemy_drops.csv")) {
            EnemyType e = r.enumOf(EnemyType.class, "enemy_id");
            d.enemyDrops.computeIfAbsent(e, k -> new DropTable()).add(
                    new DropEntry(r.enumOf(ItemType.class, "item_id"), r.integer("chance_pct"), r.integer("count")));
        }
        for (Row r : rows("levels.csv")) {
            d.levels.add(new LevelDef(r.integer("level"), r.integer("exp_to_next"), r.integer("max_hp"),
                    r.integer("total_skill_points")));
        }
        d.levels.sort((a, b) -> Integer.compare(a.level(), b.level()));
        for (Row r : rows("skills.csv")) {
            SkillType t = r.enumOf(SkillType.class, "id");
            d.skills.put(t, new SkillDef(t, r.enumOf(SkillBranch.class, "branch"), r.str("name_vi"),
                    r.integer("row"), r.integer("col"), r.integer("max_rank"), r.str("description_vi"),
                    parseEffects(r)));
        }
        for (Row r : rows("difficulty.csv")) {
            Difficulty t = r.enumOf(Difficulty.class, "id");
            d.difficulties.put(t, new DifficultyDef(t, r.str("name_vi"), r.number("enemy_hp_mult"),
                    r.number("enemy_damage_mult"), r.number("enemy_speed_mult"), r.number("reward_mult"),
                    r.number("telegraph_mult")));
        }
        for (Row r : rows("stages.csv")) {
            d.stages.add(new StageDef(r.integer("stage_id"), r.str("name_vi"), r.str("background"),
                    List.of(r.str("wave1"), r.str("wave2"), r.str("wave3")),
                    r.enumOf(BossType.class, "boss_id"), r.str("dialogue_file"), r.str("special"),
                    r.number("enemy_hp_mult"), r.number("enemy_damage_mult")));
        }
        for (Row r : rows("stage_effects.csv")) {
            int[] size = parseSize(r.str("size_px"));
            d.stageEffects.add(new StageEffectDef(r.integer("stage_id"), r.str("effect"), r.str("active_during"),
                    r.integer("spawn_interval_frames"), r.integer("max_concurrent"), r.integer("duration_frames"),
                    size[0], size[1], r.str("strength"), r.integer("telegraph_frames")));
        }
        for (Row r : rows("bosses.csv")) {
            BossType t = r.enumOf(BossType.class, "id");
            d.bosses.put(t, new BossDef(t, r.str("name_vi"), r.str("sprite"),
                    new int[]{r.integer("hits_easy"), r.integer("hits_normal"), r.integer("hits_hard")},
                    new int[]{r.integer("volley_easy"), r.integer("volley_normal"), r.integer("volley_hard")},
                    r.integer("bullet_damage"), r.number("bullet_speed"), r.integer("fire_cooldown_frames"),
                    r.integer("contact_damage"), r.integer("reward_exp"), r.integer("reward_score")));
        }
        for (Row r : rows("boss_phases.csv")) {
            d.bossPhases.add(new BossPhaseDef(r.enumOf(BossType.class, "boss_id"), r.str("modes").toUpperCase(),
                    r.integer("phase"), r.integer("hp_from_pct"), r.integer("hp_to_pct"),
                    splitList(r.str("patterns"), ";"), parseParams(r.str("params_easy|normal|hard"))));
        }
        for (Row r : rows("boss_rewards.csv")) {
            BossType t = r.enumOf(BossType.class, "boss_id");
            d.bossRewards.put(t, new BossRewardDef(t, r.integer("star"), r.integer("paddy"), r.integer("coin_items"),
                    r.integer("red_worm"), r.integer("straw_shield"), r.integer("bonus_gold")));
        }
        for (Row r : rows("endless_waves.csv")) {
            String boss = r.str("boss_id");
            String text = r.str("formation");
            String escort = r.str("escort");
            d.endlessWaves.add(new EndlessWaveDef(r.integer("wave"), r.str("role"), r.str("composition"),
                    formationFromText(text), text, boss.isEmpty() ? null : r.enumOf(BossType.class, "boss_id"),
                    escort.isEmpty() ? EscortTiming.NONE : r.enumOf(EscortTiming.class, "escort")));
        }
        for (Row r : rows("endless_drops.csv")) {
            String chance = r.str("drop_chance_pct");
            int pct = isInt(chance) ? Integer.parseInt(chance) : -1;
            List<Integer> waves = new ArrayList<>();
            for (String w : splitList(r.str("waves"), ";")) if (isInt(w)) waves.add(Integer.parseInt(w));
            d.endlessDrops.add(new EndlessDropRule(r.str("scenario"), waves, pct, pct < 0 ? chance : "",
                    new int[]{r.integer("w_paddy"), r.integer("w_red_worm"), r.integer("w_shield"), r.integer("w_star")},
                    r.str("guaranteed")));
        }
        loadDialogues(d);
        for (Row r : rows("pi_dialogue.csv")) {
            d.piDialogue.put(r.str("key"), r.str("text_vi"));
        }
    }

    // ===== KIỂM TRA THAM CHIẾU =====

    static List<String> validate(GameData d) {
        List<String> err = new ArrayList<>();
        // đủ định nghĩa cho mọi enum
        for (WeaponType t : WeaponType.values()) if (!d.weapons.containsKey(t)) err.add("weapons.csv thiếu " + t);
        for (EnemyType t : EnemyType.values()) if (!d.enemies.containsKey(t)) err.add("enemies.csv thiếu " + t);
        for (ItemType t : ItemType.values()) if (!d.items.containsKey(t)) err.add("items.csv thiếu " + t);
        for (SkillType t : SkillType.values()) if (!d.skills.containsKey(t)) err.add("skills.csv thiếu " + t);
        for (Difficulty t : Difficulty.values()) if (!d.difficulties.containsKey(t)) err.add("difficulty.csv thiếu " + t);
        for (BossType t : BossType.values()) {
            if (!d.bosses.containsKey(t)) err.add("bosses.csv thiếu " + t);
            if (!d.bossRewards.containsKey(t)) err.add("boss_rewards.csv thiếu " + t);
            for (BossMode m : BossMode.values()) {
                if (d.phasesFor(t, m).isEmpty()) err.add("boss_phases.csv: " + t + " không có giai đoạn nào cho " + m);
            }
        }
        // cấp độ liên tục từ 1
        for (int i = 0; i < d.levels.size(); i++) {
            if (d.levels.get(i).level() != i + 1) { err.add("levels.csv: cấp không liên tục tại dòng thứ " + (i + 1)); break; }
        }
        if (d.levels.size() < d.rules.maxPlayerLevel()) {
            err.add("levels.csv chỉ có " + d.levels.size() + " cấp, rules.properties yêu cầu " + d.rules.maxPlayerLevel());
        }
        // sprite tồn tại
        for (WeaponDef w : d.weapons.values()) { sprite(err, w.gunSprite(), "weapons.csv " + w.type()); sprite(err, w.projectileSprite(), "weapons.csv " + w.type()); }
        for (EnemyDef e : d.enemies.values()) sprite(err, e.sprite(), "enemies.csv " + e.type());
        for (ItemDef i : d.items.values()) sprite(err, i.sprite(), "items.csv " + i.type());
        for (BossDef b : d.bosses.values()) sprite(err, b.sprite(), "bosses.csv " + b.type());
        // màn chơi
        if (d.stages.size() < 5) err.add("stages.csv cần đủ 5 màn, hiện có " + d.stages.size());
        for (StageDef s : d.stages) {
            for (String w : s.waves()) if (!COMPOSITION.matcher(w).matches()) err.add("stages.csv màn " + s.stageId() + ": thành phần quái sai '" + w + "'");
            if (!d.bosses.containsKey(s.bossType())) err.add("stages.csv màn " + s.stageId() + ": boss không tồn tại");
            if (s.hpMult() <= 0 || s.damageMult() <= 0) err.add("stages.csv màn " + s.stageId() + ": enemy_hp_mult và enemy_damage_mult phải > 0");
        }
        // Vô tận
        for (int w = 1; w <= 15; w++) {
            boolean found = false;
            for (EndlessWaveDef e : d.endlessWaves) if (e.wave() == w) found = true;
            if (!found) err.add("endless_waves.csv thiếu wave " + w);
        }
        for (EndlessWaveDef e : d.endlessWaves) {
            if (!COMPOSITION.matcher(e.composition()).matches()) err.add("endless_waves.csv wave " + e.wave() + ": thành phần sai '" + e.composition() + "'");
        }
        for (EndlessDropRule r : d.endlessDrops) {
            if (Arrays.stream(r.weights()).sum() <= 0) err.add("endless_drops.csv " + r.scenario() + ": tổng trọng số bằng 0");
        }
        // hội thoại: chân dung phải có trong animations.csv; lời kết đủ ba kết thúc
        for (Map.Entry<Integer, DialogueScript> e : d.dialogues.entrySet()) checkDialogue(err, e.getValue());
        if (d.endingScript != null) {
            checkDialogue(err, d.endingScript);
            for (gameobject.type.EndingType t : gameobject.type.EndingType.values()) {
                if (!d.endingScript.has(t.name())) err.add("story_ending.txt thiếu đoạn [" + t.name() + "]");
            }
        }
        // kỹ năng không trùng ô lưới
        Map<String, SkillType> grid = new LinkedHashMap<>();
        for (SkillDef s : d.skills.values()) {
            String cell = s.row() + "," + s.col();
            if (grid.put(cell, s.type()) != null) err.add("skills.csv: hai kỹ năng cùng ô (" + cell + ")");
            if (s.maxRank() < 1) err.add("skills.csv " + s.type() + ": max_rank phải >= 1");
        }
        // boss phase: phần trăm máu hợp lệ
        for (BossPhaseDef p : d.bossPhases) {
            if (p.hpFromPct() < p.hpToPct()) err.add("boss_phases.csv " + p.bossType() + " phase " + p.phase() + ": hp_from nhỏ hơn hp_to");
        }
        return err;
    }

    private static void checkDialogue(List<String> err, DialogueScript script) {
        for (String section : script.sectionNames()) {
            for (DialogueLine l : script.section(section)) {
                if (!l.portraitId().isEmpty()) sprite(err, l.portraitId(), script.getName() + " [" + section + "]");
            }
        }
    }

    private static void sprite(List<String> err, String id, String where) {
        if (!SpriteCatalog.has(id)) err.add(where + ": sprite id '" + id + "' không có trong animations.csv");
    }

    /** Nạp story_stage1..5.txt và story_ending.txt nếu có (không có file thì màn đó không có thoại). */
    private static void loadDialogues(GameData d) {
        try {
            for (int n = 1; n <= 5; n++) {
                String file = "story_stage" + n + ".txt";
                if (DataLoader.exists(DIR + file)) d.dialogues.put(n, DialogueScript.parse(file, DataLoader.readLines(DIR + file)));
            }
            if (DataLoader.exists(DIR + "story_ending.txt")) {
                d.endingScript = DialogueScript.parse("story_ending.txt", DataLoader.readLines(DIR + "story_ending.txt"));
            }
        } catch (IOException e) {
            throw new GameDataException("Không đọc được file hội thoại: " + e.getMessage(), e);
        }
    }

    // ===== HÀM PHỤ =====

    private static List<Row> rows(String file) {
        try {
            List<Row> out = new ArrayList<>();
            for (Map<String, String> m : DataLoader.readCsv(DIR + file)) out.add(new Row(file, m));
            return out;
        } catch (IOException e) {
            throw new GameDataException("Không đọc được " + file + ": " + e.getMessage(), e);
        }
    }

    private static Map<String, float[]> parseEffects(Row r) {
        Map<String, float[]> out = new LinkedHashMap<>();
        String raw = r.str("effect_per_rank");
        for (String kv : splitList(raw, ";")) {
            int eq = kv.indexOf('=');
            if (eq < 0) throw r.error("effect_per_rank", "thiếu dấu '=' trong '" + kv + "'");
            String key = kv.substring(0, eq).trim();
            String[] vals = kv.substring(eq + 1).split("\\|");
            float[] arr = new float[vals.length];
            for (int i = 0; i < vals.length; i++) {
                try { arr[i] = Float.parseFloat(vals[i].trim()); }
                catch (NumberFormatException ex) { throw r.error("effect_per_rank", "'" + vals[i] + "' không phải số"); }
            }
            out.put(key, arr);
        }
        return out;
    }

    private static Map<String, String> parseParams(String raw) {
        Map<String, String> out = new LinkedHashMap<>();
        for (String kv : splitList(raw, ";")) {
            int eq = kv.indexOf('=');
            if (eq > 0) out.put(kv.substring(0, eq).trim(), kv.substring(eq + 1).trim());
            else out.put(kv.trim(), "");
        }
        return out;
    }

    private static List<String> splitList(String raw, String sep) {
        List<String> out = new ArrayList<>();
        if (raw == null) return out;
        for (String s : raw.split(java.util.regex.Pattern.quote(sep))) {
            String t = s.trim();
            if (!t.isEmpty()) out.add(t);
        }
        return out;
    }

    /** "120x120", "40xH", "W x 140": W và H là chiều rộng/cao màn hình. */
    private static int[] parseSize(String text) {
        String[] p = text.replace(" ", "").split("[xX]");
        if (p.length != 2) return new int[]{0, 0};
        return new int[]{dim(p[0]), dim(p[1])};
    }

    private static int dim(String s) {
        if (s.equalsIgnoreCase("W")) return GameConfig.SCREEN_WIDTH;
        if (s.equalsIgnoreCase("H")) return GameConfig.SCREEN_HEIGHT;
        return isInt(s) ? Integer.parseInt(s) : 0;
    }

    private static boolean isInt(String s) {
        if (s == null || s.isEmpty()) return false;
        for (int i = 0; i < s.length(); i++) if (!Character.isDigit(s.charAt(i))) return false;
        return true;
    }

    /** Đoán đội hình từ chữ mô tả trong endless_waves.csv; không nhận ra thì dùng hàng ngang. */
    static FormationType formationFromText(String text) {
        String t = text.toLowerCase();
        if (t.contains("chữ v ngược")) return FormationType.V_INVERTED;
        if (t.contains("chữ v")) return FormationType.V_SHAPE;
        if (t.contains("so le")) return FormationType.STAGGERED;
        if (t.contains("gọng kìm")) return FormationType.PINCER;
        if (t.contains("hai cánh")) return FormationType.TWO_WINGS;
        if (t.contains("đa tầng")) return FormationType.MULTI_ROW;
        if (t.contains("lá chắn")) return FormationType.SHIELD;
        return FormationType.ROW;
    }

    /** Một dòng CSV kèm tên file và số dòng để báo lỗi dễ hiểu. */
    private static final class Row {
        private final String file;
        private final Map<String, String> m;

        Row(String file, Map<String, String> m) { this.file = file; this.m = m; }

        GameDataException error(String col, String msg) {
            return new GameDataException(file + " dòng " + m.get(DataLoader.LINE_KEY) + ", cột '" + col + "': " + msg);
        }

        String str(String col) {
            String v = m.get(col);
            if (v == null) throw error(col, "không có cột này");
            return v;
        }

        int integer(String col) {
            try { return Integer.parseInt(str(col)); }
            catch (NumberFormatException e) { throw error(col, "'" + m.get(col) + "' không phải số nguyên"); }
        }

        float number(String col) {
            try { return Float.parseFloat(str(col)); }
            catch (NumberFormatException e) { throw error(col, "'" + m.get(col) + "' không phải số"); }
        }

        boolean bool(String col) {
            String v = str(col);
            return v.equals("1") || v.equalsIgnoreCase("true");
        }

        <E extends Enum<E>> E enumOf(Class<E> type, String col) {
            String v = str(col);
            try { return Enum.valueOf(type, v.toUpperCase()); }
            catch (IllegalArgumentException e) {
                throw error(col, "'" + v + "' không phải giá trị của " + type.getSimpleName());
            }
        }
    }
}
