package animation;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;

/**
 * ÂM THANH (Singleton): nạp res/data/audio.csv, phát hiệu ứng và nhạc nền. Giao diện và các màn chỉ gọi
 * play(id) / playMusic(id); phần còn lại nằm ở đây.
 *
 * Cách làm: một luồng trộn riêng cộng dồn mọi âm đang phát vào MỘT SourceDataLine nên không vướng giới hạn số line
 * của hệ điều hành, nhạc lặp liền mạch và đổi nhạc có chuyển dần (fade). File WAV phải là PCM 16-bit, mono, 22050 Hz
 * (tools/make_sounds.py tạo đúng định dạng này).
 *
 * Không có thiết bị âm thanh hoặc chạy với -Dgachien.audio=off: game vẫn chạy bình thường, mọi lệnh play chỉ được đếm
 * (getPlayCount) để kiểm thử. Thiếu file: ghi cảnh báo, âm đó bỏ qua, game không lỗi.
 */
public final class AudioManager {

    public static final int RATE = 22050;
    private static final int CHUNK = 512;                       // khung mỗi lần trộn (~23 ms)
    private static final int MAX_SFX_VOICES = 24;
    private static final int MIN_GAP_FRAMES = 2;                // cùng một hiệu ứng không phát dày hơn 2 frame
    private static final float MUSIC_BASE = 0.55f;
    private static final float FADE_SECONDS = 0.6f;

    private static final AudioManager INSTANCE = new AudioManager();

    public static AudioManager get() { return INSTANCE; }

    private static final class Sound {
        final short[] pcm;
        final float gain;
        final boolean music;
        Sound(short[] pcm, float gain, boolean music) { this.pcm = pcm; this.gain = gain; this.music = music; }
    }

    private static final class Voice {
        final Sound sound;
        final boolean loop;
        int pos;
        float fade;                                             // 0..1 hiện tại
        float fadeTarget;
        Voice(Sound s, boolean loop, float fade, float target) { this.sound = s; this.loop = loop; this.fade = fade; this.fadeTarget = target; }
    }

    private final Object lock = new Object();
    private final Map<String, Sound> sounds = new HashMap<>();
    private final List<Voice> voices = new ArrayList<>();
    private final Map<String, Integer> playCounts = new HashMap<>();
    private final Map<String, Integer> lastFrame = new HashMap<>();
    private final List<String> warnings = new ArrayList<>();
    private Voice musicVoice;
    private String currentMusic;
    private int musicVolume = 70, sfxVolume = 80;
    private boolean ducked;
    private int frame;
    private volatile boolean running;
    private boolean available;
    private SourceDataLine line;
    private Thread mixer;

    private AudioManager() { }

    // ===== NẠP =====

    /** Đọc audio.csv và nạp mọi file WAV. Trả số âm nạp được; lỗi từng file nằm trong getWarnings(). */
    public int load() {
        synchronized (lock) {
            sounds.clear();
            voices.clear();
            musicVoice = null;
            currentMusic = null;
            warnings.clear();
        }
        int ok = 0;
        try {
            for (Map<String, String> row : DataLoader.readCsv(GameConfig.DATA_DIR + "/audio.csv")) {
                String id = row.get("id"), file = row.get("file");
                if (id == null || id.isBlank() || file == null || file.isBlank()) continue;
                boolean music = "MUSIC".equalsIgnoreCase(row.getOrDefault("category", "SFX"));
                float gain = 1f;
                try { gain = Float.parseFloat(row.getOrDefault("gain", "1").replace(',', '.')); } catch (NumberFormatException e) { warn("audio.csv: gain sai ở '" + id + "', dùng 1"); }
                try {
                    short[] pcm = readWav("audio/" + file);
                    synchronized (lock) { sounds.put(id, new Sound(pcm, gain, music)); }
                    ok++;
                } catch (IOException | RuntimeException e) {
                    warn("Không nạp được âm '" + id + "' (" + file + "): " + e.getMessage());
                }
            }
        } catch (IOException e) {
            warn("Không đọc được audio.csv, game chạy không có âm thanh: " + e.getMessage());
        }
        openLine();
        return ok;
    }

    private void warn(String msg) {
        warnings.add(msg);
        System.err.println("[AudioManager] " + msg);
    }

    private static short[] readWav(String relativePath) throws IOException {
        try (InputStream raw = DataLoader.open(relativePath);
             AudioInputStream in = AudioSystem.getAudioInputStream(new BufferedInputStream(raw))) {
            AudioFormat f = in.getFormat();
            if (f.getEncoding() != AudioFormat.Encoding.PCM_SIGNED || f.getSampleSizeInBits() != 16 || f.getChannels() != 1 || Math.round(f.getSampleRate()) != RATE) {
                throw new IOException("cần WAV PCM 16-bit mono 22050 Hz, file này là " + f);
            }
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) bos.write(buf, 0, n);
            byte[] b = bos.toByteArray();
            short[] pcm = new short[b.length / 2];
            for (int i = 0; i < pcm.length; i++) {
                int lo = b[2 * i] & 0xFF, hi = b[2 * i + 1];
                pcm[i] = (short) (f.isBigEndian() ? (lo << 8) | (hi & 0xFF) : (hi << 8) | lo);
            }
            return pcm;
        } catch (javax.sound.sampled.UnsupportedAudioFileException e) {
            throw new IOException("không phải file WAV hợp lệ: " + e.getMessage());
        }
    }

    private void openLine() {
        closeLine();
        if ("off".equalsIgnoreCase(System.getProperty("gachien.audio", "on"))) return;
        try {
            AudioFormat fmt = new AudioFormat(RATE, 16, 1, true, false);
            SourceDataLine l = AudioSystem.getSourceDataLine(fmt);
            l.open(fmt, CHUNK * 2 * 6);
            l.start();
            line = l;
            available = true;
            running = true;
            mixer = new Thread(this::mixLoop, "audio-mixer");
            mixer.setDaemon(true);
            mixer.start();
        } catch (LineUnavailableException | IllegalArgumentException | SecurityException e) {
            available = false;
            System.err.println("[AudioManager] Không có thiết bị âm thanh, chạy im lặng: " + e.getMessage());
        }
    }

    private void closeLine() {
        running = false;
        if (mixer != null) {
            try { mixer.join(300); } catch (InterruptedException ignored) { Thread.currentThread().interrupt(); }
            mixer = null;
        }
        if (line != null) { line.close(); line = null; }
        available = false;
    }

    /** Tắt luồng âm thanh khi thoát game. */
    public void shutdown() { closeLine(); }

    // ===== PHÁT =====

    /** Gọi mỗi frame (GameManager): đếm frame để giới hạn tần suất phát cùng một hiệu ứng. */
    public void tick() { frame++; }

    public boolean has(String id) {
        synchronized (lock) { return sounds.containsKey(id); }
    }

    /** Phát một hiệu ứng. Id không có hoặc bị giới hạn tần suất thì bỏ qua (không lỗi). */
    public void play(String id) {
        Sound s;
        synchronized (lock) { s = sounds.get(id); }
        if (s == null) return;
        Integer last = lastFrame.get(id);
        if (last != null && frame - last < MIN_GAP_FRAMES) return;
        lastFrame.put(id, frame);
        playCounts.merge(id, 1, Integer::sum);
        if (!available) return;
        synchronized (lock) {
            int count = 0;
            for (Voice v : voices) if (!v.sound.music) count++;
            if (count >= MAX_SFX_VOICES) {
                for (int i = 0; i < voices.size(); i++) if (!voices.get(i).sound.music) { voices.remove(i); break; }
            }
            voices.add(new Voice(s, false, 1f, 1f));
        }
    }

    /** Phát nhạc nền (lặp). Cùng bài đang phát thì giữ nguyên; null hoặc không có thì dừng nhạc. */
    public void playMusic(String id) {
        if (id == null) { stopMusic(); return; }
        if (id.equals(currentMusic)) return;
        Sound s;
        synchronized (lock) { s = sounds.get(id); }
        if (s == null) { stopMusic(); return; }
        currentMusic = id;
        playCounts.merge(id, 1, Integer::sum);
        synchronized (lock) {
            if (musicVoice != null) musicVoice.fadeTarget = 0f;
            musicVoice = new Voice(s, true, 0f, 1f);
            if (available) voices.add(musicVoice);
        }
    }

    public void stopMusic() {
        currentMusic = null;
        synchronized (lock) {
            if (musicVoice != null) musicVoice.fadeTarget = 0f;
            musicVoice = null;
        }
    }

    /** Giảm nhỏ nhạc nền khi Tạm dừng. */
    public void setDucked(boolean d) { this.ducked = d; }

    public void setVolumes(int music, int sfx) {
        this.musicVolume = Math.max(0, Math.min(100, music));
        this.sfxVolume = Math.max(0, Math.min(100, sfx));
    }

    // ===== TRỘN =====

    private void mixLoop() {
        float[] acc = new float[CHUNK];
        byte[] out = new byte[CHUNK * 2];
        while (running) {
            mixChunk(acc);
            for (int i = 0; i < CHUNK; i++) {
                int s = Math.round(Math.max(-32768f, Math.min(32767f, acc[i])));
                out[2 * i] = (byte) s;
                out[2 * i + 1] = (byte) (s >> 8);
            }
            SourceDataLine l = line;
            if (l == null) break;
            l.write(out, 0, out.length);                       // chặn tới khi bộ đệm có chỗ: tự điều nhịp luồng
        }
    }

    /** Cộng mọi âm đang phát vào acc (CHUNK mẫu), cập nhật vị trí, fade và âm lượng. */
    private void mixChunk(float[] acc) {
        float fadeStep = CHUNK / (FADE_SECONDS * RATE);
        java.util.Arrays.fill(acc, 0f);
        synchronized (lock) {
            float sfxG = sq(sfxVolume / 100f);
            float musG = sq(musicVolume / 100f) * MUSIC_BASE * (ducked ? 0.35f : 1f);
            for (int vi = voices.size() - 1; vi >= 0; vi--) {
                Voice v = voices.get(vi);
                if (v.fade < v.fadeTarget) v.fade = Math.min(v.fadeTarget, v.fade + fadeStep);
                else if (v.fade > v.fadeTarget) v.fade = Math.max(v.fadeTarget, v.fade - fadeStep);
                float g = v.sound.gain * (v.sound.music ? musG : sfxG) * (v.sound.music ? v.fade : 1f);
                short[] pcm = v.sound.pcm;
                boolean done = false;
                for (int i = 0; i < CHUNK; i++) {
                    if (v.pos >= pcm.length) {
                        if (v.loop && pcm.length > 0) v.pos = 0; else { done = true; break; }
                    }
                    acc[i] += pcm[v.pos++] * g;
                }
                if (done || (v.fade <= 0f && v.fadeTarget <= 0f)) voices.remove(vi);
            }
        }
    }

    /**
     * Chỉ dùng kiểm thử: chế độ "ảo" không cần thiết bị âm thanh, vẫn giữ danh sách âm để mixForTest() trộn ra mẫu thật.
     * Tắt chế độ này thì xóa mọi âm đang phát.
     */
    public void setVirtual(boolean on) {
        synchronized (lock) {
            voices.clear();
            musicVoice = null;
            currentMusic = null;
            available = on || line != null;
        }
    }

    /** Chỉ dùng kiểm thử: trộn số khung chunks và trả các mẫu 16-bit (đã kẹp). */
    public short[] mixForTest(int chunks) {
        float[] acc = new float[CHUNK];
        short[] out = new short[chunks * CHUNK];
        for (int c = 0; c < chunks; c++) {
            mixChunk(acc);
            for (int i = 0; i < CHUNK; i++) out[c * CHUNK + i] = (short) Math.round(Math.max(-32768f, Math.min(32767f, acc[i])));
        }
        return out;
    }

    public static int chunkSize() { return CHUNK; }

    public int voiceCount() { synchronized (lock) { return voices.size(); } }

    private static float sq(float x) { return x * x; }

    // ===== TRẠNG THÁI (kiểm thử, giao diện) =====

    public boolean isAvailable() { return available; }
    public String getCurrentMusic() { return currentMusic; }
    public int getPlayCount(String id) { return playCounts.getOrDefault(id, 0); }
    public int getMusicVolume() { return musicVolume; }
    public int getSfxVolume() { return sfxVolume; }
    public boolean isDucked() { return ducked; }
    public List<String> getWarnings() { return List.copyOf(warnings); }
    public int soundCount() { synchronized (lock) { return sounds.size(); } }

    /** Mọi id đã nạp (dùng cho kiểm thử). */
    public List<String> ids() { synchronized (lock) { return new ArrayList<>(sounds.keySet()); } }

    /** Số mẫu của một âm (0 nếu không có). */
    public int lengthOf(String id) {
        synchronized (lock) { Sound s = sounds.get(id); return s == null ? 0 : s.pcm.length; }
    }

    /** Biên độ lớn nhất (0..32768) của một âm, để kiểm tra file không im lặng. */
    public int peakOf(String id) {
        synchronized (lock) {
            Sound s = sounds.get(id);
            if (s == null) return 0;
            int peak = 0;
            for (short v : s.pcm) peak = Math.max(peak, Math.abs((int) v));
            return peak;
        }
    }

    /** Xóa bộ đếm (đầu mỗi ván kiểm thử). */
    public void resetStats() {
        playCounts.clear();
        lastFrame.clear();
    }
}
