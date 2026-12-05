package gameobject.profile;

import gameobject.type.Difficulty;
import java.util.Properties;

/** Tùy chọn của người chơi: độ khó (chọn tự do, không khóa) và âm lượng (0..100). */
public class Settings implements Saveable {

    private Difficulty difficulty = Difficulty.NORMAL;
    private int musicVolume = 70;
    private int sfxVolume = 80;

    public Difficulty getDifficulty() { return difficulty; }
    public void setDifficulty(Difficulty d) { this.difficulty = d; }

    public int getMusicVolume() { return musicVolume; }
    public void setMusicVolume(int v) { this.musicVolume = clamp(v); }

    public int getSfxVolume() { return sfxVolume; }
    public void setSfxVolume(int v) { this.sfxVolume = clamp(v); }

    private static int clamp(int v) { return Math.max(0, Math.min(100, v)); }

    @Override
    public void toProperties(Properties p, String prefix) {
        p.setProperty(prefix + "difficulty", difficulty.name());
        p.setProperty(prefix + "music", String.valueOf(musicVolume));
        p.setProperty(prefix + "sfx", String.valueOf(sfxVolume));
    }

    @Override
    public void fromProperties(Properties p, String prefix) {
        difficulty = Util.enumOf(p, prefix + "difficulty", Difficulty.class, Difficulty.NORMAL);
        musicVolume = clamp(Util.intOf(p, prefix + "music", 70));
        sfxVolume = clamp(Util.intOf(p, prefix + "sfx", 80));
    }
}
