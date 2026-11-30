package io.github.piotr_janczukowicz.github.sdk.content;

import static org.mockito.Mockito.RETURNS_DEFAULTS;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;

import io.github.piotr_janczukowicz.github.api.branches.GitHubBranchProtection;
import io.github.piotr_janczukowicz.github.api.branches.GitHubBranchWithProtection;
import io.github.piotr_janczukowicz.github.api.branches.GitHubBranchWithProtectionBuilder;
import io.github.piotr_janczukowicz.github.api.branches.GitHubBranchWithProtectionLinks;
import io.github.piotr_janczukowicz.github.api.checks.GitHubCheckRun;
import io.github.piotr_janczukowicz.github.api.checks.GitHubCheckRunBuilder;
import io.github.piotr_janczukowicz.github.api.checks.GitHubCheckRunConclusion;
import io.github.piotr_janczukowicz.github.api.checks.GitHubCheckRunOutput;
import io.github.piotr_janczukowicz.github.api.checks.GitHubCheckRunStatus;
import io.github.piotr_janczukowicz.github.api.commits.GitHubCombinedCommitStatus;
import io.github.piotr_janczukowicz.github.api.commits.GitHubCombinedCommitStatusBuilder;
import io.github.piotr_janczukowicz.github.api.commits.GitHubCombinedCommitStatusState;
import io.github.piotr_janczukowicz.github.api.commits.GitHubCommitStatus;
import io.github.piotr_janczukowicz.github.api.commits.GitHubCommitStatusBuilder;
import io.github.piotr_janczukowicz.github.api.commits.GitHubCommitStatusState;
import io.github.piotr_janczukowicz.github.api.commits.GitHubSimpleCommitStatus;
import io.github.piotr_janczukowicz.github.api.common.GitHubCommit;
import io.github.piotr_janczukowicz.github.api.common.GitHubCommitBuilder;
import io.github.piotr_janczukowicz.github.api.common.GitHubCommitDetail;
import io.github.piotr_janczukowicz.github.api.common.GitHubLabel;
import io.github.piotr_janczukowicz.github.api.common.GitHubLabelBuilder;
import io.github.piotr_janczukowicz.github.api.common.GitHubMilestone;
import io.github.piotr_janczukowicz.github.api.common.GitHubMilestoneBuilder;
import io.github.piotr_janczukowicz.github.api.common.GitHubMilestoneState;
import io.github.piotr_janczukowicz.github.api.common.GitHubMinimalRepository;
import io.github.piotr_janczukowicz.github.api.common.GitHubRelease;
import io.github.piotr_janczukowicz.github.api.common.GitHubReleaseAsset;
import io.github.piotr_janczukowicz.github.api.common.GitHubReleaseAssetBuilder;
import io.github.piotr_janczukowicz.github.api.common.GitHubReleaseAssetState;
import io.github.piotr_janczukowicz.github.api.common.GitHubReleaseBuilder;
import io.github.piotr_janczukowicz.github.api.common.GitHubSimpleUser;
import io.github.piotr_janczukowicz.github.api.common.GitHubWebhookConfig;
import io.github.piotr_janczukowicz.github.api.reactions.GitHubReaction;
import io.github.piotr_janczukowicz.github.api.reactions.GitHubReactionBuilder;
import io.github.piotr_janczukowicz.github.api.reactions.GitHubReactionContent;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubContentFile;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubContentFileBuilder;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubContentFileType;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubContentLinks;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubHook;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubHookBuilder;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubHookResponse;
import java.time.Instant;
import java.util.List;

final class RepositoryContentFixtures {

    private RepositoryContentFixtures() {
        throw new UnsupportedOperationException("Utility class");
    }

    private static final String API = "https://api.github.com/repos/octocat/hello-world";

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

    static GitHubContentFile contentFile(final String encoding, final String content) {
        return GitHubContentFileBuilder.builder()
                .type(GitHubContentFileType.FILE)
                .encoding(encoding)
                .size(5)
                .name("README.md")
                .path("docs/README.md")
                .content(content)
                .sha("blob123")
                .url(API + "/contents/docs/README.md")
                .links(mock(GitHubContentLinks.class))
                .build();
    }

    static GitHubLabel label() {
        return GitHubLabelBuilder.builder()
                .id(4004L)
                .nodeId("LA_kwDOA")
                .url(API + "/labels/bug")
                .name("bug")
                .color("d73a4a")
                .isDefault(true)
                .build();
    }

    static GitHubMilestone milestone() {
        final Instant at = Instant.parse("2026-04-05T06:07:08Z");
        return GitHubMilestoneBuilder.builder()
                .url(API + "/milestones/3")
                .htmlUrl("https://github.com/octocat/hello-world/milestone/3")
                .labelsUrl(API + "/milestones/3/labels")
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

    static GitHubHook webhook() {
        final Instant at = Instant.parse("2026-05-06T07:08:09Z");
        return GitHubHookBuilder.builder()
                .type("Repository")
                .id(7007L)
                .name("web")
                .active(true)
                .events(List.of("push"))
                .config(new GitHubWebhookConfig("https://example.com/hook", "json", null, null))
                .updatedAt(at)
                .createdAt(at)
                .url(API + "/hooks/7007")
                .testUrl(API + "/hooks/7007/test")
                .pingUrl(API + "/hooks/7007/pings")
                .lastResponse(mock(GitHubHookResponse.class))
                .build();
    }

    static GitHubReleaseAsset releaseAsset() {
        return GitHubReleaseAssetBuilder.builder()
                .url(API + "/releases/assets/77")
                .browserDownloadUrl("https://github.com/octocat/hello-world/releases/download/v1.0.0/app.zip")
                .id(77L)
                .nodeId("RA_kwDOA")
                .name("app.zip")
                .state(GitHubReleaseAssetState.UPLOADED)
                .contentType("application/zip")
                .size(1024L)
                .downloadCount(3)
                .createdAt(Instant.parse("2026-03-04T05:06:07Z"))
                .updatedAt(Instant.parse("2026-03-04T05:06:07Z"))
                .build();
    }

    static GitHubRelease release() {
        return GitHubReleaseBuilder.builder()
                .url(API + "/releases/9009")
                .htmlUrl("https://github.com/octocat/hello-world/releases/tag/v1.0.0")
                .assetsUrl(API + "/releases/9009/assets")
                .uploadUrl(API + "/releases/9009/assets{?name,label}")
                .id(9009L)
                .nodeId("RE_kwDOA")
                .tagName("v1.0.0")
                .targetCommitish("main")
                .draft(false)
                .prerelease(false)
                .createdAt(Instant.parse("2026-03-04T05:06:07Z"))
                .author(simpleUser())
                .assets(List.of())
                .build();
    }

    static GitHubBranchWithProtection branch() {
        return GitHubBranchWithProtectionBuilder.builder()
                .name("main")
                .commit(commit())
                .links(mock(GitHubBranchWithProtectionLinks.class))
                .isProtected(false)
                .protection(mock(GitHubBranchProtection.class))
                .protectionUrl(API + "/branches/main/protection")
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

    static final String SHA = "abc123";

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

    static final long CHECK_RUN_ID = 5005L;

    private static GitHubSimpleUser simpleUser() {
        return mock(
                GitHubSimpleUser.class,
                invocation -> "login".equals(invocation.getMethod().getName())
                        ? "octocat"
                        : RETURNS_DEFAULTS.answer(invocation));
    }
}
