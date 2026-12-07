package io.github.piotr_janczukowicz.github.sdk.pulls;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubPullRequest;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import org.junit.jupiter.api.Test;

@UnitTest
class PullRequestFieldsTest {

    private static PullRequest sut(final GitHubPullRequest response) {
        return new PullRequest(mock(Repository.class), response);
    }

    @Test
    void body_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitHubPullRequest response = mock(GitHubPullRequest.class);
        final String value = "sample";
        when(response.body()).thenReturn(value);
        assertThat(sut(response).body()).contains(value);
    }

    @Test
    void body_shouldBeEmpty_whenTheResponseHasNone() {
        final GitHubPullRequest response = mock(GitHubPullRequest.class);
        when(response.body()).thenReturn(null);
        assertThat(sut(response).body()).isEmpty();
    }

    @Test
    void base_shouldReturnTheBaseBranch_whenTheResponseHasOne() {
        final GitHubPullRequest response = mock(GitHubPullRequest.class, RETURNS_DEEP_STUBS);
        when(response.base().ref()).thenReturn("main");
        assertThat(sut(response).base()).isEqualTo("main");
    }

    @Test
    void maintainerCanModify_shouldBeTrue_whenTheResponseSaysSo() {
        final GitHubPullRequest response = mock(GitHubPullRequest.class);
        when(response.maintainerCanModify()).thenReturn(true);
        assertThat(sut(response).maintainerCanModify()).isTrue();
    }
}
