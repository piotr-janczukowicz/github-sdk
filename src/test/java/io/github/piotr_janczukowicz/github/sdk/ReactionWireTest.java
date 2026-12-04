package io.github.piotr_janczukowicz.github.sdk;

import static io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall.REPO;
import static io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall.repository;
import static io.github.piotr_janczukowicz.http.HttpHeaderNames.CONTENT_TYPE;
import static io.github.piotr_janczukowicz.http.HttpMethod.DELETE;
import static io.github.piotr_janczukowicz.http.HttpMethod.POST;
import static java.nio.charset.StandardCharsets.UTF_8;

import io.github.piotr_janczukowicz.github.api.reactions.GitHubReactionContent;
import io.github.piotr_janczukowicz.github.api.reactions.GitHubReleaseReactionContent;
import io.github.piotr_janczukowicz.github.client.GitHubClient;
import io.github.piotr_janczukowicz.github.sdk.content.CommitComment;
import io.github.piotr_janczukowicz.github.sdk.content.Release;
import io.github.piotr_janczukowicz.github.sdk.fixtures.ExtrasFixtures;
import io.github.piotr_janczukowicz.github.sdk.fixtures.IssuesFixtures;
import io.github.piotr_janczukowicz.github.sdk.fixtures.PullRequestsFixtures;
import io.github.piotr_janczukowicz.github.sdk.fixtures.RepositoryContentFixtures;
import io.github.piotr_janczukowicz.github.sdk.fixtures.ReviewsFixtures;
import io.github.piotr_janczukowicz.github.sdk.fixtures.StubServerFixtures;
import io.github.piotr_janczukowicz.github.sdk.issues.Issue;
import io.github.piotr_janczukowicz.github.sdk.issues.IssueComment;
import io.github.piotr_janczukowicz.github.sdk.pulls.PullRequest;
import io.github.piotr_janczukowicz.github.sdk.pulls.PullRequestReviewComment;
import io.github.piotr_janczukowicz.github.sdk.reactions.Reaction;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
import java.io.IOException;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@IntegrationTest
class ReactionWireTest {

    private static final String REACTION = """
            {"id":7,"node_id":"REA_1","user":null,"content":"heart","created_at":"2026-01-01T00:00:00Z"}
            """;

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    @FunctionalInterface
    interface Reacting {

        Reaction react(GitHubSdk sdk) throws IOException;
    }

    record Flow(String name, String subject, Reacting react) {

        @Override
        public String toString() {
            return name;
        }
    }

    static Stream<Flow> flows() {
        final GitHubReactionContent heart = GitHubReactionContent.HEART;
        return Stream.of(
                new Flow(
                        "Issue.react(content) then Reaction.delete()",
                        REPO + "/issues/42",
                        sdk -> new Issue(repository(sdk), IssuesFixtures.issue()).react(heart)),
                new Flow(
                        "IssueComment.react(content) then Reaction.delete()",
                        REPO + "/issues/comments/2002",
                        sdk -> new IssueComment(
                                        new Issue(repository(sdk), IssuesFixtures.issue()),
                                        IssuesFixtures.issueComment())
                                .react(heart)),
                new Flow(
                        "PullRequestReviewComment.react(content) then Reaction.delete()",
                        REPO + "/pulls/comments/91",
                        sdk -> new PullRequestReviewComment(
                                        new PullRequest(repository(sdk), PullRequestsFixtures.pullRequest()),
                                        ReviewsFixtures.comment())
                                .react(heart)),
                new Flow(
                        "CommitComment.react(content) then Reaction.delete()",
                        REPO + "/comments/11",
                        sdk -> new CommitComment(repository(sdk), ExtrasFixtures.commitComment()).react(heart)),
                new Flow(
                        "Release.react(content) then Reaction.delete()",
                        REPO + "/releases/9009",
                        sdk -> new Release(repository(sdk), RepositoryContentFixtures.release())
                                .react(GitHubReleaseReactionContent.HEART)));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("flows")
    void delete_shouldRequestTheReactionPath_whenTheReactionWasCreated(final Flow flow) throws Exception {
        HTTP.stub(
                POST,
                flow.subject() + "/reactions",
                StubHttpServer.status(201)
                        .header(CONTENT_TYPE, "application/json")
                        .body(REACTION.getBytes(UTF_8)));
        HTTP.stub(DELETE, flow.subject() + "/reactions/7", 204);

        try (GitHubClient client = StubServerFixtures.client(HTTP)) {
            flow.react().react(GitHubSdk.of(client)).delete();
        }

        HTTP.verifyRequested(DELETE, flow.subject() + "/reactions/7");
    }
}
