package io.github.piotr_janczukowicz.github.sdk;

import static io.github.piotr_janczukowicz.github.sdk.fixtures.StubServerFixtures.PER_PAGE;
import static io.github.piotr_janczukowicz.http.HttpMethod.GET;
import static org.assertj.core.api.Assertions.assertThat;

import io.github.piotr_janczukowicz.github.client.GitHubClient;
import io.github.piotr_janczukowicz.github.sdk.fixtures.StubServerFixtures;
import io.github.piotr_janczukowicz.github.sdk.gists.Gist;
import io.github.piotr_janczukowicz.github.sdk.notifications.Notification;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

@IntegrationTest
class GitHubSdkPagingTest {

    private static final String GISTS = "/gists";
    private static final String PUBLIC_GISTS = "/gists/public";
    private static final String STARRED_GISTS = "/gists/starred";
    private static final String NOTIFICATIONS = "/notifications";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    @Test
    void gists_shouldAskForTheFirstPageWithoutAPageNumber_whenListed() throws IOException {
        HTTP.stub(GET, GISTS, StubServerFixtures.emptyPage());

        final List<Gist> gists;
        try (GitHubClient client = StubServerFixtures.client(HTTP)) {
            gists = GitHubSdk.of(client).gists().toList();
        }

        assertThat(gists).isEmpty();
        HTTP.verifyQueryParam(GET, GISTS, "per_page", PER_PAGE);
        HTTP.verifyNoQueryParam(GET, GISTS, "page");
    }

    @Test
    void publicGists_shouldAskForTheFirstPageWithoutAPageNumber_whenListed() throws IOException {
        HTTP.stub(GET, PUBLIC_GISTS, StubServerFixtures.emptyPage());

        final List<Gist> gists;
        try (GitHubClient client = StubServerFixtures.client(HTTP)) {
            gists = GitHubSdk.of(client).publicGists().toList();
        }

        assertThat(gists).isEmpty();
        HTTP.verifyQueryParam(GET, PUBLIC_GISTS, "per_page", PER_PAGE);
        HTTP.verifyNoQueryParam(GET, PUBLIC_GISTS, "page");
    }

    @Test
    void starredGists_shouldFollowTheNextLink_whenGitHubHasMorePages() throws IOException {
        HTTP.stub(
                GET,
                STARRED_GISTS,
                StubServerFixtures.emptyPageWithNext(HTTP, STARRED_GISTS),
                StubServerFixtures.emptyPage());

        final List<Gist> gists;
        try (GitHubClient client = StubServerFixtures.client(HTTP)) {
            gists = GitHubSdk.of(client).starredGists().toList();
        }

        assertThat(gists).isEmpty();
        HTTP.verifyRequested(GET, STARRED_GISTS, 2);
        HTTP.verifyQueryParam(GET, STARRED_GISTS, "page", "2");
    }

    @Test
    void notifications_shouldFollowTheNextLink_whenGitHubHasMorePages() throws IOException {
        HTTP.stub(
                GET,
                NOTIFICATIONS,
                StubServerFixtures.emptyPageWithNext(HTTP, NOTIFICATIONS),
                StubServerFixtures.emptyPage());

        final List<Notification> notifications;
        try (GitHubClient client = StubServerFixtures.client(HTTP)) {
            notifications = GitHubSdk.of(client).notifications().toList();
        }

        assertThat(notifications).isEmpty();
        HTTP.verifyRequested(GET, NOTIFICATIONS, 2);
        HTTP.verifyQueryParam(GET, NOTIFICATIONS, "page", "2");
    }
}
