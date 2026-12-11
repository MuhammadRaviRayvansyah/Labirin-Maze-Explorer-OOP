package ui;

import java.util.function.LongConsumer;
import javax.swing.SwingUtilities;

/**
 * Timer permainan yang berjalan di thread terpisah.
 * Setiap ~100 ms thread ini memanggil onTick(elapsedMillis) lewat SwingUtilities.invokeLater().
 */
public class GameTimer {
    private final LongConsumer onTick;

    private volatile boolean running = false;
    private volatile int generation = 0;
    private volatile long elapsedMillis = 0;

    private Thread thread;
    private long startNanos;

    public GameTimer(LongConsumer onTick) {
        this.onTick = onTick;
    }

    /** Mulai dari nol. Kalau sedang berjalan, dihentikan dulu. */
    public synchronized void start() {
        stop();
        final int gen = ++generation;
        startNanos = System.nanoTime();
        elapsedMillis = 0;
        running = true;

        thread = new Thread(() -> {
            while (running && gen == generation) {
                final long ms = (System.nanoTime() - startNanos) / 1_000_000L;
                SwingUtilities.invokeLater(() -> {
                    // abaikan tick basi yang sempat antre sebelum timer dihentikan
                    if (running && gen == generation) {
                        onTick.accept(ms);
                    }
                });
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    return;
                }
            }
        }, "game-timer");
        thread.setDaemon(true);
        thread.start();
    }

    /** Hentikan timer dan kembalikan waktu akhir (ms). */
    public synchronized long stop() {
        if (running) {
            elapsedMillis = (System.nanoTime() - startNanos) / 1_000_000L;
        }
        running = false;
        if (thread != null) {
            thread.interrupt();
            thread = null;
        }
        return elapsedMillis;
    }

    public long getElapsedMillis() {
        return running ? (System.nanoTime() - startNanos) / 1_000_000L : elapsedMillis;
    }
}