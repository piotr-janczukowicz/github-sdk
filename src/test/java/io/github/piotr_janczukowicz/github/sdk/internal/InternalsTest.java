package io.github.piotr_janczukowicz.github.sdk.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.Mockito.mock;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.common.GitHubRepositoryRuleEnforcement;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubRepositoryRulesetPayloadTarget;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.Organization;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import io.github.piotr_janczukowicz.github.sdk.gists.GistDraft;
import io.github.piotr_janczukowicz.github.sdk.git.CommitDraft;
import io.github.piotr_janczukowicz.github.sdk.rulesets.RulesetDraft;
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

        assertThat(Internals.github(sdk)).isSameAs(github);
    }

    @Test
    void newGistDraft_shouldReturnADraft_whenTheSdkIsGiven() {
        final GitHubSdk sdk = GitHubSdk.of(mock(GitHub.class));

        final GistDraft draft = Internals.newGistDraft(sdk);

        assertThat(draft).isNotNull();
    }

    @Test
    void newGistDraft_shouldThrowNullPointerException_whenTheSdkIsNull() {
        final Throwable thrown = catchThrowable(() -> Internals.newGistDraft(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("sdk");
    }

    @Test
    void newCommitDraft_shouldReturnADraft_whenTheArgumentsAreValid() {
        final Repository repository = GitHubSdk.of(mock(GitHub.class)).repository("octocat", "hello-world");

        final CommitDraft draft = Internals.newCommitDraft(repository, "main", "Message");

        assertThat(draft).isNotNull();
    }

    @Test
    void newCommitDraft_shouldThrowIllegalArgumentException_whenTheBranchIsBlank() {
        final Repository repository = GitHubSdk.of(mock(GitHub.class)).repository("octocat", "hello-world");

        final Throwable thrown = catchThrowable(() -> Internals.newCommitDraft(repository, " ", "Message"));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("branch");
    }

    @Test
    void newRulesetDraft_shouldReturnADraft_whenTheArgumentsAreValid() {
        final Repository repository = GitHubSdk.of(mock(GitHub.class)).repository("octocat", "hello-world");

        final RulesetDraft draft = Internals.newRulesetDraft(
                repository,
                "protect-main",
                GitHubRepositoryRulesetPayloadTarget.BRANCH,
                GitHubRepositoryRuleEnforcement.ACTIVE);

        assertThat(draft).isNotNull();
    }

    @Test
    void newRulesetDraft_shouldThrowIllegalArgumentException_whenTheNameIsBlank() {
        final Repository repository = GitHubSdk.of(mock(GitHub.class)).repository("octocat", "hello-world");

        final Throwable thrown = catchThrowable(() -> Internals.newRulesetDraft(
                repository, " ", GitHubRepositoryRulesetPayloadTarget.BRANCH, GitHubRepositoryRuleEnforcement.ACTIVE));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("name");
    }

    @Test
    void registerCommitDraftFactory_shouldKeepTheFirstFactory_whenAnotherOneIsRegisteredLater() {
        final Repository repository = GitHubSdk.of(mock(GitHub.class)).repository("octocat", "hello-world");
        Internals.newCommitDraft(repository, "main", "Message");

        Internals.registerCommitDraftFactory((owner, branch, message) -> null);

        assertThat(Internals.newCommitDraft(repository, "main", "Message")).isNotNull();
    }

    @Test
    void registerUserFactory_shouldKeepTheFirstFactory_whenAnotherOneIsRegisteredLater() {
        final GitHubSdk sdk = GitHubSdk.of(mock(GitHub.class));
        Internals.userHandle(sdk, "octocat");

        Internals.registerUserFactory((owner, login) -> null);

        assertThat(Internals.userHandle(sdk, "octocat")).isNotNull();
    }

    @Test
    void registerTeamFactory_shouldKeepTheFirstFactory_whenAnotherOneIsRegisteredLater() {
        final Organization organization = GitHubSdk.of(mock(GitHub.class)).organization("octo-org");
        Internals.teamHandle(organization, "core");

        Internals.registerTeamFactory((owner, slug) -> null);

        assertThat(Internals.teamHandle(organization, "core")).isNotNull();
    }

    @Test
    void registerLabelFactory_shouldKeepTheFirstFactory_whenAnotherOneIsRegisteredLater() {
        final Repository repository = GitHubSdk.of(mock(GitHub.class)).repository("octocat", "hello-world");
        Internals.labelHandle(repository, "bug");

        Internals.registerLabelFactory((owner, name) -> null);

        assertThat(Internals.labelHandle(repository, "bug")).isNotNull();
    }

    @Test
    void registerCommitFactory_shouldKeepTheFirstFactory_whenAnotherOneIsRegisteredLater() {
        final Repository repository = GitHubSdk.of(mock(GitHub.class)).repository("octocat", "hello-world");
        Internals.commitHandle(repository, "abc123");

        Internals.registerCommitFactory((owner, sha) -> null);

        assertThat(Internals.commitHandle(repository, "abc123")).isNotNull();
    }

    @Test
    void registerJobFactory_shouldKeepTheFirstFactory_whenAnotherOneIsRegisteredLater() {
        final Repository repository = GitHubSdk.of(mock(GitHub.class)).repository("octocat", "hello-world");
        Internals.jobHandle(repository, 4L);

        Internals.registerJobFactory((owner, id) -> null);

        assertThat(Internals.jobHandle(repository, 4L)).isNotNull();
    }

    @Test
    void initialize_shouldThrowIllegalStateException_whenTheClassIsNotAccessible() throws ClassNotFoundException {
        final Class<?> hidden = Class.forName("io.github.piotr_janczukowicz.github.sdk.reactions.ReactionTarget");

        final Throwable thrown = catchThrowable(() -> Internals.initialize(hidden));

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("ReactionTarget");
    }
}
