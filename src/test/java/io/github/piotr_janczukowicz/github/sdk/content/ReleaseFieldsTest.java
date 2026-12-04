package io.github.piotr_janczukowicz.github.sdk.content;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.github.api.common.GitHubRelease;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import org.junit.jupiter.api.Test;

@UnitTest
class ReleaseFieldsTest {

    private static Release sut(final GitHubRelease response) {
        return new Release(mock(Repository.class), response);
    }

    @Test
    void body_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitHubRelease response = mock(GitHubRelease.class);
        final String value = "sample";
        when(response.body()).thenReturn(value);
        assertThat(sut(response).body()).contains(value);
    }

    @Test
    void body_shouldBeEmpty_whenTheResponseHasNone() {
        final GitHubRelease response = mock(GitHubRelease.class);
        when(response.body()).thenReturn(null);
        assertThat(sut(response).body()).isEmpty();
    }
}
