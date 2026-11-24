package com.mobotechnology.cvmaker.app_utils;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Runs disk and MediaStore (binder) work off the main thread and hands the result back on it.
 * MediaStore queries on the main thread caused 98% of this app's ANRs (Play vitals, Nov 2026).
 */
public final class Io {

    public interface Result<T> {
        void onResult(T value);
    }

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private Io() {
    }

    /**
     * Runs {@code work} in the background, then {@code onDone} on the main thread unless {@code owner}
     * has gone away meanwhile. If {@code work} throws, {@code onDone} gets {@code null}.
     */
    public static <T> void run(Activity owner, Callable<T> work, Result<T> onDone) {
        EXECUTOR.execute(() -> {
            T value = null;
            try {
                value = work.call();
            } catch (Throwable t) {
                Log.w("Io", "background work failed", t);
            }
            final T result = value;
            MAIN.post(() -> {
                if (owner.isFinishing() || owner.isDestroyed()) return;
                onDone.onResult(result);
            });
        });
    }
}
