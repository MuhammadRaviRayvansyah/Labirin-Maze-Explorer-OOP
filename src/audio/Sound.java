package audio;

/**
 * Daftar suara yang dipakai game.
 * path   : lokasi file relatif terhadap root proyek
 * gainDb : pengaturan volume awal dalam desibel (negatif = lebih pelan)
 * music  : true bila diputar berulang sebagai musik latar
 */
public enum Sound {
    CLICK("assets/audio/click.wav", -6f, false),
    COUNTDOWN("assets/audio/countdown.wav", -6f, false),
    COUNTDOWN_GO("assets/audio/countdown-go.wav", -6f, false),
    STEP_1("assets/audio/step-1.wav", -12f, false),
    STEP_2("assets/audio/step-2.wav", -12f, false),
    TYPE("assets/audio/type.wav", -12f, false),
    ERASE("assets/audio/erase.wav", -12f, false),
    VICTORY("assets/audio/victory.wav", -3f, false),
    BGM_GAMEPLAY("assets/audio/bgm-gameplay.wav", -14f, true);

    private final String path;
    private final float gainDb;
    private final boolean music;

    Sound(String path, float gainDb, boolean music) {
        this.path = path;
        this.gainDb = gainDb;
        this.music = music;
    }

    public String getPath() {
        return path;
    }

    public float getGainDb() {
        return gainDb;
    }

    public boolean isMusic() {
        return music;
    }
}
