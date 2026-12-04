package io.github.piotr_janczukowicz.github.sdk.projects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.github.api.projects.GitHubProjectField;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.time.Instant;
import org.junit.jupiter.api.Test;

@UnitTest
class ProjectFieldTimestampsTest {

    private static final Instant SAMPLE_INSTANT = Instant.parse("2025-03-04T05:06:07Z");

    private static ProjectField sut(final GitHubProjectField response) {
        return new ProjectField(mock(Project.class), response);
    }

    @Test
    void createdAt_shouldReturnTheValue_whenTheResponseHasIt() {
        final GitHubProjectField response = mock(GitHubProjectField.class);
        final Instant value = SAMPLE_INSTANT;
        when(response.createdAt()).thenReturn(value);
        assertThat(sut(response).createdAt()).isEqualTo(value);
    }

    @Test
    void updatedAt_shouldReturnTheValue_whenTheResponseHasIt() {
        final GitHubProjectField response = mock(GitHubProjectField.class);
        final Instant value = SAMPLE_INSTANT;
        when(response.updatedAt()).thenReturn(value);
        assertThat(sut(response).updatedAt()).isEqualTo(value);
    }
}
