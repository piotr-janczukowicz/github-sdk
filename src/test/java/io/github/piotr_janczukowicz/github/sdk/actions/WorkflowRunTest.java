package io.github.piotr_janczukowicz.github.sdk.actions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.actions.GitHubActionsWorkflowRunsApi;
import io.github.piotr_janczukowicz.github.api.actions.GitHubArtifact;
import io.github.piotr_janczukowicz.github.api.actions.GitHubJob;
import io.github.piotr_janczukowicz.github.api.actions.GitHubJobFilterMode;
import io.github.piotr_janczukowicz.github.api.actions.GitHubListJobsForWorkflowRunFilter;
import io.github.piotr_janczukowicz.github.api.actions.GitHubReRunWorkflowFailedJobsPayload;
import io.github.piotr_janczukowicz.github.api.actions.GitHubReRunWorkflowPayload;
import io.github.piotr_janczukowicz.github.api.actions.GitHubWorkflowRun;
import io.github.piotr_janczukowicz.github.api.actions.GitHubWorkflowRunBuilder;
import io.github.piotr_janczukowicz.github.api.common.GitHubCheckSuiteConclusion;
import io.github.piotr_janczukowicz.github.api.common.GitHubCheckSuiteStatus;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import io.github.piotr_janczukowicz.github.sdk.fixtures.ActionsFixtures;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

@UnitTest
class WorkflowRunTest {

    private static final String OWNER = "octocat";
    private static final String NAME = "hello-world";
    private static final long ID = ActionsFixtures.RUN_ID;

    private final GitHub github = mock(GitHub.class, RETURNS_DEEP_STUBS);
    private final Repository repository = GitHubSdk.of(github).repository(OWNER, NAME);
    private final GitHubWorkflowRun response = ActionsFixtures.workflowRun();
    private final WorkflowRun sut = new WorkflowRun(repository, response);

    @Test
    void accessors_shouldExposeTheResponse_whenRunIsLoaded() {
        assertSoftly(softly -> {
            softly.assertThat(sut.repository()).isSameAs(repository);
            softly.assertThat(sut.id()).isEqualTo(ID);
            softly.assertThat(sut.workflowId()).isEqualTo(ActionsFixtures.WORKFLOW_ID);
            softly.assertThat(sut.name()).hasValue("build");
            softly.assertThat(sut.headBranch()).hasValue("main");
            softly.assertThat(sut.headSha()).isEqualTo(ActionsFixtures.SHA);
            softly.assertThat(sut.event()).isEqualTo("push");
            softly.assertThat(sut.status()).hasValue(GitHubCheckSuiteStatus.COMPLETED);
            softly.assertThat(sut.conclusion()).hasValue(GitHubCheckSuiteConclusion.SUCCESS);
            softly.assertThat(sut.runNumber()).isEqualTo(12);
            softly.assertThat(sut.runAttempt()).hasValue(1);
            softly.assertThat(sut.htmlUrl()).endsWith("/actions/runs/8008");
            softly.assertThat(sut.response()).isSameAs(response);
        });
    }

    @Test
    void constructor_shouldThrowNullPointerException_whenRepositoryIsNull() {
        final Throwable thrown = catchThrowable(() -> new WorkflowRun(null, response));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("repository");
    }

    @Test
    void constructor_shouldThrowNullPointerException_whenResponseIsNull() {
        final Throwable thrown = catchThrowable(() -> new WorkflowRun(repository, null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("response");
    }

    @Test
    void name_shouldBeEmpty_whenGitHubReportsNone() {
        final GitHubWorkflowRun bare =
                GitHubWorkflowRunBuilder.builder(response).name(null).build();
        final WorkflowRun run = new WorkflowRun(repository, bare);

        final Optional<String> result = run.name();

        assertThat(result).isEmpty();
    }

    @Test
    void headBranch_shouldBeEmpty_whenGitHubReportsNone() {
        final GitHubWorkflowRun bare =
                GitHubWorkflowRunBuilder.builder(response).headBranch(null).build();
        final WorkflowRun run = new WorkflowRun(repository, bare);

        final Optional<String> result = run.headBranch();

        assertThat(result).isEmpty();
    }

    @Test
    void status_shouldBeEmpty_whenGitHubReportsNone() {
        final GitHubWorkflowRun bare =
                GitHubWorkflowRunBuilder.builder(response).status(null).build();
        final WorkflowRun run = new WorkflowRun(repository, bare);

        final Optional<GitHubCheckSuiteStatus> result = run.status();

        assertThat(result).isEmpty();
    }

    @Test
    void conclusion_shouldBeEmpty_whenGitHubReportsNone() {
        final GitHubWorkflowRun bare =
                GitHubWorkflowRunBuilder.builder(response).conclusion(null).build();
        final WorkflowRun run = new WorkflowRun(repository, bare);

        final Optional<GitHubCheckSuiteConclusion> result = run.conclusion();

        assertThat(result).isEmpty();
    }

    @Test
    void runAttempt_shouldBeEmpty_whenGitHubReportsNone() {
        final GitHubWorkflowRun bare =
                GitHubWorkflowRunBuilder.builder(response).runAttempt(null).build();
        final WorkflowRun run = new WorkflowRun(repository, bare);

        final OptionalInt result = run.runAttempt();

        assertThat(result).isEmpty();
    }

    @Test
    void isCompleted_shouldBeTrue_whenTheStatusIsCompleted() {
        final boolean result = sut.isCompleted();

        assertThat(result).isTrue();
    }

    @Test
    void isCompleted_shouldBeFalse_whenTheRunIsInProgress() {
        final WorkflowRun running = run(GitHubCheckSuiteStatus.IN_PROGRESS, null);

        final boolean result = running.isCompleted();

        assertThat(result).isFalse();
    }

    @Test
    void isSuccessful_shouldBeTrue_whenTheConclusionIsSuccess() {
        final boolean result = sut.isSuccessful();

        assertThat(result).isTrue();
    }

    @Test
    void isSuccessful_shouldBeFalse_whenTheConclusionIsFailure() {
        final WorkflowRun failed = run(GitHubCheckSuiteStatus.COMPLETED, GitHubCheckSuiteConclusion.FAILURE);

        final boolean result = failed.isSuccessful();

        assertThat(result).isFalse();
    }

    @Test
    void isSuccessful_shouldBeFalse_whenTheRunIsInProgress() {
        final WorkflowRun running = run(GitHubCheckSuiteStatus.IN_PROGRESS, null);

        final boolean result = running.isSuccessful();

        assertThat(result).isFalse();
    }

    @Test
    void refresh_shouldReturnTheReloadedRun_whenItExists() throws IOException {
        final GitHubWorkflowRun reloaded = ActionsFixtures.workflowRunWith(GitHubCheckSuiteStatus.QUEUED, null);
        final GitHubActionsWorkflowRunsApi runs = github.actions().workflowRuns();
        doReturn(Optional.of(reloaded)).when(runs).getWorkflowRun(OWNER, NAME, ID);

        final WorkflowRun result = sut.refresh();

        assertSoftly(softly -> {
            softly.assertThat(result.response()).isSameAs(reloaded);
            softly.assertThat(result.repository()).isSameAs(repository);
        });
    }

    @Test
    void refresh_shouldThrowIllegalStateException_whenTheRunIsGone() throws IOException {
        final GitHubActionsWorkflowRunsApi runs = github.actions().workflowRuns();
        doReturn(Optional.empty()).when(runs).getWorkflowRun(OWNER, NAME, ID);

        final Throwable thrown = catchThrowable(sut::refresh);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("is gone");
    }

    @Test
    void attempt_shouldReturnTheAttempt_whenGitHubHasIt() throws IOException {
        final GitHubWorkflowRun earlier = ActionsFixtures.workflowRun();
        final GitHubActionsWorkflowRunsApi runs = github.actions().workflowRuns();
        doReturn(Optional.of(earlier)).when(runs).getWorkflowRunAttempt(OWNER, NAME, ID, 1L);

        final Optional<WorkflowRun> found = sut.attempt(1L);

        assertThat(found).get().extracting(WorkflowRun::response).isSameAs(earlier);
    }

    @Test
    void attempt_shouldBeEmpty_whenGitHubDoesNotHaveIt() throws IOException {
        final GitHubActionsWorkflowRunsApi runs = github.actions().workflowRuns();
        doReturn(Optional.empty()).when(runs).getWorkflowRunAttempt(OWNER, NAME, ID, 9L);

        final Optional<WorkflowRun> found = sut.attempt(9L);

        assertThat(found).isEmpty();
    }

    @Test
    void cancel_shouldCancelAndReturnTheRun_whenCalled() throws IOException {
        final GitHubActionsWorkflowRunsApi runs = reloadable(ActionsFixtures.workflowRunWith(
                GitHubCheckSuiteStatus.COMPLETED, GitHubCheckSuiteConclusion.CANCELLED));

        final WorkflowRun result = sut.cancel();

        assertThat(result.conclusion()).hasValue(GitHubCheckSuiteConclusion.CANCELLED);
        verify(runs).cancelWorkflowRun(OWNER, NAME, ID);
    }

    @Test
    void forceCancel_shouldForceCancelAndReturnTheRun_whenCalled() throws IOException {
        final GitHubActionsWorkflowRunsApi runs = reloadable(ActionsFixtures.workflowRunWith(
                GitHubCheckSuiteStatus.COMPLETED, GitHubCheckSuiteConclusion.CANCELLED));

        final WorkflowRun result = sut.forceCancel();

        assertThat(result.conclusion()).hasValue(GitHubCheckSuiteConclusion.CANCELLED);
        verify(runs).forceCancelWorkflowRun(OWNER, NAME, ID);
    }

    @Test
    void rerun_shouldRunWithoutDebugLogging_whenNoFlagIsGiven() throws IOException {
        final GitHubActionsWorkflowRunsApi runs =
                reloadable(ActionsFixtures.workflowRunWith(GitHubCheckSuiteStatus.QUEUED, null));

        final WorkflowRun result = sut.rerun();

        assertThat(result.status()).hasValue(GitHubCheckSuiteStatus.QUEUED);
        verify(runs).reRunWorkflow(OWNER, NAME, ID, new GitHubReRunWorkflowPayload(false));
    }

    @Test
    void rerun_shouldEnableDebugLogging_whenAskedTo() throws IOException {
        final GitHubActionsWorkflowRunsApi runs =
                reloadable(ActionsFixtures.workflowRunWith(GitHubCheckSuiteStatus.QUEUED, null));

        final WorkflowRun result = sut.rerun(true);

        assertThat(result.status()).hasValue(GitHubCheckSuiteStatus.QUEUED);
        verify(runs).reRunWorkflow(OWNER, NAME, ID, new GitHubReRunWorkflowPayload(true));
    }

    @Test
    void rerunFailedJobs_shouldRunWithoutDebugLogging_whenNoFlagIsGiven() throws IOException {
        final GitHubActionsWorkflowRunsApi runs =
                reloadable(ActionsFixtures.workflowRunWith(GitHubCheckSuiteStatus.QUEUED, null));

        final WorkflowRun result = sut.rerunFailedJobs();

        assertThat(result.status()).hasValue(GitHubCheckSuiteStatus.QUEUED);
        verify(runs).reRunWorkflowFailedJobs(OWNER, NAME, ID, new GitHubReRunWorkflowFailedJobsPayload(false));
    }

    @Test
    void rerunFailedJobs_shouldEnableDebugLogging_whenAskedTo() throws IOException {
        final GitHubActionsWorkflowRunsApi runs =
                reloadable(ActionsFixtures.workflowRunWith(GitHubCheckSuiteStatus.QUEUED, null));

        final WorkflowRun result = sut.rerunFailedJobs(true);

        assertThat(result.status()).hasValue(GitHubCheckSuiteStatus.QUEUED);
        verify(runs).reRunWorkflowFailedJobs(OWNER, NAME, ID, new GitHubReRunWorkflowFailedJobsPayload(true));
    }

    @Test
    void delete_shouldDeleteTheRun_whenCalled() throws IOException {
        final GitHubActionsWorkflowRunsApi runs = github.actions().workflowRuns();

        sut.delete();

        verify(runs).deleteWorkflowRun(OWNER, NAME, ID);
    }

    @Test
    void jobs_shouldStreamTheJobsOfTheLatestAttempt_whenTheyExist() throws IOException {
        final GitHubJob listed = ActionsFixtures.job();
        when(github
                        .actions()
                        .workflowJobs()
                        .listJobsForWorkflowRun(
                                eq(OWNER),
                                eq(NAME),
                                eq(ID),
                                eq(new GitHubListJobsForWorkflowRunFilter(GitHubJobFilterMode.LATEST)))
                        .stream())
                .thenReturn(Stream.of(listed));

        final List<WorkflowJob> jobs = sut.jobs().toList();

        assertThat(jobs)
                .singleElement()
                .satisfies(job -> assertSoftly(softly -> {
                    softly.assertThat(job.response()).isSameAs(listed);
                    softly.assertThat(job.repository()).isSameAs(repository);
                }));
    }

    @Test
    void jobs_shouldStreamTheJobsOfThatAttempt_whenAnAttemptIsGiven() throws IOException {
        final GitHubJob listed = ActionsFixtures.job();
        when(github
                        .actions()
                        .workflowJobs()
                        .listJobsForWorkflowRunAttempt(eq(OWNER), eq(NAME), eq(ID), eq(2L))
                        .stream())
                .thenReturn(Stream.of(listed));

        final List<WorkflowJob> jobs = sut.jobs(2L).toList();

        assertThat(jobs)
                .singleElement()
                .satisfies(job -> assertThat(job.response()).isSameAs(listed));
    }

    @Test
    void artifacts_shouldStreamTheArtifacts_whenTheyExist() throws IOException {
        final GitHubArtifact listed = ActionsFixtures.artifact();
        when(github.actions().artifacts().listWorkflowRunArtifacts(eq(OWNER), eq(NAME), eq(ID)).stream())
                .thenReturn(Stream.of(listed));

        final List<Artifact> artifacts = sut.artifacts().toList();

        assertThat(artifacts)
                .singleElement()
                .satisfies(artifact -> assertSoftly(softly -> {
                    softly.assertThat(artifact.response()).isSameAs(listed);
                    softly.assertThat(artifact.repository()).isSameAs(repository);
                }));
    }

    @Test
    void requestLogsUrl_shouldReturnTheRedirectLink_whenCalled() throws IOException {
        final URI link = URI.create("https://logs.example.com/run/8008.zip");
        final GitHubActionsWorkflowRunsApi runs = github.actions().workflowRuns();
        doReturn(link).when(runs).downloadWorkflowRunLogs(OWNER, NAME, ID);

        final URI result = sut.requestLogsUrl();

        assertThat(result).isEqualTo(link);
    }

    @Test
    void deleteLogs_shouldDeleteTheLogs_whenCalled() throws IOException {
        final GitHubActionsWorkflowRunsApi runs = github.actions().workflowRuns();

        sut.deleteLogs();

        verify(runs).deleteWorkflowRunLogs(OWNER, NAME, ID);
    }

    @Test
    void attempt_shouldThrowIllegalArgumentException_whenTheAttemptIsBelowOne() {
        final Throwable thrown = catchThrowable(() -> sut.attempt(0));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("attempt");
    }

    @Test
    void jobs_shouldThrowIllegalArgumentException_whenTheAttemptIsBelowOne() {
        final Throwable thrown = catchThrowable(() -> sut.jobs(-1));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("attempt");
    }

    private WorkflowRun run(final GitHubCheckSuiteStatus status, final GitHubCheckSuiteConclusion conclusion) {
        return new WorkflowRun(repository, ActionsFixtures.workflowRunWith(status, conclusion));
    }

    private GitHubActionsWorkflowRunsApi reloadable(final GitHubWorkflowRun reloaded) throws IOException {
        final GitHubActionsWorkflowRunsApi runs = github.actions().workflowRuns();
        doReturn(Optional.of(reloaded)).when(runs).getWorkflowRun(OWNER, NAME, ID);
        return runs;
    }
}
