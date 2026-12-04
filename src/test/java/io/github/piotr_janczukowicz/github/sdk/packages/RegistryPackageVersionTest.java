package io.github.piotr_janczukowicz.github.sdk.packages;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.packages.GitHubPackageType;
import io.github.piotr_janczukowicz.github.api.packages.GitHubPackageVersion;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import java.util.Optional;
import org.junit.jupiter.api.Test;

@UnitTest
class RegistryPackageVersionTest {

    private static final String LOGIN = "octocat";
    private static final String NAME = PackageFixtures.NAME;
    private static final GitHubPackageType TYPE = GitHubPackageType.CONTAINER;
    private static final long ID = PackageFixtures.VERSION_ID;

    private final GitHub github = mock(GitHub.class, RETURNS_DEEP_STUBS);
    private final RegistryPackages packages = RegistryPackages.forUser(GitHubSdk.of(github), LOGIN);
    private final RegistryPackage registryPackage = new RegistryPackage(packages, PackageFixtures.registryPackage());
    private final GitHubPackageVersion response = PackageFixtures.version();
    private final RegistryPackageVersion sut = new RegistryPackageVersion(registryPackage, response);

    @Test
    void accessors_shouldExposeTheResponse_whenVersionIsLoaded() {
        assertSoftly(softly -> {
            softly.assertThat(sut.registryPackage()).isSameAs(registryPackage);
            softly.assertThat(sut.id()).isEqualTo(ID);
            softly.assertThat(sut.name()).isEqualTo("sha256:abc");
            softly.assertThat(sut.response()).isSameAs(response);
        });
    }

    @Test
    void constructor_shouldThrowNullPointerException_whenPackageIsNull() {
        final Throwable thrown = catchThrowable(() -> new RegistryPackageVersion(null, response));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("registryPackage");
    }

    @Test
    void refresh_shouldReturnTheReloadedVersion_whenItExists() throws IOException {
        final GitHubPackageVersion reloaded = PackageFixtures.version();
        when(github.packages().getPackageVersionForUser(LOGIN, TYPE, NAME, ID)).thenReturn(Optional.of(reloaded));

        final RegistryPackageVersion result = sut.refresh();

        assertThat(result.response()).isSameAs(reloaded);
    }

    @Test
    void refresh_shouldThrowIllegalStateException_whenTheVersionIsGone() throws IOException {
        when(github.packages().getPackageVersionForUser(LOGIN, TYPE, NAME, ID)).thenReturn(Optional.empty());

        final Throwable thrown = catchThrowable(sut::refresh);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("is gone");
    }

    @Test
    void delete_shouldDeleteTheVersion_whenCalled() throws IOException {
        sut.delete();

        verify(github.packages()).deletePackageVersionForUser(LOGIN, TYPE, NAME, ID);
    }

    @Test
    void restore_shouldRestoreTheVersion_whenCalled() throws IOException {
        sut.restore();

        verify(github.packages()).restorePackageVersionForUser(LOGIN, TYPE, NAME, ID);
    }
}
