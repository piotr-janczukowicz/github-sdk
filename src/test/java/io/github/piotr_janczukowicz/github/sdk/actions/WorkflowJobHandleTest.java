package io.github.piotr_janczukowicz.github.sdk.actions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.actions.GitHubActionsWorkflowJobsApi;
import io.github.piotr_janczukowicz.github.api.actions.GitHubJob;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import io.github.piotr_janczukowicz.github.sdk.internal.Internals;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import java.net.URI;
import java.util.Optional;
import org.junit.jupiter.api.Test;

@UnitTest
class WorkflowJobHandleTest {

    private static final String OWNER = "octocat";
    private static final String NAME = "hello-world";
    private static final long ID = ActionsFixtures.JOB_ID;

    private final GitHub github = mock(GitHub.class, RETURNS_DEEP_STUBS);
    private final Repository repository = GitHubSdk.of(github).repository(OWNER, NAME);
    private final WorkflowJob handle = Internals.jobHandle(repository, ID);

    @Test
    void accessors_shouldReturnTheIdentity_whenJobIsAHandle() {
        final long id = handle.id();

        assertSoftly(softly -> {
            softly.assertThat(id).isEqualTo(ID);
            softly.assertThat(handle.repository()).isSameAs(repository);
        });
    }

    @Test
    void response_shouldThrowIllegalStateException_whenJobIsAHandle() {
        final Throwable thrown = catchThrowable(handle::response);

        assertThat(thrown)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Workflow job " + ID + " is not loaded; call find()");
    }

    @Test
    void find_shouldReturnLoadedJob_whenGitHubHasIt() throws IOException {
        final GitHubJob loaded = ActionsFixtures.job();
        final GitHubActionsWorkflowJobsApi jobs = github.actions().workflowJobs();
        doReturn(Optional.of(loaded)).when(jobs).getJobForWorkflowRun(OWNER, NAME, ID);

        final Optional<WorkflowJob> found = handle.find();

        assertThat(found.map(WorkflowJob::response)).containsSame(loaded);
    }

    @Test
    void find_shouldReturnEmpty_whenGitHubAnswers404() throws IOException {
        final GitHubActionsWorkflowJobsApi jobs = github.actions().workflowJobs();
        doReturn(Optional.empty()).when(jobs).getJobForWorkflowRun(OWNER, NAME, ID);

        final Optional<WorkflowJob> found = handle.find();

        assertThat(found).isEmpty();
    }

    @Test
    void refresh_shouldLoadTheJob_whenJobIsAHandle() throws IOException {
        final GitHubJob loaded = ActionsFixtures.job();
        final GitHubActionsWorkflowJobsApi jobs = github.actions().workflowJobs();
        doReturn(Optional.of(loaded)).when(jobs).getJobForWorkflowRun(OWNER, NAME, ID);

        final WorkflowJob refreshed = handle.refresh();

        assertThat(refreshed.response()).isSameAs(loaded);
    }

    @Test
    void requestLogsUrl_shouldAskById_whenJobIsAHandle() throws IOException {
        final URI link = URI.create("https://logs.example.com/job/9009.txt");
        final GitHubActionsWorkflowJobsApi jobs = github.actions().workflowJobs();
        doReturn(link).when(jobs).downloadJobLogsForWorkflowRun(OWNER, NAME, ID);

        final URI result = handle.requestLogsUrl();

        assertThat(result).isEqualTo(link);
    }

    @Test
    void jobHandle_shouldMakeNoRequest_whenBuilt() {
        final GitHub client = mock(GitHub.class);
        final Repository quiet = GitHubSdk.of(client).repository(OWNER, NAME);

        final WorkflowJob built = Internals.jobHandle(quiet, ID);

        assertThat(built.id()).isEqualTo(ID);
        verifyNoInteractions(client);
    }

    @Test
    void jobHandle_shouldThrowNullPointerException_whenRepositoryIsNull() {
        final Throwable thrown = catchThrowable(() -> Internals.jobHandle(null, ID));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("repository");
    }
}
