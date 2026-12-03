package io.github.piotr_janczukowicz.github.sdk.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.Mockito.mock;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.lang.reflect.Constructor;
import org.junit.jupiter.api.Test;

@UnitTest
class InternalsTest {

    @Test
    void sdk_shouldReturnTheSdkOfTheRepository_whenRepositoryIsGiven() {
        final GitHub github = mock(GitHub.class);
        final GitHubSdk sdk = GitHubSdk.of(github);
        final Repository repository = sdk.repository("octocat", "hello-world");

        assertSoftly(softly -> {
            softly.assertThat(Internals.sdk(repository)).isSameAs(sdk);
            softly.assertThat(Internals.github(repository)).isSameAs(github);
        });
    }

    @Test
    void github_shouldReturnTheClientOfTheSdk_whenTheSdkIsCreated() {
        final GitHub github = mock(GitHub.class);
        final GitHubSdk sdk = GitHubSdk.of(github);

        final GitHub result = Internals.github(sdk);

        assertThat(result).isSameAs(github);
    }

    @Test
    void constructor_shouldThrowUnsupportedOperationException_whenCalled() throws ReflectiveOperationException {
        final Constructor<Internals> constructor = Internals.class.getDeclaredConstructor();
        constructor.setAccessible(true);

        final Throwable thrown = catchThrowable(constructor::newInstance);

        assertThat(thrown).hasCauseInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void registerRepositoryAccess_shouldKeepTheFirstAccess_whenAnotherOneIsRegisteredLater() {
        final GitHubSdk sdk = GitHubSdk.of(mock(GitHub.class));
        final GitHubSdk other = GitHubSdk.of(mock(GitHub.class));
        final Repository repository = sdk.repository("octocat", "hello-world");

        Internals.registerRepositoryAccess(ignored -> other);

        assertThat(Internals.sdk(repository)).isSameAs(sdk);
    }

    @Test
    void registerSdkAccess_shouldKeepTheFirstAccess_whenAnotherOneIsRegisteredLater() {
        final GitHub github = mock(GitHub.class);
        final GitHub other = mock(GitHub.class);
        final GitHubSdk sdk = GitHubSdk.of(github);

        Internals.registerSdkAccess(ignored -> other);

        final GitHub result = Internals.github(sdk);
        assertThat(result).isSameAs(github);
    }
}
