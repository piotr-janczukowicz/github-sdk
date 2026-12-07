package io.github.piotr_janczukowicz.github.sdk.pulls;

import static org.mockito.Mockito.RETURNS_DEFAULTS;
import static org.mockito.Mockito.mock;

import io.github.piotr_janczukowicz.github.api.common.GitHubAuthorAssociation;
import io.github.piotr_janczukowicz.github.api.common.GitHubIssue;
import io.github.piotr_janczukowicz.github.api.common.GitHubIssueBuilder;
import io.github.piotr_janczukowicz.github.api.common.GitHubIssueState;
import io.github.piotr_janczukowicz.github.api.common.GitHubPullRequestBranchRef;
import io.github.piotr_janczukowicz.github.api.common.GitHubPullRequestSimpleLinks;
import io.github.piotr_janczukowicz.github.api.common.GitHubPullRequestUpdateState;
import io.github.piotr_janczukowicz.github.api.common.GitHubSimpleUser;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubPullRequest;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubPullRequestBuilder;
import io.github.piotr_janczukowicz.github.api.reactions.GitHubReaction;
import io.github.piotr_janczukowicz.github.api.reactions.GitHubReactionBuilder;
import io.github.piotr_janczukowicz.github.api.reactions.GitHubReactionContent;
import java.time.Instant;
import java.util.List;

final class PullRequestsFixtures {

    private PullRequestsFixtures() {
        throw new UnsupportedOperationException("Utility class");
    }

    private static final String API = "https://api.github.com/repos/octocat/hello-world/pulls/7";

    private static final Instant CREATED_AT = Instant.parse("2026-02-03T04:05:06Z");

    static GitHubPullRequest pullRequest() {
        return GitHubPullRequestBuilder.builder()
                .url(API)
                .id(3003L)
                .nodeId("PR_kwDOA")
                .htmlUrl("https://github.com/octocat/hello-world/pull/7")
                .diffUrl("https://github.com/octocat/hello-world/pull/7.diff")
                .patchUrl("https://github.com/octocat/hello-world/pull/7.patch")
                .issueUrl("https://api.github.com/repos/octocat/hello-world/issues/7")
                .commitsUrl(API + "/commits")
                .reviewCommentsUrl(API + "/comments")
                .reviewCommentUrl(API + "/comments{/number}")
                .commentsUrl("https://api.github.com/repos/octocat/hello-world/issues/7/comments")
                .statusesUrl("https://api.github.com/repos/octocat/hello-world/statuses/abc123")
                .number(7)
                .state(GitHubPullRequestUpdateState.OPEN)
                .locked(false)
                .title("Add feature")
                .user(author())
                .labels(List.of())
                .createdAt(CREATED_AT)
                .updatedAt(CREATED_AT)
                .head(mock(GitHubPullRequestBranchRef.class))
                .base(mock(GitHubPullRequestBranchRef.class))
                .links(mock(GitHubPullRequestSimpleLinks.class))
                .authorAssociation(GitHubAuthorAssociation.COLLABORATOR)
                .merged(false)
                .mergeableState("clean")
                .comments(0)
                .reviewComments(0)
                .maintainerCanModify(true)
                .commits(1)
                .additions(1)
                .deletions(0)
                .changedFiles(1)
                .build();
    }

    static GitHubReaction reaction() {
        return GitHubReactionBuilder.builder()
                .id(REACTION_ID)
                .nodeId("REA_kwDOA")
                .user(author())
                .content(GitHubReactionContent.HEART)
                .createdAt(Instant.parse("2026-02-03T04:05:06Z"))
                .build();
    }

    static final long REACTION_ID = 7007L;

    static GitHubIssue issue() {
        return GitHubIssueBuilder.builder()
                .url(ISSUES_API)
                .repositoryUrl("https://api.github.com/repos/octocat/hello-world")
                .labelsUrl(ISSUES_API + "/labels{/name}")
                .commentsUrl(ISSUES_API + "/comments")
                .eventsUrl(ISSUES_API + "/events")
                .htmlUrl("https://github.com/octocat/hello-world/issues/42")
                .id(1001L)
                .nodeId("I_kwDOA")
                .number(42)
                .title("Found a bug")
                .locked(false)
                .labels(List.of())
                .state(GitHubIssueState.OPEN)
                .comments(0)
                .createdAt(ISSUES_CREATED_AT)
                .updatedAt(ISSUES_CREATED_AT)
                .build();
    }

    private static final String ISSUES_API = "https://api.github.com/repos/octocat/hello-world/issues/42";

    private static final Instant ISSUES_CREATED_AT = Instant.parse("2026-01-02T03:04:05Z");

    private static GitHubSimpleUser author() {
        return mock(
                GitHubSimpleUser.class,
                invocation -> "login".equals(invocation.getMethod().getName())
                        ? "octocat"
                        : RETURNS_DEFAULTS.answer(invocation));
    }
}
