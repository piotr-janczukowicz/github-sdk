package io.github.piotr_janczukowicz.github.sdk.fixtures;

import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;

import io.github.piotr_janczukowicz.github.client.GitHubClient;
import io.github.piotr_janczukowicz.github.client.exception.GitHubNotFoundException;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import io.github.piotr_janczukowicz.http.HttpMethod;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;

public record WireCall(String name, HttpMethod method, String path, Action action) {

    public static final String OWNER = "octocat";
    public static final String NAME = "hello-world";
    public static final String REPO = "/repos/" + OWNER + "/" + NAME;

    @FunctionalInterface
    public interface Action {

        void run(GitHubSdk sdk) throws Exception;
    }

    public WireCall {
        requireNonNull(name, "name");
        requireNonNull(method, "method");
        requireNonNull(path, "path");
        requireNonNull(action, "action");
    }

    public static WireCall call(final String name, final HttpMethod method, final String path, final Action action) {
        return new WireCall(name, method, path, action);
    }

    public static Repository repository(final GitHubSdk sdk) {
        return sdk.repository(OWNER, NAME);
    }

    public void reach(final StubHttpServer server) throws Exception {
        Exception thrown = null;
        try (GitHubClient client = StubServerFixtures.client(server)) {
            action.run(GitHubSdk.of(client));
        } catch (Exception e) {
            thrown = e;
        }
        try {
            server.verifyRequested(method, path);
        } catch (RuntimeException | AssertionError missing) {
            final AssertionError failure = new AssertionError(name + " did not send " + method + " " + path, missing);
            if (thrown != null) {
                failure.addSuppressed(thrown);
            }
            throw failure;
        }
        if (thrown != null
                && !(thrown instanceof GitHubNotFoundException)
                && !(thrown instanceof IllegalStateException)) {
            throw new AssertionError(name + " failed after sending the request", thrown);
        }
    }

    @Override
    public String toString() {
        return name;
    }
}
