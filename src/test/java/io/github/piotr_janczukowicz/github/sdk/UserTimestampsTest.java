package io.github.piotr_janczukowicz.github.sdk;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.github.api.users.GitHubAuthenticatedUser;
import io.github.piotr_janczukowicz.github.api.users.GitHubUser;
import io.github.piotr_janczukowicz.github.api.users.GitHubUserView;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.time.Instant;
import org.junit.jupiter.api.Test;

@UnitTest
class UserTimestampsTest {

    private static User sut(final GitHubUserView response) {
        return new User(mock(GitHubSdk.class), response);
    }

    @Test
    void createdAt_shouldReturnTheInstant_whenTheUserIsAPlainUser() {
        final GitHubUser response = mock(GitHubUser.class);
        when(response.createdAt()).thenReturn(Instant.parse("2025-03-04T05:06:07Z"));
        assertThat(sut(response).createdAt()).isEqualTo(Instant.parse("2025-03-04T05:06:07Z"));
    }

    @Test
    void createdAt_shouldReturnTheInstant_whenTheUserIsTheAuthenticatedUser() {
        final GitHubAuthenticatedUser response = mock(GitHubAuthenticatedUser.class);
        when(response.createdAt()).thenReturn(Instant.parse("2025-03-04T05:06:07Z"));
        assertThat(sut(response).createdAt()).isEqualTo(Instant.parse("2025-03-04T05:06:07Z"));
    }

    @Test
    void updatedAt_shouldReturnTheInstant_whenTheUserIsAPlainUser() {
        final GitHubUser response = mock(GitHubUser.class);
        when(response.updatedAt()).thenReturn(Instant.parse("2025-03-04T05:06:07Z"));
        assertThat(sut(response).updatedAt()).isEqualTo(Instant.parse("2025-03-04T05:06:07Z"));
    }

    @Test
    void updatedAt_shouldReturnTheInstant_whenTheUserIsTheAuthenticatedUser() {
        final GitHubAuthenticatedUser response = mock(GitHubAuthenticatedUser.class);
        when(response.updatedAt()).thenReturn(Instant.parse("2025-03-04T05:06:07Z"));
        assertThat(sut(response).updatedAt()).isEqualTo(Instant.parse("2025-03-04T05:06:07Z"));
    }
}
