package io.github.piotr_janczukowicz.github.sdk.content;

import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;

import io.github.piotr_janczukowicz.github.api.branches.GitHubBranchProtection;
import io.github.piotr_janczukowicz.github.api.branches.GitHubBranchProtectionSetting;
import io.github.piotr_janczukowicz.github.api.branches.GitHubBranchRestrictionPolicy;
import io.github.piotr_janczukowicz.github.api.branches.GitHubProtectedBranchRequiredStatusCheck;
import java.io.IOException;
import java.util.Optional;
import java.util.OptionalInt;
import org.jspecify.annotations.Nullable;

/**
 * The protection rule of a {@link Branch}, as GitHub returned it. The object is immutable, and {@link #response()}
 * gives the complete response for every field the accessors here do not cover. Change a rule with
 * {@link Branch#updateProtection()}.
 */
public final class BranchProtection {

    private final Branch branch;
    private final GitHubBranchProtection response;

    /**
     * Wraps a response. Applications normally get this object from the object that owns it; call the constructor only
     * to wrap a response that was loaded some other way.
     *
     * @param branch the branch the object belongs to
     * @param response the response record the object is built from
     * @throws NullPointerException if an argument is {@code null}
     */
    public BranchProtection(final Branch branch, final GitHubBranchProtection response) {
        this.branch = requireNonNull(branch, "branch");
        this.response = requireNonNull(response, "response");
    }

    /**
     * Returns the branch the rule protects.
     *
     * @return the branch
     */
    public Branch branch() {
        return branch;
    }

    /**
     * Tells whether the rule also applies to administrators.
     *
     * @return {@code true} when administrators are subject to the rule
     */
    public boolean isEnforcedForAdmins() {
        return response.enforceAdmins() != null && response.enforceAdmins().enabled();
    }

    /**
     * Returns the number of approving reviews a pull request needs before it can be merged.
     *
     * @return the number, or empty when the rule does not require reviews
     */
    public OptionalInt requiredApprovals() {
        if (response.requiredPullRequestReviews() == null
                || response.requiredPullRequestReviews().requiredApprovingReviewCount() == null) {
            return OptionalInt.empty();
        }
        return OptionalInt.of(response.requiredPullRequestReviews().requiredApprovingReviewCount());
    }

    /**
     * Tells whether merge commits are refused, so the history stays linear.
     *
     * @return {@code true} when a linear history is required
     */
    public boolean isLinearHistoryRequired() {
        return isEnabled(response.requiredLinearHistory());
    }

    /**
     * Tells whether force pushes are allowed.
     *
     * @return {@code true} when everyone with push access may force push
     */
    public boolean allowsForcePushes() {
        return isEnabled(response.allowForcePushes());
    }

    /**
     * Tells whether the branch may be deleted.
     *
     * @return {@code true} when deleting is allowed
     */
    public boolean allowsDeletions() {
        return isEnabled(response.allowDeletions());
    }

    /**
     * Loads the rule again ({@code GET /repos/{owner}/{repo}/branches/{branch}/protection}). This object is not
     * changed.
     *
     * @return the rule as GitHub holds it now
     * @throws IOException if the transport fails
     * @throws IllegalStateException if the branch has no rule any more
     */
    public BranchProtection refresh() throws IOException {
        return branch.protection()
                .orElseThrow(() -> new IllegalStateException("Branch " + branch.name() + " has no protection"));
    }

    /**
     * Returns the required status checks.
     *
     * @return the required status checks, or empty when the rule has none
     */
    public Optional<GitHubProtectedBranchRequiredStatusCheck> requiredStatusChecks() {
        return Optional.ofNullable(response.requiredStatusChecks());
    }

    /**
     * Returns the push restrictions.
     *
     * @return the push restrictions, or empty when the rule has none
     */
    public Optional<GitHubBranchRestrictionPolicy> restrictions() {
        return Optional.ofNullable(response.restrictions());
    }

    /**
     * Tells whether new commits dismiss approving reviews that became stale.
     *
     * @return {@code true} when new commits dismiss approving reviews that became stale
     */
    public boolean isStaleReviewDismissed() {
        return response.requiredPullRequestReviews() != null
                && response.requiredPullRequestReviews().dismissStaleReviews();
    }

    /**
     * Tells whether a review from a code owner is required.
     *
     * @return {@code true} when a review from a code owner is required
     */
    public boolean isCodeOwnerReviewRequired() {
        return response.requiredPullRequestReviews() != null
                && response.requiredPullRequestReviews().requireCodeOwnerReviews();
    }

    /**
     * Tells whether the most recent push must be approved by someone other than its pusher.
     *
     * @return {@code true} when the most recent push must be approved by someone other than its pusher
     */
    public boolean isLastPushApprovalRequired() {
        return response.requiredPullRequestReviews() != null
                && Boolean.TRUE.equals(response.requiredPullRequestReviews().requireLastPushApproval());
    }

    /**
     * Tells whether creating a matching branch is refused.
     *
     * @return {@code true} when creating a matching branch is refused
     */
    public boolean blocksCreations() {
        return isEnabled(response.blockCreations());
    }

    /**
     * Tells whether every review conversation must be resolved before merging.
     *
     * @return {@code true} when every review conversation must be resolved before merging
     */
    public boolean isConversationResolutionRequired() {
        return isEnabled(response.requiredConversationResolution());
    }

    /**
     * Tells whether the branch is read-only.
     *
     * @return {@code true} when the branch is read-only
     */
    public boolean isLocked() {
        return isEnabled(response.lockBranch());
    }

    /**
     * Tells whether forks may sync the branch.
     *
     * @return {@code true} when forks may sync the branch
     */
    public boolean allowsForkSyncing() {
        return isEnabled(response.allowForkSyncing());
    }

    /**
     * Returns the complete response this object was built from.
     *
     * @return the response record
     */
    public GitHubBranchProtection response() {
        return response;
    }

    private static boolean isEnabled(@Nullable final GitHubBranchProtectionSetting setting) {
        return setting != null && Boolean.TRUE.equals(setting.enabled());
    }
}
