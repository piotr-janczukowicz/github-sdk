package io.github.piotr_janczukowicz.github.sdk.checks;

import static org.mockito.Mockito.RETURNS_DEFAULTS;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;

import io.github.piotr_janczukowicz.github.api.checks.GitHubCheckRun;
import io.github.piotr_janczukowicz.github.api.checks.GitHubCheckRunBuilder;
import io.github.piotr_janczukowicz.github.api.checks.GitHubCheckRunConclusion;
import io.github.piotr_janczukowicz.github.api.checks.GitHubCheckRunOutput;
import io.github.piotr_janczukowicz.github.api.checks.GitHubCheckRunStatus;
import io.github.piotr_janczukowicz.github.api.checks.GitHubCheckSuite;
import io.github.piotr_janczukowicz.github.api.commits.GitHubCombinedCommitStatus;
import io.github.piotr_janczukowicz.github.api.commits.GitHubCombinedCommitStatusBuilder;
import io.github.piotr_janczukowicz.github.api.commits.GitHubCombinedCommitStatusState;
import io.github.piotr_janczukowicz.github.api.commits.GitHubCommitStatus;
import io.github.piotr_janczukowicz.github.api.commits.GitHubCommitStatusBuilder;
import io.github.piotr_janczukowicz.github.api.commits.GitHubCommitStatusState;
import io.github.piotr_janczukowicz.github.api.commits.GitHubSimpleCommitStatus;
import io.github.piotr_janczukowicz.github.api.common.GitHubCheckSuiteConclusion;
import io.github.piotr_janczukowicz.github.api.common.GitHubCheckSuiteStatus;
import io.github.piotr_janczukowicz.github.api.common.GitHubCommit;
import io.github.piotr_janczukowicz.github.api.common.GitHubCommitBuilder;
import io.github.piotr_janczukowicz.github.api.common.GitHubCommitDetail;
import io.github.piotr_janczukowicz.github.api.common.GitHubMinimalRepository;
import io.github.piotr_janczukowicz.github.api.common.GitHubSimpleUser;
import java.time.Instant;
import java.util.List;

final class ChecksFixtures {

    private ChecksFixtures() {
        throw new UnsupportedOperationException("Utility class");
    }

    static final long CHECK_RUN_ID = 5005L;

    static final String SHA = "abc123";

    private static final String API = "https://api.github.com/repos/octocat/hello-world";

    static GitHubCheckRun checkRun() {
        return GitHubCheckRunBuilder.builder()
                .id(CHECK_RUN_ID)
                .headSha(SHA)
                .nodeId("CR_kwDOA")
                .url(API + "/check-runs/5005")
                .detailsUrl("https://ci.example.com/run/5005")
                .status(GitHubCheckRunStatus.COMPLETED)
                .conclusion(GitHubCheckRunConclusion.SUCCESS)
                .output(mock(GitHubCheckRunOutput.class))
                .name("build")
                .pullRequests(List.of())
                .build();
    }

    static GitHubCheckRun checkRunWith(final GitHubCheckRunStatus status, final GitHubCheckRunConclusion conclusion) {
        return GitHubCheckRunBuilder.builder(checkRun())
                .status(status)
                .conclusion(conclusion)
                .build();
    }

    static GitHubCommitStatus commitStatus() {
        return GitHubCommitStatusBuilder.builder()
                .url(API + "/statuses/abc123")
                .id(6006L)
                .nodeId("SC_kwDOA")
                .state(GitHubCommitStatusState.SUCCESS)
                .description("Build passed")
                .targetUrl("https://ci.example.com/build/1")
                .context("ci/build")
                .createdAt(Instant.parse("2026-02-03T04:05:06Z"))
                .updatedAt(Instant.parse("2026-02-03T04:05:06Z"))
                .creator(simpleUser())
                .build();
    }

    static GitHubCombinedCommitStatus combinedStatus(final GitHubCombinedCommitStatusState state) {
        return GitHubCombinedCommitStatusBuilder.builder()
                .state(state)
                .statuses(List.of(mock(GitHubSimpleCommitStatus.class)))
                .sha(SHA)
                .totalCount(1)
                .repository(mock(GitHubMinimalRepository.class))
                .commitUrl(API + "/commits/abc123")
                .url(API + "/commits/abc123/status")
                .build();
    }

    static GitHubCheckSuite checkSuite() {
        return checkSuiteWith("main", GitHubCheckSuiteStatus.COMPLETED, GitHubCheckSuiteConclusion.SUCCESS);
    }

    static GitHubCheckSuite checkSuiteWith(
            final String branch, final GitHubCheckSuiteStatus status, final GitHubCheckSuiteConclusion conclusion) {
        final GitHubCheckSuite suite = mock(GitHubCheckSuite.class);
        lenient().when(suite.id()).thenReturn(SUITE_ID);
        lenient().when(suite.headSha()).thenReturn(EXTRAS_SHA);
        lenient().when(suite.headBranch()).thenReturn(branch);
        lenient().when(suite.status()).thenReturn(status);
        lenient().when(suite.conclusion()).thenReturn(conclusion);
        return suite;
    }

    static final String EXTRAS_SHA = "a".repeat(40);

    static final long SUITE_ID = 21L;

    static GitHubCommit commit() {
        final GitHubCommitDetail detail = mock(GitHubCommitDetail.class);
        lenient().when(detail.message()).thenReturn("Fix the bug");
        return GitHubCommitBuilder.builder()
                .url(API + "/commits/abc123")
                .sha("abc123")
                .nodeId("C_kwDOA")
                .htmlUrl("https://github.com/octocat/hello-world/commit/abc123")
                .commentsUrl(API + "/commits/abc123/comments")
                .commit(detail)
                .parents(List.of())
                .build();
    }

    private static GitHubSimpleUser simpleUser() {
        return mock(
                GitHubSimpleUser.class,
                invocation -> "login".equals(invocation.getMethod().getName())
                        ? "octocat"
                        : RETURNS_DEFAULTS.answer(invocation));
    }
}
