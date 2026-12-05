package dev.flexy.dynamicisland.island;

import android.media.audiofx.Visualizer;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.SystemClock;

import dev.flexy.dynamicisland.xposed.XLog;

/**
 * Poziomy pięciu pasm miksu wyjściowego, od basu do góry. Widmo liczymy sami (okno Hanna + FFT na przebiegu),
 * bo 8-bitowe FFT Visualizera zaokrągla ciche wysokie tony do zera. Wszystkie pasma mają jedną wspólną skalę,
 * więc najwyższy słupek to rejestr, który w tej chwili naprawdę dominuje w utworze.
 */
final class AudioLevels {
    static final int BANDS = 5;
    /** Granice pasm: bas, niski środek, środek, wysoki środek, góra. */
    private static final float[] EDGES_HZ = {40f, 150f, 500f, 2000f, 6000f, 16000f};
    /** Wyrównanie typowego widma muzyki (góra jest z natury cichsza od basu), w dB. */
    private static final float[] TILT_DB = {0f, 6f, 10f, 16f, 23f};
    private static final float RANGE_DB = 24f;
    private static final float REF_FALL_DB_S = 3f;
    private static final float MIN_REF_DB = 4f;
    private static final float FLOOR_POWER = 1e-4f;
    private static final long TICK_MS = 30;
    private static final long RETRY_MS = 30_000;
    private static final long REPROBE_MS = 120_000;
    private static final long LOG_MS = 5_000;
    /** Poniżej tej amplitudy (w krokach 8-bitowych) przebieg „jak odtwarzany” jest za cichy na widmo. */
    private static final int QUIET_AMP = 40;
    private static final int QUIET_TICKS = 40;

    private final float[] levels = new float[BANDS];
    private final float[] tilted = new float[BANDS];
    private final float[] mean = new float[BANDS];
    private final int[] bandStart = new int[BANDS];
    private final int[] bandEnd = new int[BANDS];
    private final Handler bg;
    private final Runnable tick = this::capture;

    private Visualizer viz;
    private byte[] wave;
    private float[] re;
    private float[] im;
    private float[] window;
    private float[] cos;
    private float[] sin;
    private float noisePerBin;
    private float ref = MIN_REF_DB;
    private float ampPeak;
    private int quietTicks;
    private boolean normalized;
    private long normalizedSince;
    private long lastTick;
    private long lastLog;
    private long failedAt;
    private volatile long lastData;
    private volatile long startedAt;
    private volatile boolean running;
    private boolean wanted;

    AudioLevels() {
        HandlerThread t = new HandlerThread("DynamicIslandAudio");
        t.start();
        bg = new Handler(t.getLooper());
    }

    void setActive(boolean active) {
        if (active == wanted) return;
        wanted = active;
        bg.post(() -> {
            if (active && viz == null) start();
            else if (!active && viz != null) stop();
        });
    }

    /** Czy w ostatniej chwili w miksie faktycznie był dźwięk. */
    boolean isLive() {
        return wanted && SystemClock.uptimeMillis() - lastData < 500;
    }

    /** Czy przechwytywanie działa (nawet gdy akurat jest cisza). */
    boolean isRunning() {
        return wanted && running;
    }

    /** Od ilu ms przechwytywanie działa, a w miksie jest cisza; 0, gdy gra albo nie działa. */
    long silentMs() {
        if (!isRunning()) return 0;
        long now = SystemClock.uptimeMillis();
        return Math.max(0, now - Math.max(lastData, startedAt));
    }

    /** Poziom pasma 0..1; pasmo 0 to bas, ostatnie to góra. */
    float level(int band) {
        return levels[band];
    }

    private void start() {
        long now = SystemClock.uptimeMillis();
        if (failedAt != 0 && now - failedAt < RETRY_MS) return;
        try {
            Visualizer v = new Visualizer(0);
            v.setEnabled(false);
            int[] range = Visualizer.getCaptureSizeRange();
            v.setCaptureSize(Math.max(range[0], Math.min(1024, range[1])));
            if (normalized && now - normalizedSince > REPROBE_MS) normalized = false;
            v.setScalingMode(normalized ? Visualizer.SCALING_MODE_NORMALIZED : Visualizer.SCALING_MODE_AS_PLAYED);
            int n = v.getCaptureSize();
            float rateHz = v.getSamplingRate() / 1000f;
            if (n < 64 || Integer.bitCount(n) != 1 || rateHz < 8000f) {
                throw new IllegalStateException("capture size " + n + " rate " + rateHz);
            }
            prepare(n, rateHz);
            v.setEnabled(true);
            viz = v;
            failedAt = 0;
            lastTick = 0;
            lastLog = now;
            quietTicks = 0;
            ampPeak = 0f;
            ref = MIN_REF_DB;
            startedAt = now;
            running = true;
            bg.removeCallbacks(tick);
            bg.postDelayed(tick, TICK_MS);
            XLog.d("visualizer started, size=" + n + " rate=" + Math.round(rateHz) + " Hz, mode="
                    + (normalized ? "normalized" : "as played"));
        } catch (Throwable t) {
            failedAt = SystemClock.uptimeMillis();
            viz = null;
            running = false;
            XLog.e("visualizer unavailable", t);
        }
    }

    private void prepare(int n, float rateHz) {
        if (wave == null || wave.length != n) {
            wave = new byte[n];
            re = new float[n];
            im = new float[n];
            window = new float[n];
            cos = new float[n / 2];
            sin = new float[n / 2];
            for (int i = 0; i < n; i++) window[i] = (float) (0.5 - 0.5 * Math.cos(2.0 * Math.PI * i / (n - 1)));
            for (int i = 0; i < n / 2; i++) {
                cos[i] = (float) Math.cos(2.0 * Math.PI * i / n);
                sin[i] = (float) Math.sin(2.0 * Math.PI * i / n);
            }
        }
        // szum kwantyzacji 8 bitów w jednym prążku po oknie Hanna (z zapasem), w tej samej skali co moc pasma
        noisePerBin = 2f * 0.375f / (12f * n);
        float binHz = rateHz / n;
        int maxBin = n / 2 - 1;
        int next = 1;
        for (int b = 0; b < BANDS; b++) {
            int k0 = Math.max(next, (int) Math.ceil(EDGES_HZ[b] / binHz));
            int k1 = (int) Math.ceil(EDGES_HZ[b + 1] / binHz) - 1;
            k0 = Math.min(k0, maxBin);
            k1 = Math.max(k0, Math.min(maxBin, k1));
            bandStart[b] = k0;
            bandEnd[b] = k1;
            next = Math.min(maxBin, k1 + 1);
        }
    }

    private void stop() {
        bg.removeCallbacks(tick);
        running = false;
        try {
            viz.setEnabled(false);
            viz.release();
        } catch (Throwable ignored) {
        }
        viz = null;
        for (int i = 0; i < BANDS; i++) {
            levels[i] = 0f;
            mean[i] = 0f;
        }
    }

    private void capture() {
        Visualizer v = viz;
        if (v == null) return;
        try {
            if (v.getWaveForm(wave) == Visualizer.SUCCESS) analyse(v);
        } catch (Throwable t) {
            XLog.e("visualizer read failed", t);
            stop();
            failedAt = SystemClock.uptimeMillis();
            return;
        }
        bg.postDelayed(tick, TICK_MS);
    }

    private void analyse(Visualizer v) {
        int n = wave.length;
        long nowMs = SystemClock.uptimeMillis();
        float dt = lastTick == 0 ? TICK_MS / 1000f : Math.min(0.2f, (nowMs - lastTick) / 1000f);
        lastTick = nowMs;

        // przebieg: bajty bez znaku, 128 = zero; składową stałą zdejmujemy, bo okno rozlałoby ją na bas
        int sumS = 0;
        for (int i = 0; i < n; i++) sumS += (wave[i] & 0xFF) - 128;
        float dc = sumS / (float) n;
        int amp = 0;
        for (int i = 0; i < n; i++) {
            int s = (wave[i] & 0xFF) - 128;
            int a = s < 0 ? -s : s;
            if (a > amp) amp = a;
            re[i] = (s - dc) * window[i];
            im[i] = 0f;
        }
        boolean silent = amp < 2;
        if (!silent) lastData = nowMs;
        ampPeak = Math.max(amp, ampPeak * (float) Math.pow(0.5, dt / 2.0));
        if (!normalized && !silent) {
            quietTicks = ampPeak < QUIET_AMP ? quietTicks + 1 : 0;
            if (quietTicks > QUIET_TICKS) switchToNormalized(v, nowMs);
        }

        fft(re, im, n);

        float norm = 1f / ((float) n * n);
        float top = -100f;
        for (int b = 0; b < BANDS; b++) {
            float sum = 0f;
            for (int k = bandStart[b]; k <= bandEnd[b]; k++) sum += re[k] * re[k] + im[k] * im[k];
            float power = sum * norm - (bandEnd[b] - bandStart[b] + 1) * noisePerBin;
            float db = 10f * (float) Math.log10(Math.max(power, FLOOR_POWER)) + TILT_DB[b];
            tilted[b] = db;
            if (db > top) top = db;
        }

        // jedna wspólna skala: szczyt najgłośniejszego pasma, opadający powoli (ciche fragmenty zostają ciche)
        if (top > ref) ref += (top - ref) * 0.6f;
        else ref = Math.max(top, ref - REF_FALL_DB_S * dt);
        if (ref < MIN_REF_DB) ref = MIN_REF_DB;

        float release = 1f - (float) Math.exp(-dt / 0.14f);
        float meanK = Math.min(1f, dt / 0.35f);
        for (int b = 0; b < BANDS; b++) {
            float body = clamp01((tilted[b] - ref + RANGE_DB) / RANGE_DB);
            float punch = Math.max(0f, body - mean[b]);
            mean[b] += (body - mean[b]) * meanK;
            float out = clamp01(body + 0.5f * punch);
            levels[b] = out > levels[b] ? out : levels[b] + (out - levels[b]) * release;
        }

        if (nowMs - lastLog >= LOG_MS) {
            lastLog = nowMs;
            XLog.d("visualizer bands low>high " + pct(0) + " " + pct(1) + " " + pct(2) + " " + pct(3) + " " + pct(4)
                    + " ref=" + Math.round(ref) + "dB amp=" + amp + " mode=" + (normalized ? "normalized" : "as played"));
        }
    }

    private int pct(int band) {
        return Math.round(levels[band] * 100f);
    }

    /** Cichy przebieg „jak odtwarzany” (mała głośność multimediów): przełączamy na skalowany do pełnych 8 bitów. */
    private void switchToNormalized(Visualizer v, long nowMs) {
        try {
            v.setScalingMode(Visualizer.SCALING_MODE_NORMALIZED);
            normalized = true;
            normalizedSince = nowMs;
            quietTicks = 0;
            ref = MIN_REF_DB;
            XLog.d("visualizer: quiet output (amp " + Math.round(ampPeak) + "), switched to normalized");
        } catch (Throwable t) {
            quietTicks = 0;
            XLog.e("visualizer scaling switch failed", t);
        }
    }

    /** FFT radix-2 w miejscu; n jest potęgą dwójki. */
    private void fft(float[] xr, float[] xi, int n) {
        for (int i = 1, j = 0; i < n; i++) {
            int bit = n >> 1;
            for (; (j & bit) != 0; bit >>= 1) j ^= bit;
            j ^= bit;
            if (i < j) {
                float t = xr[i];
                xr[i] = xr[j];
                xr[j] = t;
                t = xi[i];
                xi[i] = xi[j];
                xi[j] = t;
            }
        }
        for (int len = 2; len <= n; len <<= 1) {
            int half = len >> 1;
            int step = n / len;
            for (int i = 0; i < n; i += len) {
                for (int k = 0; k < half; k++) {
                    float wr = cos[k * step];
                    float wi = -sin[k * step];
                    int a = i + k;
                    int b = a + half;
                    float tr = xr[b] * wr - xi[b] * wi;
                    float ti = xr[b] * wi + xi[b] * wr;
                    xr[b] = xr[a] - tr;
                    xi[b] = xi[a] - ti;
                    xr[a] += tr;
                    xi[a] += ti;
                }
            }
        }
    }

    private static float clamp01(float v) {
        return v < 0f ? 0f : (v > 1f ? 1f : v);
    }
}
