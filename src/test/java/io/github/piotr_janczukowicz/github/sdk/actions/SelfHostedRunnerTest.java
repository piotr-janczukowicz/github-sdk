package io.github.piotr_janczukowicz.github.sdk.actions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.actions.GitHubAddCustomLabelsToSelfHostedRunnerForRepoPayload;
import io.github.piotr_janczukowicz.github.api.actions.GitHubRunner;
import io.github.piotr_janczukowicz.github.api.actions.GitHubRunnerLabels;
import io.github.piotr_janczukowicz.github.api.actions.GitHubSetCustomLabelsForSelfHostedRunnerForRepoPayload;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

@UnitTest
class SelfHostedRunnerTest {

    private static final String OWNER = "octocat";
    private static final String NAME = "hello-world";
    private static final long ID = RunnerFixtures.RUNNER_ID;

    private final GitHub github = mock(GitHub.class, RETURNS_DEEP_STUBS);
    private final GitHubSdk sdk = GitHubSdk.of(github);
    private final Repository repository = sdk.repository(OWNER, NAME);
    private final SelfHostedRunners runners = repository.selfHostedRunners();
    private final GitHubRunner response = RunnerFixtures.runner();
    private final SelfHostedRunner sut = new SelfHostedRunner(runners, response);

    @Test
    void accessors_shouldExposeTheResponse_whenRunnerIsLoaded() {
        assertSoftly(softly -> {
            softly.assertThat(sut.id()).isEqualTo(ID);
            softly.assertThat(sut.name()).isEqualTo("build-1");
            softly.assertThat(sut.os()).isEqualTo("linux");
            softly.assertThat(sut.status()).isEqualTo("online");
            softly.assertThat(sut.isBusy()).isTrue();
            softly.assertThat(sut.labels()).hasSize(1);
            softly.assertThat(sut.response()).isSameAs(response);
        });
    }

    @Test
    void selfHostedRunners_shouldReturnTheRunnersTheRunnerWasMadeFrom_whenCalled() {
        assertThat(sut.selfHostedRunners()).isSameAs(runners);
    }

    @Test
    void constructor_shouldThrowNullPointerException_whenResponseIsNull() {
        final Throwable thrown = catchThrowable(() -> new SelfHostedRunner(runners, null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("response");
    }

    @Test
    void refresh_shouldReturnTheReloadedRunner_whenItExists() throws IOException {
        final GitHubRunner reloaded = RunnerFixtures.runner();
        when(github.actions().selfHostedRunners().getSelfHostedRunnerForRepo(OWNER, NAME, ID))
                .thenReturn(Optional.of(reloaded));

        final SelfHostedRunner result = sut.refresh();

        assertThat(result.response()).isSameAs(reloaded);
    }

    @Test
    void refresh_shouldThrowIllegalStateException_whenTheRunnerIsGone() throws IOException {
        when(github.actions().selfHostedRunners().getSelfHostedRunnerForRepo(OWNER, NAME, ID))
                .thenReturn(Optional.empty());

        final Throwable thrown = catchThrowable(sut::refresh);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("is gone");
    }

    @Test
    void addLabels_shouldReturnTheLabels_whenCalled() throws IOException {
        final GitHubRunnerLabels labels = mock(GitHubRunnerLabels.class);
        when(github.actions()
                        .selfHostedRunners()
                        .addCustomLabelsToSelfHostedRunnerForRepo(
                                OWNER,
                                NAME,
                                ID,
                                new GitHubAddCustomLabelsToSelfHostedRunnerForRepoPayload(List.of("gpu"))))
                .thenReturn(labels);

        final GitHubRunnerLabels result = sut.addLabels("gpu");

        assertThat(result).isSameAs(labels);
    }

    @Test
    void replaceLabels_shouldReturnTheLabels_whenCalled() throws IOException {
        final GitHubRunnerLabels labels = mock(GitHubRunnerLabels.class);
        when(github.actions()
                        .selfHostedRunners()
                        .setCustomLabelsForSelfHostedRunnerForRepo(
                                OWNER,
                                NAME,
                                ID,
                                new GitHubSetCustomLabelsForSelfHostedRunnerForRepoPayload(List.of("gpu"))))
                .thenReturn(labels);

        final GitHubRunnerLabels result = sut.replaceLabels(List.of("gpu"));

        assertThat(result).isSameAs(labels);
    }

    @Test
    void replaceLabels_shouldSendAnEmptyList_whenNoLabelIsGiven() throws IOException {
        final GitHubRunnerLabels labels = mock(GitHubRunnerLabels.class);
        when(github.actions()
                        .selfHostedRunners()
                        .setCustomLabelsForSelfHostedRunnerForRepo(
                                OWNER, NAME, ID, new GitHubSetCustomLabelsForSelfHostedRunnerForRepoPayload(List.of())))
                .thenReturn(labels);

        final GitHubRunnerLabels result = sut.replaceLabels(List.of());

        assertThat(result).isSameAs(labels);
    }

    @Test
    void removeLabel_shouldReturnTheLabels_whenCalled() throws IOException {
        final GitHubRunnerLabels labels = mock(GitHubRunnerLabels.class);
        when(github.actions().selfHostedRunners().removeCustomLabelFromSelfHostedRunnerForRepo(OWNER, NAME, ID, "gpu"))
                .thenReturn(labels);

        final GitHubRunnerLabels result = sut.removeLabel("gpu");

        assertThat(result).isSameAs(labels);
    }

    @Test
    void removeAllLabels_shouldReturnTheLabels_whenCalled() throws IOException {
        final GitHubRunnerLabels labels = mock(GitHubRunnerLabels.class);
        when(github.actions().selfHostedRunners().removeAllCustomLabelsFromSelfHostedRunnerForRepo(OWNER, NAME, ID))
                .thenReturn(labels);

        final GitHubRunnerLabels result = sut.removeAllLabels();

        assertThat(result).isSameAs(labels);
    }

    @Test
    void addLabels_shouldThrowNullPointerException_whenLabelsAreNull() {
        final Throwable thrown = catchThrowable(() -> sut.addLabels(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("labels");
    }

    @Test
    void replaceLabels_shouldThrowNullPointerException_whenLabelsAreNull() {
        final Throwable thrown = catchThrowable(() -> sut.replaceLabels(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("labels");
    }

    @Test
    void addLabels_shouldThrowNullPointerException_whenALabelIsNull() {
        final List<String> labels = Arrays.asList("gpu", null);

        final Throwable thrown = catchThrowable(() -> sut.addLabels(labels.toArray(String[]::new)));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("labels");
    }

    @Test
    void replaceLabels_shouldThrowNullPointerException_whenALabelIsNull() {
        final List<String> labels = Arrays.asList("gpu", null);

        final Throwable thrown = catchThrowable(() -> sut.replaceLabels(labels));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("labels");
    }

    @Test
    void removeLabel_shouldThrowIllegalArgumentException_whenLabelIsBlank() {
        final Throwable thrown = catchThrowable(() -> sut.removeLabel(" "));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("label");
    }

    @Test
    void delete_shouldDeleteTheRunner_whenCalled() throws IOException {
        sut.delete();

        verify(github.actions().selfHostedRunners()).deleteSelfHostedRunnerFromRepo(OWNER, NAME, ID);
    }

    @Test
    void addLabels_shouldThrowIllegalArgumentException_whenTheListIsEmpty() {
        final Throwable thrown = catchThrowable(() -> sut.addLabels());

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("labels");
    }

    @Test
    void addLabels_shouldThrowIllegalArgumentException_whenALabelIsBlank() {
        final List<String> labels = List.of("gpu", " ");

        final Throwable thrown = catchThrowable(() -> sut.addLabels(labels.toArray(String[]::new)));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("labels");
    }

    @Test
    void replaceLabels_shouldThrowIllegalArgumentException_whenALabelIsBlank() {
        final Throwable thrown = catchThrowable(() -> sut.replaceLabels(List.of(" ")));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("labels");
    }
}
