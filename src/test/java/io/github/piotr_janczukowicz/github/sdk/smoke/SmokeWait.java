package io.github.piotr_janczukowicz.github.sdk.smoke;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.function.Predicate;

final class SmokeWait {

    private static final Duration TIMEOUT = Duration.ofSeconds(30);
    private static final Duration POLL_INTERVAL = Duration.ofSeconds(2);

    private SmokeWait() {
        throw new UnsupportedOperationException("Utility class");
    }

    @FunctionalInterface
    interface Source<T> {

        T read() throws IOException;
    }

    static <T> T until(final Source<T> source, final Predicate<T> isDone) throws IOException {
        final Instant deadline = Instant.now().plus(TIMEOUT);
        T value = source.read();
        while (!isDone.test(value) && Instant.now().isBefore(deadline)) {
            pause();
            value = source.read();
        }
        return value;
    }

    private static void pause() {
        try {
            Thread.sleep(POLL_INTERVAL);
        } catch (final InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("interrupted while waiting for GitHub to show a change", e);
        }
    }
}
