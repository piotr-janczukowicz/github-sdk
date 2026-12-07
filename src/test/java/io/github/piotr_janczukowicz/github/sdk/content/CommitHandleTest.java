package io.github.piotr_janczukowicz.github.sdk.content;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.checks.GitHubCheckRun;
import io.github.piotr_janczukowicz.github.api.common.GitHubCommit;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import io.github.piotr_janczukowicz.github.sdk.checks.CheckRun;
import io.github.piotr_janczukowicz.github.sdk.internal.Internals;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

@UnitTest
class CommitHandleTest {

    private static final String OWNER = "octocat";
    private static final String NAME = "hello-world";
    private static final String SHA = RepositoryContentFixtures.SHA;

    private final GitHub github = mock(GitHub.class, RETURNS_DEEP_STUBS);
    private final Repository repository = GitHubSdk.of(github).repository(OWNER, NAME);
    private final Commit handle = Internals.commitHandle(repository, SHA);

    @Test
    void accessors_shouldReturnTheIdentity_whenCommitIsAHandle() {
        final String sha = handle.sha();

        assertSoftly(softly -> {
            softly.assertThat(sha).isEqualTo(SHA);
            softly.assertThat(handle.repository()).isSameAs(repository);
        });
    }

    @Test
    void response_shouldThrowIllegalStateException_whenCommitIsAHandle() {
        final Throwable thrown = catchThrowable(handle::response);

        assertThat(thrown)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Commit " + SHA + " is not loaded; call find()");
    }

    @Test
    void find_shouldReturnLoadedCommit_whenGitHubHasIt() throws IOException {
        final GitHubCommit loaded = RepositoryContentFixtures.commit();
        when(github.commits().commit().getCommit(OWNER, NAME, SHA)).thenReturn(Optional.of(loaded));

        final Optional<Commit> found = handle.find();

        assertThat(found.map(Commit::response)).containsSame(loaded);
    }

    @Test
    void find_shouldReturnEmpty_whenGitHubAnswers404() throws IOException {
        when(github.commits().commit().getCommit(OWNER, NAME, SHA)).thenReturn(Optional.empty());

        final Optional<Commit> found = handle.find();

        assertThat(found).isEmpty();
    }

    @Test
    void checkRuns_shouldListBySha_whenCommitIsAHandle() throws IOException {
        final GitHubCheckRun listed = RepositoryContentFixtures.checkRun();
        when(github.checks().runs().listForRef(OWNER, NAME, SHA).stream()).thenReturn(Stream.of(listed));

        final List<CheckRun> checkRuns = handle.checkRuns().toList();

        assertThat(checkRuns)
                .singleElement()
                .satisfies(checkRun -> assertThat(checkRun.response()).isSameAs(listed));
    }

    @Test
    void commitHandle_shouldMakeNoRequest_whenBuilt() {
        final GitHub client = mock(GitHub.class);
        final Repository quiet = GitHubSdk.of(client).repository(OWNER, NAME);

        final Commit built = Internals.commitHandle(quiet, SHA);

        assertThat(built.sha()).isEqualTo(SHA);
        verifyNoInteractions(client);
    }

    @Test
    void commitHandle_shouldThrowIllegalArgumentException_whenShaIsBlank() {
        final Throwable thrown = catchThrowable(() -> Internals.commitHandle(repository, " "));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("sha");
    }
}
