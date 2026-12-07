package io.github.piotr_janczukowicz.github.sdk.content;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.github.api.repositories.GitHubAutolink;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.time.Instant;
import org.junit.jupiter.api.Test;

@UnitTest
class AutolinkTimestampsTest {

    private static final Instant SAMPLE_INSTANT = Instant.parse("2025-03-04T05:06:07Z");

    private static Autolink sut(final GitHubAutolink response) {
        return new Autolink(mock(Repository.class), response);
    }

    @Test
    void updatedAt_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitHubAutolink response = mock(GitHubAutolink.class);
        final Instant value = SAMPLE_INSTANT;
        when(response.updatedAt()).thenReturn(value);
        assertThat(sut(response).updatedAt()).contains(value);
    }

    @Test
    void updatedAt_shouldBeEmpty_whenTheResponseHasNone() {
        final GitHubAutolink response = mock(GitHubAutolink.class);
        when(response.updatedAt()).thenReturn(null);
        assertThat(sut(response).updatedAt()).isEmpty();
    }
}
