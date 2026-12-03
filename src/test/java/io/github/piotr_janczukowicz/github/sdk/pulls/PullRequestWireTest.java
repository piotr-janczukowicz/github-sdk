package io.github.piotr_janczukowicz.github.sdk.pulls;

import static io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall.REPO;
import static io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall.call;
import static io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall.repository;
import static io.github.piotr_janczukowicz.http.HttpMethod.DELETE;
import static io.github.piotr_janczukowicz.http.HttpMethod.GET;
import static io.github.piotr_janczukowicz.http.HttpMethod.PATCH;
import static io.github.piotr_janczukowicz.http.HttpMethod.POST;
import static io.github.piotr_janczukowicz.http.HttpMethod.PUT;

import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubMergePullRequestAsyncPayloadBuilder;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubPullRequestMergeMethod;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubPullRequestReviewEvent;
import io.github.piotr_janczukowicz.github.api.reactions.GitHubReactionContent;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.fixtures.PullRequestsFixtures;
import io.github.piotr_janczukowicz.github.sdk.fixtures.ReviewsFixtures;
import io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@IntegrationTest
class PullRequestWireTest {

    private static final String PULL = REPO + "/pulls/7";
    private static final String REVIEW = PULL + "/reviews/80";
    private static final String COMMENT = REPO + "/pulls/comments/91";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                call("PullRequest.refresh()", GET, PULL, sdk -> pullRequest(sdk).refresh()),
                call(
                        "PullRequest.files()",
                        GET,
                        PULL + "/files",
                        sdk -> pullRequest(sdk).files().toList()),
                call(
                        "PullRequest.commits()",
                        GET,
                        PULL + "/commits",
                        sdk -> pullRequest(sdk).commits().toList()),
                call(
                        "PullRequest.update().send()",
                        PATCH,
                        PULL,
                        sdk -> pullRequest(sdk).update().title("New").send()),
                call("PullRequest.close()", PATCH, PULL, sdk -> pullRequest(sdk).close()),
                call(
                        "PullRequest.reopen()",
                        PATCH,
                        PULL,
                        sdk -> pullRequest(sdk).reopen()),
                call(
                        "PullRequest.merge(method)",
                        PUT,
                        PULL + "/merge",
                        sdk -> pullRequest(sdk).merge(GitHubPullRequestMergeMethod.SQUASH)),
                call(
                        "PullRequest.merge(method, commitMessage)",
                        PUT,
                        PULL + "/merge",
                        sdk -> pullRequest(sdk).merge(GitHubPullRequestMergeMethod.MERGE, "Merge it")),
                call(
                        "PullRequest.reviews()",
                        GET,
                        PULL + "/reviews",
                        sdk -> pullRequest(sdk).reviews().toList()),
                call(
                        "PullRequest.review(id)",
                        GET,
                        REVIEW,
                        sdk -> pullRequest(sdk).review(80L)),
                call(
                        "PullRequest.createReview(event)",
                        POST,
                        PULL + "/reviews",
                        sdk -> pullRequest(sdk).createReview(GitHubPullRequestReviewEvent.APPROVE)),
                call(
                        "PullRequest.createReview(event, body)",
                        POST,
                        PULL + "/reviews",
                        sdk -> pullRequest(sdk).createReview(GitHubPullRequestReviewEvent.COMMENT, "Looks fine")),
                call(
                        "PullRequest.createPendingReview(body)",
                        POST,
                        PULL + "/reviews",
                        sdk -> pullRequest(sdk).createPendingReview("Draft")),
                call(
                        "PullRequest.reviewComments()",
                        GET,
                        PULL + "/comments",
                        sdk -> pullRequest(sdk).reviewComments().toList()),
                call(
                        "PullRequest.commentOnLine(commitId, path, line, body)",
                        POST,
                        PULL + "/comments",
                        sdk -> pullRequest(sdk).commentOnLine("abc123", "src/Main.java", 3, "Why?")),
                call(
                        "PullRequest.reviewRequests()",
                        GET,
                        PULL + "/requested_reviewers",
                        sdk -> pullRequest(sdk).reviewRequests()),
                call(
                        "PullRequest.requestReviewers(logins)",
                        POST,
                        PULL + "/requested_reviewers",
                        sdk -> pullRequest(sdk).requestReviewers("hubot")),
                call(
                        "PullRequest.removeReviewers(logins)",
                        DELETE,
                        PULL + "/requested_reviewers",
                        sdk -> pullRequest(sdk).removeReviewers("hubot")),
                call(
                        "PullRequest.issue()",
                        GET,
                        REPO + "/issues/7",
                        sdk -> pullRequest(sdk).issue()),
                call("PullRequest.diff()", GET, PULL, sdk -> pullRequest(sdk).diff()),
                call("PullRequest.patch()", GET, PULL, sdk -> pullRequest(sdk).patch()),
                call(
                        "PullRequest.updateBranch()",
                        PUT,
                        PULL + "/update-branch",
                        sdk -> pullRequest(sdk).updateBranch()),
                call(
                        "PullRequest.updateBranch(expectedHeadSha)",
                        PUT,
                        PULL + "/update-branch",
                        sdk -> pullRequest(sdk).updateBranch("abc123")),
                call(
                        "PullRequest.mergeAsync(method)",
                        PUT,
                        PULL + "/merge-async",
                        sdk -> pullRequest(sdk).mergeAsync(GitHubPullRequestMergeMethod.REBASE)),
                call(
                        "PullRequest.mergeAsync(payload)",
                        PUT,
                        PULL + "/merge-async",
                        sdk -> pullRequest(sdk)
                                .mergeAsync(GitHubMergePullRequestAsyncPayloadBuilder.builder()
                                        .mergeMethod(GitHubPullRequestMergeMethod.SQUASH)
                                        .build())),
                call(
                        "PullRequest.mergeAsyncResult(uuid)",
                        GET,
                        PULL + "/merge-async/abc-123",
                        sdk -> pullRequest(sdk).mergeAsyncResult("abc-123")),
                call(
                        "PullRequestReview.update(body)",
                        PUT,
                        REVIEW,
                        sdk -> review(sdk).update("Edited")),
                call(
                        "PullRequestReview.submit(event)",
                        POST,
                        REVIEW + "/events",
                        sdk -> review(sdk).submit(GitHubPullRequestReviewEvent.APPROVE)),
                call(
                        "PullRequestReview.submit(event, body)",
                        POST,
                        REVIEW + "/events",
                        sdk -> review(sdk).submit(GitHubPullRequestReviewEvent.COMMENT, "Done")),
                call(
                        "PullRequestReview.dismiss(message)",
                        PUT,
                        REVIEW + "/dismissals",
                        sdk -> review(sdk).dismiss("Stale")),
                call(
                        "PullRequestReview.deletePending()",
                        DELETE,
                        REVIEW,
                        sdk -> review(sdk).deletePending()),
                call(
                        "PullRequestReview.comments()",
                        GET,
                        REVIEW + "/comments",
                        sdk -> review(sdk).comments().toList()),
                call(
                        "PullRequestReview.refresh()",
                        GET,
                        REVIEW,
                        sdk -> review(sdk).refresh()),
                call(
                        "PullRequestReviewComment.update(body)",
                        PATCH,
                        COMMENT,
                        sdk -> comment(sdk).update("Edited")),
                call(
                        "PullRequestReviewComment.reply(body)",
                        POST,
                        PULL + "/comments/91/replies",
                        sdk -> comment(sdk).reply("Thanks")),
                call(
                        "PullRequestReviewComment.react(content)",
                        POST,
                        COMMENT + "/reactions",
                        sdk -> comment(sdk).react(GitHubReactionContent.HEART)),
                call(
                        "PullRequestReviewComment.reactions()",
                        GET,
                        COMMENT + "/reactions",
                        sdk -> comment(sdk).reactions().toList()),
                call(
                        "PullRequestReviewComment.delete()",
                        DELETE,
                        COMMENT,
                        sdk -> comment(sdk).delete()),
                call(
                        "PullRequestReviewComment.refresh()",
                        GET,
                        COMMENT,
                        sdk -> comment(sdk).refresh()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheWire_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        call.reach(HTTP);
    }

    private static PullRequest pullRequest(final GitHubSdk sdk) {
        return new PullRequest(repository(sdk), PullRequestsFixtures.pullRequest());
    }

    private static PullRequestReview review(final GitHubSdk sdk) {
        return new PullRequestReview(pullRequest(sdk), ReviewsFixtures.review());
    }

    private static PullRequestReviewComment comment(final GitHubSdk sdk) {
        return new PullRequestReviewComment(pullRequest(sdk), ReviewsFixtures.comment());
    }
}
