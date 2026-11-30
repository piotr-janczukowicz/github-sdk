package io.github.piotr_janczukowicz.github.sdk;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.organizations.GitHubOrganizationFull;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.time.Instant;
import org.junit.jupiter.api.Test;

@UnitTest
class OrganizationTimestampsTest {

    private static final Instant SAMPLE_INSTANT = Instant.parse("2025-03-04T05:06:07Z");

    private static Organization sut(final GitHubOrganizationFull response) {
        return new Organization(mock(GitHubSdk.class), "acme", response);
    }

    @Test
    void createdAt_shouldReturnTheValue_whenTheResponseHasIt() {
        final GitHubOrganizationFull response = mock(GitHubOrganizationFull.class);
        final Instant value = SAMPLE_INSTANT;
        when(response.createdAt()).thenReturn(value);
        assertThat(sut(response).createdAt()).isEqualTo(value);
    }

    @Test
    void updatedAt_shouldReturnTheValue_whenTheResponseHasIt() {
        final GitHubOrganizationFull response = mock(GitHubOrganizationFull.class);
        final Instant value = SAMPLE_INSTANT;
        when(response.updatedAt()).thenReturn(value);
        assertThat(sut(response).updatedAt()).isEqualTo(value);
    }

    @Test
    void createdAt_shouldThrowIllegalStateException_whenOrganizationIsAHandle() {
        final Organization handle = GitHubSdk.of(mock(GitHub.class)).organization("acme");

        final Throwable thrown = catchThrowable(handle::createdAt);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("acme");
    }
}
