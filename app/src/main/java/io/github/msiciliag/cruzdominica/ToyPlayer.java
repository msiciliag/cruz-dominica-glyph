package io.github.msiciliag.cruzdominica;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import java.time.LocalTime;
import java.util.function.Consumer;

/** One schedule for the settings preview and one for the bound toy. No wake lock or polling. */
final class ToyPlayer implements SharedPreferences.OnSharedPreferenceChangeListener {
    private static final String CLOCK = "showClock";
    private static final int HOLD_MS = 1400;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable tick = this::render;
    private final SharedPreferences preferences;
    private final Consumer<int[]> output;
    private boolean active;
    private long started;
    private int[] intro;

    ToyPlayer(Context context, Consumer<int[]> output) {
        this.preferences = context.getSharedPreferences("display", Context.MODE_PRIVATE);
        this.output = output;
    }

    boolean showsClock() {
        return preferences.getBoolean(CLOCK, false);
    }

    boolean playing() {
        return intro != null;
    }

    void setClock(boolean enabled) {
        preferences.edit().putBoolean(CLOCK, enabled).apply();
    }

    void start() {
        if (active) return;
        active = true;
        preferences.registerOnSharedPreferenceChangeListener(this);
        render();
    }

    void stop() {
        active = false;
        intro = null;
        handler.removeCallbacks(tick);
        preferences.unregisterOnSharedPreferenceChangeListener(this);
    }

    @Override public void onSharedPreferenceChanged(SharedPreferences prefs, String key) {
        if (CLOCK.equals(key)) {
            intro = null;
            render();
        }
    }

    void play() {
        if (!active || intro != null) return;
        intro = idleFrame();
        started = SystemClock.elapsedRealtime();
        render();
    }

    void togglePreview() {
        if (playing()) {
            intro = null;
            render();
        } else {
            play();
        }
    }

    void refresh() {
        // A system minute tick must never interrupt a gesture already in progress.
        if (intro == null || SystemClock.elapsedRealtime() - started >= Dream.DURATION_MS + HOLD_MS) {
            render();
        }
    }

    private int[] idleFrame() {
        return showsClock() ? CrossClock.frame(LocalTime.now()) : DominicanCross.frame();
    }

    private void render() {
        if (!active) return;
        handler.removeCallbacks(tick);
        if (intro != null) {
            long elapsed = SystemClock.elapsedRealtime() - started;
            if (elapsed < Dream.DURATION_MS) {
                output.accept(Dream.frame((int) elapsed, intro));
                // Skip frames if the system was asleep or the matrix was slow.
                long next = started + (elapsed / Dream.FRAME_MS + 1) * Dream.FRAME_MS;
                handler.postDelayed(tick, Math.max(1, next - SystemClock.elapsedRealtime()));
                return;
            }
            if (showsClock() && elapsed < Dream.DURATION_MS + HOLD_MS) {
                output.accept(DominicanCross.frame());
                handler.postDelayed(tick, Dream.DURATION_MS + HOLD_MS - elapsed);
                return;
            }
            intro = null;
        }
        long now = System.currentTimeMillis();
        output.accept(idleFrame());
        if (showsClock()) {
            long nextMinute = now + 60_000 - Math.floorMod(now, 60_000);
            handler.postDelayed(tick, Math.max(1, nextMinute - System.currentTimeMillis()));
        }
    }
}
