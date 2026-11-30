package io.github.piotr_janczukowicz.github.sdk.actions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.github.api.actions.GitHubWorkflowRun;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.time.Instant;
import org.junit.jupiter.api.Test;

@UnitTest
class WorkflowRunTimestampsTest {

    private static final Instant SAMPLE_INSTANT = Instant.parse("2025-03-04T05:06:07Z");

    private static WorkflowRun sut(final GitHubWorkflowRun response) {
        return new WorkflowRun(mock(Repository.class), response);
    }

    @Test
    void createdAt_shouldReturnTheValue_whenTheResponseHasIt() {
        final GitHubWorkflowRun response = mock(GitHubWorkflowRun.class);
        final Instant value = SAMPLE_INSTANT;
        when(response.createdAt()).thenReturn(value);
        assertThat(sut(response).createdAt()).isEqualTo(value);
    }

    @Test
    void updatedAt_shouldReturnTheValue_whenTheResponseHasIt() {
        final GitHubWorkflowRun response = mock(GitHubWorkflowRun.class);
        final Instant value = SAMPLE_INSTANT;
        when(response.updatedAt()).thenReturn(value);
        assertThat(sut(response).updatedAt()).isEqualTo(value);
    }
}
