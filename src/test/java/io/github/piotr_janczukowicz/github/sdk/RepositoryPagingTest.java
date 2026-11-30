package io.github.piotr_janczukowicz.github.sdk;

import static io.github.piotr_janczukowicz.github.sdk.fixtures.StubServerFixtures.PER_PAGE;
import static io.github.piotr_janczukowicz.http.HttpMethod.GET;
import static org.assertj.core.api.Assertions.assertThat;

import io.github.piotr_janczukowicz.github.api.commits.GitHubListCommitsFilter;
import io.github.piotr_janczukowicz.github.api.commits.GitHubListCommitsFilterBuilder;
import io.github.piotr_janczukowicz.github.api.issues.GitHubListForRepoFilter;
import io.github.piotr_janczukowicz.github.client.GitHubClient;
import io.github.piotr_janczukowicz.github.sdk.content.Commit;
import io.github.piotr_janczukowicz.github.sdk.fixtures.StubServerFixtures;
import io.github.piotr_janczukowicz.github.sdk.issues.Issue;
import io.github.piotr_janczukowicz.github.sdk.notifications.Notification;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
import java.io.IOException;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

@IntegrationTest
class RepositoryPagingTest {

    private static final String OWNER = "octocat";
    private static final String NAME = "hello-world";
    private static final String ISSUES = "/repos/octocat/hello-world/issues";
    private static final String COMMITS = "/repos/octocat/hello-world/commits";
    private static final String NOTIFICATIONS = "/repos/octocat/hello-world/notifications";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    @Test
    void issues_shouldAskForTheFirstPageWithoutAPageNumber_whenListed() throws IOException {
        HTTP.stub(GET, ISSUES, StubServerFixtures.emptyPage());

        final List<Issue> issues;
        try (GitHubClient client = StubServerFixtures.client(HTTP)) {
            issues = GitHubSdk.of(client)
                    .repository(OWNER, NAME)
                    .issues(GitHubListForRepoFilter.empty())
                    .toList();
        }

        assertThat(issues).isEmpty();
        HTTP.verifyQueryParam(GET, ISSUES, "per_page", PER_PAGE);
        HTTP.verifyNoQueryParam(GET, ISSUES, "page");
    }

    @Test
    void commits_shouldSendTheSinceDateOfTheFilter_whenItIsSet() throws IOException {
        HTTP.stub(GET, COMMITS, StubServerFixtures.emptyPage());
        final GitHubListCommitsFilter filter = GitHubListCommitsFilterBuilder.builder()
                .since(Instant.parse("2026-11-01T00:00:00Z"))
                .build();

        final List<Commit> commits;
        try (GitHubClient client = StubServerFixtures.client(HTTP)) {
            commits =
                    GitHubSdk.of(client).repository(OWNER, NAME).commits(filter).toList();
        }

        assertThat(commits).isEmpty();
        HTTP.verifyQueryParam(GET, COMMITS, "since", "2026-11-01T00:00:00Z");
        HTTP.verifyNoQueryParam(GET, COMMITS, "page");
    }

    @Test
    void commits_shouldFollowTheNextLink_whenGitHubHasMorePages() throws IOException {
        HTTP.stub(GET, COMMITS, StubServerFixtures.emptyPageWithNext(HTTP, COMMITS), StubServerFixtures.emptyPage());

        final List<Commit> commits;
        try (GitHubClient client = StubServerFixtures.client(HTTP)) {
            commits = GitHubSdk.of(client).repository(OWNER, NAME).commits().toList();
        }

        assertThat(commits).isEmpty();
        HTTP.verifyRequested(GET, COMMITS, 2);
        HTTP.verifyQueryParam(GET, COMMITS, "page", "2");
    }

    @Test
    void notifications_shouldAskForTheFirstPageWithoutAPageNumber_whenListed() throws IOException {
        HTTP.stub(GET, NOTIFICATIONS, StubServerFixtures.emptyPage());

        final List<Notification> notifications;
        try (GitHubClient client = StubServerFixtures.client(HTTP)) {
            notifications =
                    GitHubSdk.of(client).repository(OWNER, NAME).notifications().toList();
        }

        assertThat(notifications).isEmpty();
        HTTP.verifyQueryParam(GET, NOTIFICATIONS, "per_page", PER_PAGE);
        HTTP.verifyNoQueryParam(GET, NOTIFICATIONS, "page");
    }
}
