package io.github.piotr_janczukowicz.github.sdk.checks;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.github.api.checks.GitHubCheckRun;
import io.github.piotr_janczukowicz.github.api.checks.GitHubCheckRunOutput;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.time.Instant;
import org.junit.jupiter.api.Test;

@UnitTest
class CheckRunFieldsTest {

    private static final Instant SAMPLE_INSTANT = Instant.parse("2025-03-04T05:06:07Z");

    private static CheckRun sut(final GitHubCheckRun response) {
        return new CheckRun(mock(Repository.class), response);
    }

    @Test
    void externalId_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitHubCheckRun response = mock(GitHubCheckRun.class);
        final String value = "sample";
        when(response.externalId()).thenReturn(value);
        assertThat(sut(response).externalId()).contains(value);
    }

    @Test
    void externalId_shouldBeEmpty_whenTheResponseHasNone() {
        final GitHubCheckRun response = mock(GitHubCheckRun.class);
        when(response.externalId()).thenReturn(null);
        assertThat(sut(response).externalId()).isEmpty();
    }

    @Test
    void startedAt_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitHubCheckRun response = mock(GitHubCheckRun.class);
        final Instant value = SAMPLE_INSTANT;
        when(response.startedAt()).thenReturn(value);
        assertThat(sut(response).startedAt()).contains(value);
    }

    @Test
    void startedAt_shouldBeEmpty_whenTheResponseHasNone() {
        final GitHubCheckRun response = mock(GitHubCheckRun.class);
        when(response.startedAt()).thenReturn(null);
        assertThat(sut(response).startedAt()).isEmpty();
    }

    @Test
    void completedAt_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitHubCheckRun response = mock(GitHubCheckRun.class);
        final Instant value = SAMPLE_INSTANT;
        when(response.completedAt()).thenReturn(value);
        assertThat(sut(response).completedAt()).contains(value);
    }

    @Test
    void completedAt_shouldBeEmpty_whenTheResponseHasNone() {
        final GitHubCheckRun response = mock(GitHubCheckRun.class);
        when(response.completedAt()).thenReturn(null);
        assertThat(sut(response).completedAt()).isEmpty();
    }

    @Test
    void output_shouldReturnTheValue_whenTheResponseHasIt() {
        final GitHubCheckRun response = mock(GitHubCheckRun.class);
        final GitHubCheckRunOutput value = mock(GitHubCheckRunOutput.class);
        when(response.output()).thenReturn(value);
        assertThat(sut(response).output()).isEqualTo(value);
    }
}
