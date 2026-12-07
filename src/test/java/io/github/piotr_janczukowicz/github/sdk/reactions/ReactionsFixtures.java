package io.github.piotr_janczukowicz.github.sdk.reactions;

import static org.mockito.Mockito.RETURNS_DEFAULTS;
import static org.mockito.Mockito.mock;

import io.github.piotr_janczukowicz.github.api.common.GitHubIssue;
import io.github.piotr_janczukowicz.github.api.common.GitHubIssueBuilder;
import io.github.piotr_janczukowicz.github.api.common.GitHubIssueState;
import io.github.piotr_janczukowicz.github.api.common.GitHubSimpleUser;
import io.github.piotr_janczukowicz.github.api.reactions.GitHubReaction;
import io.github.piotr_janczukowicz.github.api.reactions.GitHubReactionBuilder;
import io.github.piotr_janczukowicz.github.api.reactions.GitHubReactionContent;
import java.time.Instant;
import java.util.List;

final class ReactionsFixtures {

    private ReactionsFixtures() {
        throw new UnsupportedOperationException("Utility class");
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

    private static final String API = "https://api.github.com/repos/octocat/hello-world/issues/42";

    private static final Instant CREATED_AT = Instant.parse("2026-01-02T03:04:05Z");

    private static GitHubSimpleUser simpleUser() {
        return mock(
                GitHubSimpleUser.class,
                invocation -> "login".equals(invocation.getMethod().getName())
                        ? "octocat"
                        : RETURNS_DEFAULTS.answer(invocation));
    }
}
