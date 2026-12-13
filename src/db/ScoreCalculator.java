package db;

public class ScoreCalculator {
    private ScoreCalculator() {}
    public static int hitung (int ukuranGrid, long waktu, int langkah) {
        double skor = ukuranGrid * 100 - (waktu / 1000.0) * 5 - langkah * 2;
        return (int) Math.max(0, Math.round(skor));
    }
}