package io.github.piotr_janczukowicz.github.sdk;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.common.GitHubFullRepository;
import io.github.piotr_janczukowicz.github.api.common.GitHubRepositoryVisibility;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import org.junit.jupiter.api.Test;

@UnitTest
class RepositoryFieldsTest {

    private static Repository sut(final GitHubFullRepository response) {
        return new Repository(mock(GitHubSdk.class), "octocat", "hello-world", response);
    }

    @Test
    void description_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitHubFullRepository response = mock(GitHubFullRepository.class);
        final String value = "sample";
        when(response.description()).thenReturn(value);
        assertThat(sut(response).description()).contains(value);
    }

    @Test
    void description_shouldBeEmpty_whenTheResponseHasNone() {
        final GitHubFullRepository response = mock(GitHubFullRepository.class);
        when(response.description()).thenReturn(null);
        assertThat(sut(response).description()).isEmpty();
    }

    @Test
    void homepage_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitHubFullRepository response = mock(GitHubFullRepository.class);
        final String value = "sample";
        when(response.homepage()).thenReturn(value);
        assertThat(sut(response).homepage()).contains(value);
    }

    @Test
    void homepage_shouldBeEmpty_whenTheResponseHasNone() {
        final GitHubFullRepository response = mock(GitHubFullRepository.class);
        when(response.homepage()).thenReturn(null);
        assertThat(sut(response).homepage()).isEmpty();
    }

    @Test
    void visibility_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitHubFullRepository response = mock(GitHubFullRepository.class);
        final GitHubRepositoryVisibility value = GitHubRepositoryVisibility.PUBLIC;
        when(response.visibility()).thenReturn(value);
        assertThat(sut(response).visibility()).contains(value);
    }

    @Test
    void visibility_shouldBeEmpty_whenTheResponseHasNone() {
        final GitHubFullRepository response = mock(GitHubFullRepository.class);
        when(response.visibility()).thenReturn(null);
        assertThat(sut(response).visibility()).isEmpty();
    }

    @Test
    void defaultBranch_shouldReturnTheValue_whenTheResponseHasIt() {
        final GitHubFullRepository response = mock(GitHubFullRepository.class);
        final String value = "sample";
        when(response.defaultBranch()).thenReturn(value);
        assertThat(sut(response).defaultBranch()).isEqualTo(value);
    }

    @Test
    void hasIssues_shouldBeTrue_whenTheResponseSaysSo() {
        final GitHubFullRepository response = mock(GitHubFullRepository.class);
        when(response.hasIssues()).thenReturn(true);
        assertThat(sut(response).hasIssues()).isTrue();
    }

    @Test
    void hasProjects_shouldBeTrue_whenTheResponseSaysSo() {
        final GitHubFullRepository response = mock(GitHubFullRepository.class);
        when(response.hasProjects()).thenReturn(true);
        assertThat(sut(response).hasProjects()).isTrue();
    }

    @Test
    void hasWiki_shouldBeTrue_whenTheResponseSaysSo() {
        final GitHubFullRepository response = mock(GitHubFullRepository.class);
        when(response.hasWiki()).thenReturn(true);
        assertThat(sut(response).hasWiki()).isTrue();
    }

    @Test
    void isTemplate_shouldBeTrue_whenTheResponseSaysSo() {
        final GitHubFullRepository response = mock(GitHubFullRepository.class);
        when(response.isTemplate()).thenReturn(true);
        assertThat(sut(response).isTemplate()).isTrue();
    }

    @Test
    void isTemplate_shouldBeFalse_whenTheResponseHasNoValue() {
        final GitHubFullRepository response = mock(GitHubFullRepository.class);
        when(response.isTemplate()).thenReturn(null);
        assertThat(sut(response).isTemplate()).isFalse();
    }

    @Test
    void allowsSquashMerge_shouldBeTrue_whenTheResponseSaysSo() {
        final GitHubFullRepository response = mock(GitHubFullRepository.class);
        when(response.allowSquashMerge()).thenReturn(true);
        assertThat(sut(response).allowsSquashMerge()).isTrue();
    }

    @Test
    void allowsSquashMerge_shouldBeFalse_whenTheResponseHasNoValue() {
        final GitHubFullRepository response = mock(GitHubFullRepository.class);
        when(response.allowSquashMerge()).thenReturn(null);
        assertThat(sut(response).allowsSquashMerge()).isFalse();
    }

    @Test
    void allowsMergeCommit_shouldBeTrue_whenTheResponseSaysSo() {
        final GitHubFullRepository response = mock(GitHubFullRepository.class);
        when(response.allowMergeCommit()).thenReturn(true);
        assertThat(sut(response).allowsMergeCommit()).isTrue();
    }

    @Test
    void allowsMergeCommit_shouldBeFalse_whenTheResponseHasNoValue() {
        final GitHubFullRepository response = mock(GitHubFullRepository.class);
        when(response.allowMergeCommit()).thenReturn(null);
        assertThat(sut(response).allowsMergeCommit()).isFalse();
    }

    @Test
    void allowsRebaseMerge_shouldBeTrue_whenTheResponseSaysSo() {
        final GitHubFullRepository response = mock(GitHubFullRepository.class);
        when(response.allowRebaseMerge()).thenReturn(true);
        assertThat(sut(response).allowsRebaseMerge()).isTrue();
    }

    @Test
    void allowsRebaseMerge_shouldBeFalse_whenTheResponseHasNoValue() {
        final GitHubFullRepository response = mock(GitHubFullRepository.class);
        when(response.allowRebaseMerge()).thenReturn(null);
        assertThat(sut(response).allowsRebaseMerge()).isFalse();
    }

    @Test
    void allowsAutoMerge_shouldBeTrue_whenTheResponseSaysSo() {
        final GitHubFullRepository response = mock(GitHubFullRepository.class);
        when(response.allowAutoMerge()).thenReturn(true);
        assertThat(sut(response).allowsAutoMerge()).isTrue();
    }

    @Test
    void allowsAutoMerge_shouldBeFalse_whenTheResponseHasNoValue() {
        final GitHubFullRepository response = mock(GitHubFullRepository.class);
        when(response.allowAutoMerge()).thenReturn(null);
        assertThat(sut(response).allowsAutoMerge()).isFalse();
    }

    @Test
    void deletesBranchOnMerge_shouldBeTrue_whenTheResponseSaysSo() {
        final GitHubFullRepository response = mock(GitHubFullRepository.class);
        when(response.deleteBranchOnMerge()).thenReturn(true);
        assertThat(sut(response).deletesBranchOnMerge()).isTrue();
    }

    @Test
    void deletesBranchOnMerge_shouldBeFalse_whenTheResponseHasNoValue() {
        final GitHubFullRepository response = mock(GitHubFullRepository.class);
        when(response.deleteBranchOnMerge()).thenReturn(null);
        assertThat(sut(response).deletesBranchOnMerge()).isFalse();
    }

    @Test
    void allowsUpdateBranch_shouldBeTrue_whenTheResponseSaysSo() {
        final GitHubFullRepository response = mock(GitHubFullRepository.class);
        when(response.allowUpdateBranch()).thenReturn(true);
        assertThat(sut(response).allowsUpdateBranch()).isTrue();
    }

    @Test
    void allowsUpdateBranch_shouldBeFalse_whenTheResponseHasNoValue() {
        final GitHubFullRepository response = mock(GitHubFullRepository.class);
        when(response.allowUpdateBranch()).thenReturn(null);
        assertThat(sut(response).allowsUpdateBranch()).isFalse();
    }

    @Test
    void allowsForking_shouldBeTrue_whenTheResponseSaysSo() {
        final GitHubFullRepository response = mock(GitHubFullRepository.class);
        when(response.allowForking()).thenReturn(true);
        assertThat(sut(response).allowsForking()).isTrue();
    }

    @Test
    void allowsForking_shouldBeFalse_whenTheResponseHasNoValue() {
        final GitHubFullRepository response = mock(GitHubFullRepository.class);
        when(response.allowForking()).thenReturn(null);
        assertThat(sut(response).allowsForking()).isFalse();
    }

    @Test
    void isWebCommitSignoffRequired_shouldBeTrue_whenTheResponseSaysSo() {
        final GitHubFullRepository response = mock(GitHubFullRepository.class);
        when(response.webCommitSignoffRequired()).thenReturn(true);
        assertThat(sut(response).isWebCommitSignoffRequired()).isTrue();
    }

    @Test
    void isWebCommitSignoffRequired_shouldBeFalse_whenTheResponseHasNoValue() {
        final GitHubFullRepository response = mock(GitHubFullRepository.class);
        when(response.webCommitSignoffRequired()).thenReturn(null);
        assertThat(sut(response).isWebCommitSignoffRequired()).isFalse();
    }

    @Test
    void description_shouldThrowIllegalStateException_whenRepositoryIsAHandle() {
        final Repository handle = GitHubSdk.of(mock(GitHub.class)).repository("octocat", "hello-world");

        final Throwable thrown = catchThrowable(handle::description);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("octocat/hello-world");
    }
}
