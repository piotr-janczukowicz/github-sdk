package io.github.piotr_janczukowicz.github.sdk.pulls;

import static org.mockito.Mockito.RETURNS_DEFAULTS;
import static org.mockito.Mockito.mock;

import io.github.piotr_janczukowicz.github.api.common.GitHubAuthorAssociation;
import io.github.piotr_janczukowicz.github.api.common.GitHubPullRequestReviewComment;
import io.github.piotr_janczukowicz.github.api.common.GitHubPullRequestReviewCommentBuilder;
import io.github.piotr_janczukowicz.github.api.common.GitHubPullRequestReviewCommentLinks;
import io.github.piotr_janczukowicz.github.api.common.GitHubSimpleUser;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubPullRequestReview;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubPullRequestReviewBuilder;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubPullRequestReviewLinks;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubPullRequestReviewState;
import java.time.Instant;

final class ReviewsFixtures {

    private ReviewsFixtures() {
        throw new UnsupportedOperationException("Utility class");
    }

    static final long REVIEW_ID = 80L;

    static final long COMMENT_ID = 91L;

    private static final String API = "https://api.github.com/repos/octocat/hello-world/pulls/7";

    private static final Instant CREATED_AT = Instant.parse("2026-02-03T04:05:06Z");

    static GitHubPullRequestReview review() {
        return GitHubPullRequestReviewBuilder.builder()
                .id(REVIEW_ID)
                .nodeId("PRR_kwDOA")
                .user(author())
                .body("Looks good")
                .state(GitHubPullRequestReviewState.APPROVED)
                .htmlUrl("https://github.com/octocat/hello-world/pull/7#pullrequestreview-80")
                .pullRequestUrl(API)
                .links(mock(GitHubPullRequestReviewLinks.class))
                .submittedAt(CREATED_AT)
                .commitId("abc123")
                .authorAssociation(GitHubAuthorAssociation.COLLABORATOR)
                .build();
    }

    static GitHubPullRequestReview reviewInState(final GitHubPullRequestReviewState state) {
        return GitHubPullRequestReviewBuilder.builder(review()).state(state).build();
    }

    static GitHubPullRequestReviewComment comment() {
        return GitHubPullRequestReviewCommentBuilder.builder()
                .url(API + "/comments/91")
                .pullRequestReviewId(REVIEW_ID)
                .id(COMMENT_ID)
                .nodeId("PRRC_kwDOA")
                .diffHunk("@@ -1 +1 @@")
                .path("src/Main.java")
                .commitId("abc123")
                .originalCommitId("abc123")
                .user(author())
                .body("Rename this")
                .createdAt(CREATED_AT)
                .updatedAt(CREATED_AT)
                .htmlUrl("https://github.com/octocat/hello-world/pull/7#discussion_r91")
                .pullRequestUrl(API)
                .authorAssociation(GitHubAuthorAssociation.COLLABORATOR)
                .links(mock(GitHubPullRequestReviewCommentLinks.class))
                .line(12)
                .build();
    }

    private static GitHubSimpleUser author() {
        return mock(
                GitHubSimpleUser.class,
                invocation -> "login".equals(invocation.getMethod().getName())
                        ? "octocat"
                        : RETURNS_DEFAULTS.answer(invocation));
    }
}
