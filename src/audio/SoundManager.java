package audio;

import java.io.File;
import java.util.EnumMap;
import java.util.Map;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.swing.AbstractButton;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.JTextComponent;

/**
 * Pengelola audio sederhana berbasis javax.sound.sampled (tanpa library tambahan).
 *
 * Semua klip dimuat sekali saat pertama kali dipakai. Bila file audio tidak
 * ditemukan, formatnya tidak didukung, atau tidak ada perangkat audio, game
 * tetap berjalan tanpa suara (semua method menjadi no-op).
 */
public final class SoundManager {
    private static final SoundManager INSTANCE = new SoundManager();
    private static final long STEP_MIN_INTERVAL_NANOS = 70_000_000L;
    private static final long TYPING_MIN_INTERVAL_NANOS = 40_000_000L;

    private final Map<Sound, Clip> clips = new EnumMap<>(Sound.class);
    private Clip musicClip;
    private long lastStepNanos;
    private long lastTypingNanos;
    private boolean nextStepIsSecond;

    private SoundManager() {
        for (Sound sound : Sound.values()) {
            Clip clip = load(sound);
            if (clip != null) {
                clips.put(sound, clip);
            }
        }
    }

    public static SoundManager getInstance() {
        return INSTANCE;
    }

    /** Pasang bunyi klik pada sebuah tombol (termasuk saat diaktifkan lewat keyboard). */
    public void attachClick(AbstractButton button) {
        if (button != null) {
            button.addActionListener(e -> play(Sound.CLICK));
        }
    }

    /** Pasang bunyi ketik dan hapus pada sebuah field teks. */
    public void attachTyping(JTextComponent field) {
        if (field == null) {
            return;
        }
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                playTyping(Sound.TYPE);
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                playTyping(Sound.ERASE);
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                // perubahan atribut dokumen, bukan isi teks
            }
        });
    }

    /** Bunyi ketik/hapus dengan jeda minimum agar tahan-tombol tidak terlalu rapat. */
    private void playTyping(Sound sound) {
        long now = System.nanoTime();
        if (now - lastTypingNanos < TYPING_MIN_INTERVAL_NANOS) {
            return;
        }
        lastTypingNanos = now;
        play(sound);
    }

    /** Putar efek suara sekali. Menghentikan klip yang sama yang masih berbunyi. */
    public void play(Sound sound) {
        if (sound == null || sound.isMusic()) {
            return;
        }
        Clip clip = clips.get(sound);
        if (clip == null) {
            return;
        }
        synchronized (clip) {
            clip.stop();
            clip.setFramePosition(0);
            clip.start();
        }
    }

    /** Putar suara langkah bergantian, dengan jeda minimum agar tidak terlalu rapat. */
    public void playStep() {
        long now = System.nanoTime();
        if (now - lastStepNanos < STEP_MIN_INTERVAL_NANOS) {
            return;
        }
        lastStepNanos = now;
        nextStepIsSecond = !nextStepIsSecond;
        play(nextStepIsSecond ? Sound.STEP_2 : Sound.STEP_1);
    }

    /** Mulai musik latar dan ulang terus-menerus sampai {@link #stopMusic()} dipanggil. */
    public void playMusic(Sound sound) {
        if (sound == null || !sound.isMusic()) {
            return;
        }
        stopMusic();
        Clip clip = clips.get(sound);
        if (clip == null) {
            return;
        }
        musicClip = clip;
        clip.setFramePosition(0);
        clip.loop(Clip.LOOP_CONTINUOUSLY);
    }

    public void stopMusic() {
        if (musicClip == null) {
            return;
        }
        musicClip.stop();
        musicClip.setFramePosition(0);
        musicClip = null;
    }

    /** Hentikan musik latar dan fanfare kemenangan tanpa memotong efek suara pendek lain. */
    public void stopMusicAndVictory() {
        stopMusic();
        Clip victory = clips.get(Sound.VICTORY);
        if (victory != null) {
            synchronized (victory) {
                victory.stop();
                victory.setFramePosition(0);
            }
        }
    }

    /** Hentikan musik dan semua efek suara yang sedang berbunyi. */
    public void stopAll() {
        stopMusic();
        for (Clip clip : clips.values()) {
            synchronized (clip) {
                clip.stop();
                clip.setFramePosition(0);
            }
        }
    }

    private static Clip load(Sound sound) {
        File file = new File(sound.getPath());
        if (!file.isFile()) {
            System.err.println("[audio] File tidak ditemukan: " + file.getAbsolutePath());
            return null;
        }
        try (AudioInputStream in = AudioSystem.getAudioInputStream(file)) {
            Clip clip = AudioSystem.getClip();
            clip.open(in);
            applyGain(clip, sound.getGainDb());
            return clip;
        } catch (Exception ex) {
            System.err.println("[audio] Gagal memuat " + sound.getPath() + ": " + ex.getMessage());
            return null;
        }
    }

    private static void applyGain(Clip clip, float gainDb) {
        if (!clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            return;
        }
        FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
        gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), gainDb)));
    }
}
