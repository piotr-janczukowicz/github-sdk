package io.github.piotr_janczukowicz.github.sdk.issues;

import static org.mockito.Mockito.RETURNS_DEFAULTS;
import static org.mockito.Mockito.mock;

import io.github.piotr_janczukowicz.github.api.common.GitHubIssue;
import io.github.piotr_janczukowicz.github.api.common.GitHubIssueBuilder;
import io.github.piotr_janczukowicz.github.api.common.GitHubIssueComment;
import io.github.piotr_janczukowicz.github.api.common.GitHubIssueCommentBuilder;
import io.github.piotr_janczukowicz.github.api.common.GitHubIssueState;
import io.github.piotr_janczukowicz.github.api.common.GitHubLabel;
import io.github.piotr_janczukowicz.github.api.common.GitHubLabelBuilder;
import io.github.piotr_janczukowicz.github.api.common.GitHubMilestone;
import io.github.piotr_janczukowicz.github.api.common.GitHubMilestoneBuilder;
import io.github.piotr_janczukowicz.github.api.common.GitHubMilestoneState;
import io.github.piotr_janczukowicz.github.api.common.GitHubSimpleUser;
import io.github.piotr_janczukowicz.github.api.reactions.GitHubReaction;
import io.github.piotr_janczukowicz.github.api.reactions.GitHubReactionBuilder;
import io.github.piotr_janczukowicz.github.api.reactions.GitHubReactionContent;
import java.time.Instant;
import java.util.List;

final class IssuesFixtures {

    private IssuesFixtures() {
        throw new UnsupportedOperationException("Utility class");
    }

    private static final String API = "https://api.github.com/repos/octocat/hello-world/issues/42";

    private static final Instant CREATED_AT = Instant.parse("2026-01-02T03:04:05Z");

    static GitHubIssue issue() {
        return GitHubIssueBuilder.builder()
                .url(API)
                .repositoryUrl("https://api.github.com/repos/octocat/hello-world")
                .labelsUrl(API + "/labels{/name}")
                .commentsUrl(API + "/comments")
                .eventsUrl(API + "/events")
                .htmlUrl("https://github.com/octocat/hello-world/issues/42")
                .id(1001L)
                .nodeId("I_kwDOA")
                .number(42)
                .title("Found a bug")
                .locked(false)
                .labels(List.of())
                .state(GitHubIssueState.OPEN)
                .comments(0)
                .createdAt(CREATED_AT)
                .updatedAt(CREATED_AT)
                .build();
    }

    static GitHubIssueComment issueComment() {
        return GitHubIssueCommentBuilder.builder()
                .id(2002L)
                .nodeId("IC_kwDOA")
                .url("https://api.github.com/repos/octocat/hello-world/issues/comments/2002")
                .body("First comment")
                .htmlUrl("https://github.com/octocat/hello-world/issues/42#issuecomment-2002")
                .createdAt(CREATED_AT)
                .updatedAt(CREATED_AT)
                .issueUrl(API)
                .build();
    }

    static final long REACTION_ID = 7007L;

    static GitHubReaction reaction() {
        return GitHubReactionBuilder.builder()
                .id(REACTION_ID)
                .nodeId("REA_kwDOA")
                .user(simpleUser())
                .content(GitHubReactionContent.HEART)
                .createdAt(Instant.parse("2026-02-03T04:05:06Z"))
                .build();
    }

    static GitHubMilestone milestone() {
        final Instant at = Instant.parse("2026-04-05T06:07:08Z");
        return GitHubMilestoneBuilder.builder()
                .url(REPOSITORY_CONTENT_API + "/milestones/3")
                .htmlUrl("https://github.com/octocat/hello-world/milestone/3")
                .labelsUrl(REPOSITORY_CONTENT_API + "/milestones/3/labels")
                .id(5005L)
                .nodeId("MI_kwDOA")
                .number(3)
                .state(GitHubMilestoneState.OPEN)
                .title("v1.0")
                .openIssues(2)
                .closedIssues(1)
                .createdAt(at)
                .updatedAt(at)
                .build();
    }

    static GitHubLabel label() {
        return GitHubLabelBuilder.builder()
                .id(4004L)
                .nodeId("LA_kwDOA")
                .url(REPOSITORY_CONTENT_API + "/labels/bug")
                .name("bug")
                .color("d73a4a")
                .isDefault(true)
                .build();
    }

    private static final String REPOSITORY_CONTENT_API = "https://api.github.com/repos/octocat/hello-world";

    private static GitHubSimpleUser simpleUser() {
        return mock(
                GitHubSimpleUser.class,
                invocation -> "login".equals(invocation.getMethod().getName())
                        ? "octocat"
                        : RETURNS_DEFAULTS.answer(invocation));
    }
}
