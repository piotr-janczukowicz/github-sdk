package io.github.piotr_janczukowicz.github.sdk.pulls;

import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.delete;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.get;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.patch;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.post;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.put;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireTarget.REPO;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireTarget.repository;
import static org.assertj.core.api.Assertions.assertThatCode;

import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubMergePullRequestAsyncPayloadBuilder;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubPullRequestMergeMethod;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubPullRequestReviewEvent;
import io.github.piotr_janczukowicz.github.api.reactions.GitHubReactionContent;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.wire.WireCall;
import io.github.piotr_janczukowicz.github.sdk.wire.WireSweep;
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
                get("PullRequest.refresh()", PULL, sdk -> pullRequest(sdk).refresh()),
                get(
                        "PullRequest.files()",
                        PULL + "/files",
                        sdk -> pullRequest(sdk).files().toList()),
                get(
                        "PullRequest.commits()",
                        PULL + "/commits",
                        sdk -> pullRequest(sdk).commits().toList()),
                patch(
                        "PullRequest.update().send()",
                        PULL,
                        sdk -> pullRequest(sdk).update().title("New").send()),
                patch("PullRequest.close()", PULL, sdk -> pullRequest(sdk).close()),
                patch("PullRequest.reopen()", PULL, sdk -> pullRequest(sdk).reopen()),
                put(
                        "PullRequest.merge(method)",
                        PULL + "/merge",
                        sdk -> pullRequest(sdk).merge(GitHubPullRequestMergeMethod.SQUASH)),
                put(
                        "PullRequest.merge(method, commitMessage)",
                        PULL + "/merge",
                        sdk -> pullRequest(sdk).merge(GitHubPullRequestMergeMethod.MERGE, "Merge it")),
                get(
                        "PullRequest.reviews()",
                        PULL + "/reviews",
                        sdk -> pullRequest(sdk).reviews().toList()),
                get("PullRequest.review(id)", REVIEW, sdk -> pullRequest(sdk).review(80L)),
                post(
                        "PullRequest.createReview(event)",
                        PULL + "/reviews",
                        sdk -> pullRequest(sdk).createReview(GitHubPullRequestReviewEvent.APPROVE)),
                post(
                        "PullRequest.createReview(event, body)",
                        PULL + "/reviews",
                        sdk -> pullRequest(sdk).createReview(GitHubPullRequestReviewEvent.COMMENT, "Looks fine")),
                post(
                        "PullRequest.createPendingReview(body)",
                        PULL + "/reviews",
                        sdk -> pullRequest(sdk).createPendingReview("Draft")),
                get(
                        "PullRequest.reviewComments()",
                        PULL + "/comments",
                        sdk -> pullRequest(sdk).reviewComments().toList()),
                post(
                        "PullRequest.commentOnLine(commitId, path, line, body)",
                        PULL + "/comments",
                        sdk -> pullRequest(sdk).commentOnLine("abc123", "src/Main.java", 3, "Why?")),
                get(
                        "PullRequest.reviewRequests()",
                        PULL + "/requested_reviewers",
                        sdk -> pullRequest(sdk).reviewRequests()),
                post(
                        "PullRequest.requestReviewers(logins)",
                        PULL + "/requested_reviewers",
                        sdk -> pullRequest(sdk).requestReviewers("hubot")),
                delete(
                        "PullRequest.removeReviewers(logins)",
                        PULL + "/requested_reviewers",
                        sdk -> pullRequest(sdk).removeReviewers("hubot")),
                get(
                        "PullRequest.issue()",
                        REPO + "/issues/7",
                        sdk -> pullRequest(sdk).issue()),
                get("PullRequest.diff()", PULL, sdk -> pullRequest(sdk).diff()),
                get("PullRequest.patch()", PULL, sdk -> pullRequest(sdk).patch()),
                put(
                        "PullRequest.updateBranch()",
                        PULL + "/update-branch",
                        sdk -> pullRequest(sdk).updateBranch()),
                put(
                        "PullRequest.updateBranch(expectedHeadSha)",
                        PULL + "/update-branch",
                        sdk -> pullRequest(sdk).updateBranch("abc123")),
                put(
                        "PullRequest.mergeAsync(method)",
                        PULL + "/merge-async",
                        sdk -> pullRequest(sdk).mergeAsync(GitHubPullRequestMergeMethod.REBASE)),
                put(
                        "PullRequest.mergeAsync(payload)",
                        PULL + "/merge-async",
                        sdk -> pullRequest(sdk)
                                .mergeAsync(GitHubMergePullRequestAsyncPayloadBuilder.builder()
                                        .mergeMethod(GitHubPullRequestMergeMethod.SQUASH)
                                        .build())),
                get(
                        "PullRequest.mergeAsyncResult(uuid)",
                        PULL + "/merge-async/abc-123",
                        sdk -> pullRequest(sdk).mergeAsyncResult("abc-123")),
                put("PullRequestReview.update(body)", REVIEW, sdk -> review(sdk).update("Edited")),
                post(
                        "PullRequestReview.submit(event)",
                        REVIEW + "/events",
                        sdk -> review(sdk).submit(GitHubPullRequestReviewEvent.APPROVE)),
                post(
                        "PullRequestReview.submit(event, body)",
                        REVIEW + "/events",
                        sdk -> review(sdk).submit(GitHubPullRequestReviewEvent.COMMENT, "Done")),
                put(
                        "PullRequestReview.dismiss(message)",
                        REVIEW + "/dismissals",
                        sdk -> review(sdk).dismiss("Stale")),
                delete(
                        "PullRequestReview.deletePending()",
                        REVIEW,
                        sdk -> review(sdk).deletePending()),
                get(
                        "PullRequestReview.comments()",
                        REVIEW + "/comments",
                        sdk -> review(sdk).comments().toList()),
                get("PullRequestReview.refresh()", REVIEW, sdk -> review(sdk).refresh()),
                patch(
                        "PullRequestReviewComment.update(body)",
                        COMMENT,
                        sdk -> comment(sdk).update("Edited")),
                post(
                        "PullRequestReviewComment.reply(body)",
                        PULL + "/comments/91/replies",
                        sdk -> comment(sdk).reply("Thanks")),
                post(
                        "PullRequestReviewComment.react(content)",
                        COMMENT + "/reactions",
                        sdk -> comment(sdk).react(GitHubReactionContent.HEART)),
                get(
                        "PullRequestReviewComment.reactions()",
                        COMMENT + "/reactions",
                        sdk -> comment(sdk).reactions().toList()),
                delete(
                        "PullRequestReviewComment.delete()",
                        COMMENT,
                        sdk -> comment(sdk).delete()),
                get(
                        "PullRequestReviewComment.refresh()",
                        COMMENT,
                        sdk -> comment(sdk).refresh()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) {
        assertThatCode(() -> WireSweep.run(HTTP, call)).doesNotThrowAnyException();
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
