package io.github.piotr_janczukowicz.github.sdk.wire;

import io.github.piotr_janczukowicz.github.client.GitHubClient;
import io.github.piotr_janczukowicz.github.client.exception.GitHubNotFoundException;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;

public final class WireSweep {

    private WireSweep() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static void run(final StubHttpServer server, final WireCall call) throws Exception {
        Exception thrown = null;
        try (GitHubClient client = StubServerFixtures.client(server)) {
            call.action().run(GitHubSdk.of(client));
        } catch (final Exception e) {
            thrown = e;
        }
        final String path = call.path();
        try {
            server.verifyRequested(call.method(), path);
        } catch (final RuntimeException | AssertionError missing) {
            final AssertionError failure =
                    new AssertionError(call.name() + " did not send " + call.method() + " " + path, missing);
            if (thrown != null) {
                failure.addSuppressed(thrown);
            }
            throw failure;
        }
        if (thrown != null && !isExpected(thrown)) {
            throw new AssertionError(call.name() + " failed after sending the request", thrown);
        }
    }

    private static boolean isExpected(final Exception thrown) {
        return thrown instanceof GitHubNotFoundException
                || thrown instanceof IllegalStateException && thrown.getCause() == null;
    }
}
