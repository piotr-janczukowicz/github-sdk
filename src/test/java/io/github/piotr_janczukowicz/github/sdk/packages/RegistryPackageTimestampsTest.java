package io.github.piotr_janczukowicz.github.sdk.packages;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.github.api.packages.GitHubPackage;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.time.Instant;
import org.junit.jupiter.api.Test;

@UnitTest
class RegistryPackageTimestampsTest {

    private static final Instant SAMPLE_INSTANT = Instant.parse("2025-03-04T05:06:07Z");

    private static RegistryPackage sut(final GitHubPackage response) {
        return new RegistryPackage(mock(RegistryPackages.class), response);
    }

    @Test
    void createdAt_shouldReturnTheValue_whenTheResponseHasIt() {
        final GitHubPackage response = mock(GitHubPackage.class);
        final Instant value = SAMPLE_INSTANT;
        when(response.createdAt()).thenReturn(value);
        assertThat(sut(response).createdAt()).isEqualTo(value);
    }

    @Test
    void updatedAt_shouldReturnTheValue_whenTheResponseHasIt() {
        final GitHubPackage response = mock(GitHubPackage.class);
        final Instant value = SAMPLE_INSTANT;
        when(response.updatedAt()).thenReturn(value);
        assertThat(sut(response).updatedAt()).isEqualTo(value);
    }
}
