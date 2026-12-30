package io.github.piotr_janczukowicz.github.sdk.wire;

import static io.github.piotr_janczukowicz.http.HttpHeaderNames.CONTENT_TYPE;
import static io.github.piotr_janczukowicz.http.HttpHeaderNames.LINK;
import static java.nio.charset.StandardCharsets.UTF_8;

import io.github.piotr_janczukowicz.github.client.GitHubClient;
import io.github.piotr_janczukowicz.github.client.GitHubClientConfiguration;
import io.github.piotr_janczukowicz.github.client.GitHubClients;
import io.github.piotr_janczukowicz.http.client.authentication.AuthenticationProviders;
import io.github.piotr_janczukowicz.test.http.LinkHeaders;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.test.http.StubHttpServer.StubResponse;

public final class StubServerFixtures {

    public static final String PER_PAGE = "100";

    private static final String EMPTY_LIST = "[]";

    private StubServerFixtures() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static GitHubClient client(final StubHttpServer server) {
        final GitHubClientConfiguration configuration = GitHubClientConfiguration.builder()
                .settings(settings -> settings.baseUri(server.baseUri()).allowInsecureHttp(true))
                .uploadsUri(server.baseUri())
                .build();
        return GitHubClients.create(
                AuthenticationProviders.bearer("token-for-a-test"), "github-sdk-test/1.0", configuration);
    }

    public static StubResponse emptyPage() {
        return StubHttpServer.status(200)
                .header(CONTENT_TYPE, "application/json")
                .body(EMPTY_LIST.getBytes(UTF_8));
    }

    public static StubResponse emptyPageWithNext(final StubHttpServer server, final String path) {
        return emptyPage().header(LINK, LinkHeaders.next(server.uri(path) + "?page=2&per_page=" + PER_PAGE));
    }
}
