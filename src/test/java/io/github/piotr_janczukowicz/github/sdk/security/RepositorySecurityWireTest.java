package io.github.piotr_janczukowicz.github.sdk.security;

import static io.github.piotr_janczukowicz.http.HttpHeaderNames.CONTENT_TYPE;
import static io.github.piotr_janczukowicz.http.HttpMethod.GET;
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import io.github.piotr_janczukowicz.github.client.GitHubClient;
import io.github.piotr_janczukowicz.github.client.exception.GitHubApiException;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.wire.StubServerFixtures;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

@IntegrationTest
class RepositorySecurityWireTest {

    private static final String IMMUTABLE_RELEASES = "/repos/octocat/hello-world/immutable-releases";
    private static final String AUTOMATED_SECURITY_FIXES = "/repos/octocat/hello-world/automated-security-fixes";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    private static StubHttpServer.StubResponse json(final String body) {
        return StubHttpServer.status(200)
                .header(CONTENT_TYPE, "application/json")
                .body(body.getBytes(UTF_8));
    }

    private static RepositorySecurity security(final GitHubClient client) {
        return GitHubSdk.of(client).repository("octocat", "hello-world").security();
    }

    @Test
    void isImmutableReleasesEnabled_shouldBeFalse_whenGitHubAnswersNotFound() throws IOException {
        HTTP.stub(GET, IMMUTABLE_RELEASES, 404);

        final boolean isEnabled;
        try (GitHubClient client = StubServerFixtures.client(HTTP)) {
            isEnabled = security(client).isImmutableReleasesEnabled();
        }

        assertThat(isEnabled).isFalse();
    }

    @Test
    void isImmutableReleasesEnabled_shouldBeFalse_whenGitHubAnswersEnabledFalse() throws IOException {
        HTTP.stub(GET, IMMUTABLE_RELEASES, json("{\"enabled\": false, \"enforced_by_owner\": false}"));

        final boolean isEnabled;
        try (GitHubClient client = StubServerFixtures.client(HTTP)) {
            isEnabled = security(client).isImmutableReleasesEnabled();
        }

        assertThat(isEnabled).isFalse();
    }

    @Test
    void isImmutableReleasesEnabled_shouldBeTrue_whenGitHubAnswersEnabledTrue() throws IOException {
        HTTP.stub(GET, IMMUTABLE_RELEASES, json("{\"enabled\": true, \"enforced_by_owner\": false}"));

        final boolean isEnabled;
        try (GitHubClient client = StubServerFixtures.client(HTTP)) {
            isEnabled = security(client).isImmutableReleasesEnabled();
        }

        assertThat(isEnabled).isTrue();
    }

    @Test
    void isImmutableReleasesEnabled_shouldThrow_whenGitHubAnswersForbidden() {
        HTTP.stub(GET, IMMUTABLE_RELEASES, 403);

        final Throwable thrown;
        try (GitHubClient client = StubServerFixtures.client(HTTP)) {
            thrown = catchThrowable(() -> security(client).isImmutableReleasesEnabled());
        }

        assertThat(thrown).isInstanceOf(GitHubApiException.class);
    }

    @Test
    void isAutomatedSecurityFixesEnabled_shouldBeFalse_whenGitHubAnswersNotFound() throws IOException {
        HTTP.stub(GET, AUTOMATED_SECURITY_FIXES, 404);

        final boolean isEnabled;
        try (GitHubClient client = StubServerFixtures.client(HTTP)) {
            isEnabled = security(client).isAutomatedSecurityFixesEnabled();
        }

        assertThat(isEnabled).isFalse();
    }

    @Test
    void isAutomatedSecurityFixesEnabled_shouldBeFalse_whenGitHubAnswersEnabledFalse() throws IOException {
        HTTP.stub(GET, AUTOMATED_SECURITY_FIXES, json("{\"enabled\": false, \"paused\": false}"));

        final boolean isEnabled;
        try (GitHubClient client = StubServerFixtures.client(HTTP)) {
            isEnabled = security(client).isAutomatedSecurityFixesEnabled();
        }

        assertThat(isEnabled).isFalse();
    }

    @Test
    void isAutomatedSecurityFixesEnabled_shouldBeTrue_whenGitHubAnswersEnabledAndNotPaused() throws IOException {
        HTTP.stub(GET, AUTOMATED_SECURITY_FIXES, json("{\"enabled\": true, \"paused\": false}"));

        final boolean isEnabled;
        try (GitHubClient client = StubServerFixtures.client(HTTP)) {
            isEnabled = security(client).isAutomatedSecurityFixesEnabled();
        }

        assertThat(isEnabled).isTrue();
    }

    @Test
    void isAutomatedSecurityFixesEnabled_shouldThrow_whenGitHubAnswersForbidden() {
        HTTP.stub(GET, AUTOMATED_SECURITY_FIXES, 403);

        final Throwable thrown;
        try (GitHubClient client = StubServerFixtures.client(HTTP)) {
            thrown = catchThrowable(() -> security(client).isAutomatedSecurityFixesEnabled());
        }

        assertThat(thrown).isInstanceOf(GitHubApiException.class);
    }
}
