package io.github.piotr_janczukowicz.github.sdk.pulls;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import io.github.piotr_janczukowicz.github.api.common.GitHubPullRequestUpdateState;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import org.junit.jupiter.api.Test;

@UnitTest
class PullRequestStateTest {

    @Test
    void of_shouldMapOpen_whenTheClientValueIsOpen() {
        final PullRequestState state = PullRequestState.of(GitHubPullRequestUpdateState.OPEN);

        assertThat(state).isEqualTo(PullRequestState.OPEN);
    }

    @Test
    void of_shouldMapClosed_whenTheClientValueIsClosed() {
        final PullRequestState state = PullRequestState.of(GitHubPullRequestUpdateState.CLOSED);

        assertThat(state).isEqualTo(PullRequestState.CLOSED);
    }

    @Test
    void of_shouldThrowIllegalArgumentException_whenTheClientValueIsUnrecognized() {
        final Throwable thrown = catchThrowable(() -> PullRequestState.of(GitHubPullRequestUpdateState.UNRECOGNIZED));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("pull request state");
    }

    @Test
    void of_shouldThrowNullPointerException_whenTheValueIsNull() {
        final Throwable thrown = catchThrowable(() -> PullRequestState.of(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("value");
    }
}
