package io.github.piotr_janczukowicz.github.sdk.content;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.github.api.branches.GitHubBranchProtection;
import io.github.piotr_janczukowicz.github.api.branches.GitHubBranchRestrictionPolicy;
import io.github.piotr_janczukowicz.github.api.branches.GitHubProtectedBranchRequiredStatusCheck;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import org.junit.jupiter.api.Test;

@UnitTest
class BranchProtectionFieldsTest {

    private static BranchProtection sut(final GitHubBranchProtection response) {
        return new BranchProtection(mock(Branch.class), response);
    }

    @Test
    void requiredStatusChecks_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitHubBranchProtection response = mock(GitHubBranchProtection.class);
        final GitHubProtectedBranchRequiredStatusCheck value = mock(GitHubProtectedBranchRequiredStatusCheck.class);
        when(response.requiredStatusChecks()).thenReturn(value);
        assertThat(sut(response).requiredStatusChecks()).contains(value);
    }

    @Test
    void requiredStatusChecks_shouldBeEmpty_whenTheResponseHasNone() {
        final GitHubBranchProtection response = mock(GitHubBranchProtection.class);
        when(response.requiredStatusChecks()).thenReturn(null);
        assertThat(sut(response).requiredStatusChecks()).isEmpty();
    }

    @Test
    void restrictions_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitHubBranchProtection response = mock(GitHubBranchProtection.class);
        final GitHubBranchRestrictionPolicy value = mock(GitHubBranchRestrictionPolicy.class);
        when(response.restrictions()).thenReturn(value);
        assertThat(sut(response).restrictions()).contains(value);
    }

    @Test
    void restrictions_shouldBeEmpty_whenTheResponseHasNone() {
        final GitHubBranchProtection response = mock(GitHubBranchProtection.class);
        when(response.restrictions()).thenReturn(null);
        assertThat(sut(response).restrictions()).isEmpty();
    }

    @Test
    void isStaleReviewDismissed_shouldBeTrue_whenTheRuleSaysSo() {
        final GitHubBranchProtection response = mock(GitHubBranchProtection.class, RETURNS_DEEP_STUBS);
        when(response.requiredPullRequestReviews().dismissStaleReviews()).thenReturn(true);
        assertThat(sut(response).isStaleReviewDismissed()).isTrue();
    }

    @Test
    void isStaleReviewDismissed_shouldBeFalse_whenTheRuleHasNoReviewRequirement() {
        final GitHubBranchProtection response = mock(GitHubBranchProtection.class);
        when(response.requiredPullRequestReviews()).thenReturn(null);
        assertThat(sut(response).isStaleReviewDismissed()).isFalse();
    }

    @Test
    void isCodeOwnerReviewRequired_shouldBeTrue_whenTheRuleSaysSo() {
        final GitHubBranchProtection response = mock(GitHubBranchProtection.class, RETURNS_DEEP_STUBS);
        when(response.requiredPullRequestReviews().requireCodeOwnerReviews()).thenReturn(true);
        assertThat(sut(response).isCodeOwnerReviewRequired()).isTrue();
    }

    @Test
    void isCodeOwnerReviewRequired_shouldBeFalse_whenTheRuleHasNoReviewRequirement() {
        final GitHubBranchProtection response = mock(GitHubBranchProtection.class);
        when(response.requiredPullRequestReviews()).thenReturn(null);
        assertThat(sut(response).isCodeOwnerReviewRequired()).isFalse();
    }

    @Test
    void isLastPushApprovalRequired_shouldBeTrue_whenTheRuleSaysSo() {
        final GitHubBranchProtection response = mock(GitHubBranchProtection.class, RETURNS_DEEP_STUBS);
        when(response.requiredPullRequestReviews().requireLastPushApproval()).thenReturn(true);
        assertThat(sut(response).isLastPushApprovalRequired()).isTrue();
    }

    @Test
    void isLastPushApprovalRequired_shouldBeFalse_whenTheRuleHasNoReviewRequirement() {
        final GitHubBranchProtection response = mock(GitHubBranchProtection.class);
        when(response.requiredPullRequestReviews()).thenReturn(null);
        assertThat(sut(response).isLastPushApprovalRequired()).isFalse();
    }

    @Test
    void blocksCreations_shouldBeTrue_whenTheRuleSaysSo() {
        final GitHubBranchProtection response = mock(GitHubBranchProtection.class, RETURNS_DEEP_STUBS);
        when(response.blockCreations().enabled()).thenReturn(true);
        assertThat(sut(response).blocksCreations()).isTrue();
    }

    @Test
    void blocksCreations_shouldBeFalse_whenTheRuleHasNoSetting() {
        final GitHubBranchProtection response = mock(GitHubBranchProtection.class);
        when(response.blockCreations()).thenReturn(null);
        assertThat(sut(response).blocksCreations()).isFalse();
    }

    @Test
    void isConversationResolutionRequired_shouldBeTrue_whenTheRuleSaysSo() {
        final GitHubBranchProtection response = mock(GitHubBranchProtection.class, RETURNS_DEEP_STUBS);
        when(response.requiredConversationResolution().enabled()).thenReturn(true);
        assertThat(sut(response).isConversationResolutionRequired()).isTrue();
    }

    @Test
    void isConversationResolutionRequired_shouldBeFalse_whenTheRuleHasNoSetting() {
        final GitHubBranchProtection response = mock(GitHubBranchProtection.class);
        when(response.requiredConversationResolution()).thenReturn(null);
        assertThat(sut(response).isConversationResolutionRequired()).isFalse();
    }

    @Test
    void isLocked_shouldBeTrue_whenTheRuleSaysSo() {
        final GitHubBranchProtection response = mock(GitHubBranchProtection.class, RETURNS_DEEP_STUBS);
        when(response.lockBranch().enabled()).thenReturn(true);
        assertThat(sut(response).isLocked()).isTrue();
    }

    @Test
    void isLocked_shouldBeFalse_whenTheRuleHasNoSetting() {
        final GitHubBranchProtection response = mock(GitHubBranchProtection.class);
        when(response.lockBranch()).thenReturn(null);
        assertThat(sut(response).isLocked()).isFalse();
    }

    @Test
    void allowsForkSyncing_shouldBeTrue_whenTheRuleSaysSo() {
        final GitHubBranchProtection response = mock(GitHubBranchProtection.class, RETURNS_DEEP_STUBS);
        when(response.allowForkSyncing().enabled()).thenReturn(true);
        assertThat(sut(response).allowsForkSyncing()).isTrue();
    }

    @Test
    void allowsForkSyncing_shouldBeFalse_whenTheRuleHasNoSetting() {
        final GitHubBranchProtection response = mock(GitHubBranchProtection.class);
        when(response.allowForkSyncing()).thenReturn(null);
        assertThat(sut(response).allowsForkSyncing()).isFalse();
    }

    @Test
    void isStaleReviewDismissed_shouldBeFalse_whenTheReviewRuleDoesNotSetIt() {
        final GitHubBranchProtection response = mock(GitHubBranchProtection.class, RETURNS_DEEP_STUBS);
        when(response.requiredPullRequestReviews().dismissStaleReviews()).thenReturn(false);

        assertThat(sut(response).isStaleReviewDismissed()).isFalse();
    }

    @Test
    void isCodeOwnerReviewRequired_shouldBeFalse_whenTheReviewRuleDoesNotSetIt() {
        final GitHubBranchProtection response = mock(GitHubBranchProtection.class, RETURNS_DEEP_STUBS);
        when(response.requiredPullRequestReviews().requireCodeOwnerReviews()).thenReturn(false);

        assertThat(sut(response).isCodeOwnerReviewRequired()).isFalse();
    }

    @Test
    void isLastPushApprovalRequired_shouldBeFalse_whenTheReviewRuleDoesNotSetIt() {
        final GitHubBranchProtection response = mock(GitHubBranchProtection.class, RETURNS_DEEP_STUBS);
        when(response.requiredPullRequestReviews().requireLastPushApproval()).thenReturn(null);

        assertThat(sut(response).isLastPushApprovalRequired()).isFalse();
    }
}
