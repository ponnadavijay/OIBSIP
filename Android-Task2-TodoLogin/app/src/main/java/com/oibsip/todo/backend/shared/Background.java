package com.oibsip.todo.backend.shared;

import android.os.Handler;
import android.os.Looper;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Runs slow work, such as password hashing, away from the screen's thread. */
public final class Background {
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private Background() {}

    public static <T> void run(Supplier<T> work, Consumer<T> onDone) {
        WORKER.execute(() -> {
            T result = work.get();
            MAIN.post(() -> onDone.accept(result));
        });
    }
}
