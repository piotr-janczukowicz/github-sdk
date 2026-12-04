package io.github.piotr_janczukowicz.github.sdk.git;

import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;

import io.github.piotr_janczukowicz.github.api.commits.GitHubCommitComparison;
import io.github.piotr_janczukowicz.github.api.commits.GitHubCommitComparisonStatus;
import io.github.piotr_janczukowicz.github.api.common.GitHubCommit;
import io.github.piotr_janczukowicz.github.api.common.GitHubCommitBuilder;
import io.github.piotr_janczukowicz.github.api.common.GitHubCommitDetail;
import io.github.piotr_janczukowicz.github.api.common.GitHubDiffEntry;
import io.github.piotr_janczukowicz.github.api.gitdatabase.GitHubGitRef;
import io.github.piotr_janczukowicz.github.api.gitdatabase.GitHubGitRefObject;
import java.util.List;

final class GitFixtures {

    private GitFixtures() {
        throw new UnsupportedOperationException("Utility class");
    }

    static final String SHA = "a".repeat(40);

    static final String NEW_SHA = "d".repeat(40);

    private static final String API = "https://api.github.com/repos/octocat/hello-world/git/refs/heads/main";

    static GitHubGitRef ref() {
        return refWith("refs/heads/main", SHA);
    }

    static GitHubGitRef refWith(final String name, final String sha) {
        return new GitHubGitRef(name, "REF_kwDOA", API, new GitHubGitRefObject("commit", sha, API));
    }

    static GitHubCommitComparison comparison() {
        final GitHubCommitComparison comparison = mock(GitHubCommitComparison.class);
        final List<GitHubCommit> commits = List.of(GitFixtures.commit());
        final List<GitHubDiffEntry> files = List.of(mock(GitHubDiffEntry.class));
        lenient().when(comparison.status()).thenReturn(GitHubCommitComparisonStatus.AHEAD);
        lenient().when(comparison.aheadBy()).thenReturn(2);
        lenient().when(comparison.behindBy()).thenReturn(0);
        lenient().when(comparison.totalCommits()).thenReturn(2);
        lenient().when(comparison.commits()).thenReturn(commits);
        lenient().when(comparison.files()).thenReturn(files);
        return comparison;
    }

    static GitHubCommit commit() {
        final GitHubCommitDetail detail = mock(GitHubCommitDetail.class);
        lenient().when(detail.message()).thenReturn("Fix the bug");
        return GitHubCommitBuilder.builder()
                .url(REPOSITORY_CONTENT_API + "/commits/abc123")
                .sha("abc123")
                .nodeId("C_kwDOA")
                .htmlUrl("https://github.com/octocat/hello-world/commit/abc123")
                .commentsUrl(REPOSITORY_CONTENT_API + "/commits/abc123/comments")
                .commit(detail)
                .parents(List.of())
                .build();
    }

    private static final String REPOSITORY_CONTENT_API = "https://api.github.com/repos/octocat/hello-world";
}
