package io.github.piotr_janczukowicz.github.sdk.content;

import io.github.piotr_janczukowicz.github.api.branches.GitHubBranchProtection;
import io.github.piotr_janczukowicz.github.api.branches.GitHubBranchProtectionBuilder;
import io.github.piotr_janczukowicz.github.api.branches.GitHubBranchProtectionSetting;
import io.github.piotr_janczukowicz.github.api.branches.GitHubProtectedBranchAdminEnforced;
import io.github.piotr_janczukowicz.github.api.branches.GitHubProtectedBranchPullRequestReview;
import io.github.piotr_janczukowicz.github.api.branches.GitHubProtectedBranchPullRequestReviewBuilder;

final class ProtectionFixtures {

    private ProtectionFixtures() {
        throw new UnsupportedOperationException("Utility class");
    }

    static final int APPROVALS = 2;

    private static final String URL = "https://api.github.com/repos/octocat/hello-world/branches/main/protection";

    static GitHubBranchProtection protection() {
        return GitHubBranchProtectionBuilder.builder()
                .url(URL)
                .enforceAdmins(new GitHubProtectedBranchAdminEnforced(URL + "/enforce_admins", true))
                .requiredPullRequestReviews(reviews())
                .requiredLinearHistory(new GitHubBranchProtectionSetting(true))
                .allowForcePushes(new GitHubBranchProtectionSetting(false))
                .allowDeletions(new GitHubBranchProtectionSetting(true))
                .build();
    }

    static GitHubBranchProtection bareProtection() {
        return GitHubBranchProtectionBuilder.builder().url(URL).build();
    }

    static GitHubBranchProtection protectionWithoutApprovalCount() {
        return GitHubBranchProtectionBuilder.builder(protection())
                .requiredPullRequestReviews(GitHubProtectedBranchPullRequestReviewBuilder.builder()
                        .url(URL + "/required_pull_request_reviews")
                        .build())
                .build();
    }

    private static GitHubProtectedBranchPullRequestReview reviews() {
        return GitHubProtectedBranchPullRequestReviewBuilder.builder()
                .url(URL + "/required_pull_request_reviews")
                .requiredApprovingReviewCount(APPROVALS)
                .build();
    }
}
