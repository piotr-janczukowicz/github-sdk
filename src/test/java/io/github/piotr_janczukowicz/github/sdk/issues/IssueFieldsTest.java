package io.github.piotr_janczukowicz.github.sdk.issues;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.github.api.common.GitHubIssue;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import org.junit.jupiter.api.Test;

@UnitTest
class IssueFieldsTest {

    private static Issue sut(final GitHubIssue response) {
        return new Issue(mock(Repository.class), response);
    }

    @Test
    void body_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitHubIssue response = mock(GitHubIssue.class);
        final String value = "sample";
        when(response.body()).thenReturn(value);
        assertThat(sut(response).body()).contains(value);
    }

    @Test
    void body_shouldBeEmpty_whenTheResponseHasNone() {
        final GitHubIssue response = mock(GitHubIssue.class);
        when(response.body()).thenReturn(null);
        assertThat(sut(response).body()).isEmpty();
    }
}
