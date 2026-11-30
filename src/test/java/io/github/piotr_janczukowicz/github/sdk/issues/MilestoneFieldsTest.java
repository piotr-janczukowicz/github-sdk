package io.github.piotr_janczukowicz.github.sdk.issues;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.github.api.common.GitHubMilestone;
import io.github.piotr_janczukowicz.github.api.common.GitHubMilestoneState;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.time.Instant;
import org.junit.jupiter.api.Test;

@UnitTest
class MilestoneFieldsTest {

    private static final Instant SAMPLE_INSTANT = Instant.parse("2025-03-04T05:06:07Z");

    private static Milestone sut(final GitHubMilestone response) {
        return new Milestone(mock(Repository.class), response);
    }

    @Test
    void state_shouldReturnTheValue_whenTheResponseHasIt() {
        final GitHubMilestone response = mock(GitHubMilestone.class);
        final GitHubMilestoneState value = GitHubMilestoneState.OPEN;
        when(response.state()).thenReturn(value);
        assertThat(sut(response).state()).isEqualTo(value);
    }

    @Test
    void dueOn_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitHubMilestone response = mock(GitHubMilestone.class);
        final Instant value = SAMPLE_INSTANT;
        when(response.dueOn()).thenReturn(value);
        assertThat(sut(response).dueOn()).contains(value);
    }

    @Test
    void dueOn_shouldBeEmpty_whenTheResponseHasNone() {
        final GitHubMilestone response = mock(GitHubMilestone.class);
        when(response.dueOn()).thenReturn(null);
        assertThat(sut(response).dueOn()).isEmpty();
    }
}
