package io.github.piotr_janczukowicz.github.sdk;

import static io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall.REPO;
import static io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall.repository;
import static io.github.piotr_janczukowicz.http.HttpMethod.PATCH;
import static io.github.piotr_janczukowicz.http.HttpMethod.POST;
import static io.github.piotr_janczukowicz.http.HttpMethod.PUT;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import io.github.piotr_janczukowicz.github.client.GitHubClient;
import io.github.piotr_janczukowicz.github.client.exception.GitHubNotFoundException;
import io.github.piotr_janczukowicz.github.sdk.fixtures.IssuesFixtures;
import io.github.piotr_janczukowicz.github.sdk.fixtures.PullRequestsFixtures;
import io.github.piotr_janczukowicz.github.sdk.fixtures.StubServerFixtures;
import io.github.piotr_janczukowicz.github.sdk.issues.Issue;
import io.github.piotr_janczukowicz.github.sdk.pulls.PullRequest;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

@IntegrationTest
class RequestBodyWireTest {

    private static final String PULL = REPO + "/pulls/7";
    private static final String ISSUE = REPO + "/issues/42";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    @Test
    void fork_shouldSendNoBody_whenNoOptionsAreGiven() throws Exception {
        final Throwable thrown;
        try (GitHubClient client = StubServerFixtures.client(HTTP)) {
            final Repository sut = repository(GitHubSdk.of(client));
            thrown = catchThrowable(sut::fork);
        }

        assertThat(thrown).isInstanceOf(GitHubNotFoundException.class);
        HTTP.verifyAbsentBody(POST, REPO + "/forks");
    }

    @Test
    void updateBranch_shouldSendNoBody_whenNoHeadShaIsGiven() throws Exception {
        final Throwable thrown;
        try (GitHubClient client = StubServerFixtures.client(HTTP)) {
            final PullRequest sut =
                    new PullRequest(repository(GitHubSdk.of(client)), PullRequestsFixtures.pullRequest());
            thrown = catchThrowable(sut::updateBranch);
        }

        assertThat(thrown).isInstanceOf(GitHubNotFoundException.class);
        HTTP.verifyAbsentBody(PUT, PULL + "/update-branch");
    }

    @Test
    void updateBranch_shouldSendTheExpectedHeadSha_whenOneIsGiven() throws Exception {
        final Throwable thrown;
        try (GitHubClient client = StubServerFixtures.client(HTTP)) {
            final PullRequest sut =
                    new PullRequest(repository(GitHubSdk.of(client)), PullRequestsFixtures.pullRequest());
            thrown = catchThrowable(() -> sut.updateBranch("abc123"));
        }

        assertThat(thrown).isInstanceOf(GitHubNotFoundException.class);
        HTTP.verifyBody(PUT, PULL + "/update-branch", "{\"expected_head_sha\":\"abc123\"}");
    }

    @Test
    void close_shouldSendTheClosedState_whenThePullRequestIsClosed() throws Exception {
        final Throwable thrown;
        try (GitHubClient client = StubServerFixtures.client(HTTP)) {
            final PullRequest sut =
                    new PullRequest(repository(GitHubSdk.of(client)), PullRequestsFixtures.pullRequest());
            thrown = catchThrowable(sut::close);
        }

        assertThat(thrown).isInstanceOf(GitHubNotFoundException.class);
        HTTP.verifyBody(PATCH, PULL, "{\"state\":\"closed\"}");
    }

    @Test
    void clearMilestone_shouldSendANullMilestone_whenTheIssueIsUpdated() throws Exception {
        final Throwable thrown;
        try (GitHubClient client = StubServerFixtures.client(HTTP)) {
            final Issue sut = new Issue(repository(GitHubSdk.of(client)), IssuesFixtures.issue());
            final var update = sut.update().clearMilestone();
            thrown = catchThrowable(update::send);
        }

        assertThat(thrown).isInstanceOf(GitHubNotFoundException.class);
        HTTP.verifyBody(PATCH, ISSUE, "{\"milestone\":null}");
    }

    @Test
    void writeFile_shouldSendTheEncodedContentWithoutSha_whenTheFileDoesNotExist() throws Exception {
        final Throwable thrown;
        try (GitHubClient client = StubServerFixtures.client(HTTP)) {
            final Repository sut = repository(GitHubSdk.of(client));
            thrown = catchThrowable(() -> sut.writeFile("docs/a.md", new byte[] {1}, "Add"));
        }

        assertThat(thrown).isInstanceOf(GitHubNotFoundException.class);
        HTTP.verifyBody(PUT, REPO + "/contents/docs/a.md", "{\"message\":\"Add\",\"content\":\"AQ==\"}");
    }
}
