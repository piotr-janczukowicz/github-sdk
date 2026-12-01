package io.github.piotr_janczukowicz.github.sdk.actions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.actions.GitHubAuthenticationToken;
import io.github.piotr_janczukowicz.github.api.actions.GitHubListSelfHostedRunnersForRepoFilter;
import io.github.piotr_janczukowicz.github.api.actions.GitHubRunner;
import io.github.piotr_janczukowicz.github.api.actions.GitHubRunnerApplication;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import io.github.piotr_janczukowicz.github.sdk.fixtures.RunnerFixtures;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

@UnitTest
class SelfHostedRunnersTest {

    private static final String OWNER = "octocat";
    private static final String NAME = "hello-world";
    private static final long ID = RunnerFixtures.RUNNER_ID;

    private final GitHub github = mock(GitHub.class, RETURNS_DEEP_STUBS);
    private final GitHubSdk sdk = GitHubSdk.of(github);
    private final Repository repository = sdk.repository(OWNER, NAME);
    private final SelfHostedRunners runners = repository.selfHostedRunners();

    @Test
    void all_shouldWrapTheRunners_whenTheyExist() throws IOException {
        final GitHubRunner listed = RunnerFixtures.runner();
        when(github.actions().selfHostedRunners().listSelfHostedRunnersForRepo(OWNER, NAME).stream())
                .thenReturn(Stream.of(listed));

        final List<SelfHostedRunner> all = runners.all().toList();

        assertThat(all)
                .singleElement()
                .satisfies(runner -> assertThat(runner.response()).isSameAs(listed));
    }

    @Test
    void named_shouldWrapTheMatches_whenANameIsGiven() throws IOException {
        final GitHubRunner listed = RunnerFixtures.runner();
        when(github
                        .actions()
                        .selfHostedRunners()
                        .listSelfHostedRunnersForRepo(
                                eq(OWNER), eq(NAME), eq(new GitHubListSelfHostedRunnersForRepoFilter("build-1")))
                        .stream())
                .thenReturn(Stream.of(listed));

        final List<SelfHostedRunner> found = runners.named("build-1").toList();

        assertThat(found)
                .singleElement()
                .satisfies(runner -> assertThat(runner.response()).isSameAs(listed));
    }

    @Test
    void named_shouldThrowIllegalArgumentException_whenNameIsBlank() {
        final Throwable thrown = catchThrowable(() -> runners.named(" "));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("name");
    }

    @Test
    void find_shouldReturnTheRunner_whenItExists() throws IOException {
        final GitHubRunner loaded = RunnerFixtures.runner();
        when(github.actions().selfHostedRunners().getSelfHostedRunnerForRepo(OWNER, NAME, ID))
                .thenReturn(Optional.of(loaded));

        final Optional<SelfHostedRunner> found = runners.find(ID);

        assertThat(found).get().extracting(SelfHostedRunner::response).isSameAs(loaded);
    }

    @Test
    void find_shouldBeEmpty_whenGitHubDoesNotHaveIt() throws IOException {
        when(github.actions().selfHostedRunners().getSelfHostedRunnerForRepo(OWNER, NAME, ID))
                .thenReturn(Optional.empty());

        final Optional<SelfHostedRunner> found = runners.find(ID);

        assertThat(found).isEmpty();
    }

    @Test
    void applications_shouldReturnTheDownloads_whenCalled() throws IOException {
        final GitHubRunnerApplication application = mock(GitHubRunnerApplication.class);
        when(github.actions().selfHostedRunners().listRunnerApplicationsForRepo(OWNER, NAME))
                .thenReturn(List.of(application));

        final List<GitHubRunnerApplication> applications = runners.applications();

        assertThat(applications).containsExactly(application);
    }

    @Test
    void createRegistrationToken_shouldReturnTheToken_whenCalled() throws IOException {
        final GitHubAuthenticationToken registration = mock(GitHubAuthenticationToken.class);
        when(github.actions().selfHostedRunners().createRegistrationTokenForRepo(OWNER, NAME))
                .thenReturn(registration);

        final GitHubAuthenticationToken result = runners.createRegistrationToken();

        assertThat(result).isSameAs(registration);
    }

    @Test
    void createRemovalToken_shouldReturnTheToken_whenCalled() throws IOException {
        final GitHubAuthenticationToken removal = mock(GitHubAuthenticationToken.class);
        when(github.actions().selfHostedRunners().createRemoveTokenForRepo(OWNER, NAME))
                .thenReturn(removal);

        final GitHubAuthenticationToken result = runners.createRemovalToken();

        assertThat(result).isSameAs(removal);
    }

    @Test
    void forOrganization_shouldReturnTheOrganizationRunners_whenCalled() throws IOException {
        final GitHubRunner listed = RunnerFixtures.runner();
        when(github.actions().selfHostedRunners().listSelfHostedRunnersForOrg("acme").stream())
                .thenReturn(Stream.of(listed));

        final List<SelfHostedRunner> all =
                SelfHostedRunners.forOrganization(sdk, "acme").all().toList();

        assertThat(all)
                .singleElement()
                .satisfies(runner -> assertThat(runner.response()).isSameAs(listed));
    }

    @Test
    void forOrganization_shouldThrowIllegalArgumentException_whenLoginIsBlank() {
        final Throwable thrown = catchThrowable(() -> SelfHostedRunners.forOrganization(sdk, " "));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("login");
    }

    @Test
    void forOrganization_shouldThrowNullPointerException_whenSdkIsNull() {
        final Throwable thrown = catchThrowable(() -> SelfHostedRunners.forOrganization(null, "acme"));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("sdk");
    }

    @Test
    void forRepository_shouldThrowNullPointerException_whenRepositoryIsNull() {
        final Throwable thrown = catchThrowable(() -> SelfHostedRunners.forRepository(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("repository");
    }
}
