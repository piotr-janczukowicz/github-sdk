package io.github.piotr_janczukowicz.github.sdk.actions;

import static io.github.piotr_janczukowicz.github.sdk.internal.Resources.requirePresent;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.actions.GitHubJob;
import io.github.piotr_janczukowicz.github.api.actions.GitHubJobConclusion;
import io.github.piotr_janczukowicz.github.api.actions.GitHubJobStatus;
import io.github.piotr_janczukowicz.github.api.actions.GitHubJobStep;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import io.github.piotr_janczukowicz.github.sdk.internal.Internals;
import io.github.piotr_janczukowicz.util.ListUtils;
import java.io.IOException;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/**
 * A job of a {@link WorkflowRun}. The object is immutable and is either loaded or a handle; it keeps the data of the
 * moment it was built. A loaded job holds GitHub's response, and {@link #response()} gives it complete for every field
 * the accessors here do not cover. A handle holds only the repository and the id: {@link #repository()}, {@link #id()},
 * {@link #find()}, {@link #refresh()} and the actions work on it, and the other accessors and {@link #response()} throw
 * {@link IllegalStateException} until {@link #find()} loads the job.
 */
public final class WorkflowJob {

    static {
        Internals.registerJobFactory((repository, id) -> new WorkflowJob(repository, id, null));
    }

    private final Repository repository;
    private final long id;
    private final @Nullable GitHubJob response;

    /**
     * Wraps a response. Applications normally get this object from the object that owns it; call the constructor only
     * to wrap a response that was loaded some other way.
     *
     * @param repository the repository the object belongs to
     * @param response the response record the object is built from
     * @throws NullPointerException if an argument is {@code null}
     */
    public WorkflowJob(final Repository repository, final GitHubJob response) {
        this(repository, requireNonNull(response, "response").id(), response);
    }

    private WorkflowJob(final Repository repository, final long id, final @Nullable GitHubJob response) {
        this.repository = requireNonNull(repository, "repository");
        this.id = id;
        this.response = response;
    }

    /**
     * Returns the repository the job belongs to.
     *
     * @return the repository
     */
    public Repository repository() {
        return repository;
    }

    /**
     * Returns the job id.
     *
     * @return the id
     */
    public long id() {
        return id;
    }

    /**
     * Returns the id of the run the job belongs to.
     *
     * @return the run id
     * @throws IllegalStateException if this is a handle that was not loaded with {@link #find()}
     */
    public long runId() {
        return loaded().runId();
    }

    /**
     * Returns the name of the job.
     *
     * @return the name
     * @throws IllegalStateException if this is a handle that was not loaded with {@link #find()}
     */
    public String name() {
        return loaded().name();
    }

    /**
     * Returns how far the job has come, as the client decoded it. The client maps a value it does not know to its own
     * {@code UNRECOGNIZED} constant.
     *
     * @return the status
     * @throws IllegalStateException if this is a handle that was not loaded with {@link #find()}
     */
    public GitHubJobStatus status() {
        return loaded().status();
    }

    /**
     * Returns the outcome of a finished job, as the client decoded it. The client maps a value it does not know to its
     * own {@code UNRECOGNIZED} constant.
     *
     * @return the conclusion, or empty while the job has not completed
     * @throws IllegalStateException if this is a handle that was not loaded with {@link #find()}
     */
    public Optional<GitHubJobConclusion> conclusion() {
        return Optional.ofNullable(loaded().conclusion());
    }

    /**
     * Tells whether the job has finished.
     *
     * @return {@code true} when the status is {@code COMPLETED}
     * @throws IllegalStateException if this is a handle that was not loaded with {@link #find()}
     */
    public boolean isCompleted() {
        return loaded().status() == GitHubJobStatus.COMPLETED;
    }

    /**
     * Tells whether the job finished and passed.
     *
     * @return {@code true} when the conclusion is {@code SUCCESS}
     * @throws IllegalStateException if this is a handle that was not loaded with {@link #find()}
     */
    public boolean isSuccessful() {
        return loaded().conclusion() == GitHubJobConclusion.SUCCESS;
    }

    /**
     * Returns the steps of the job.
     *
     * @return the steps, empty when GitHub reports none
     * @throws IllegalStateException if this is a handle that was not loaded with {@link #find()}
     */
    public List<GitHubJobStep> steps() {
        final List<GitHubJobStep> steps = loaded().steps();
        return ListUtils.orEmpty(steps);
    }

    /**
     * Loads the job ({@code GET /repos/{owner}/{repo}/actions/jobs/{job_id}}). This object is not changed.
     *
     * @return the loaded job, or empty when GitHub answers HTTP 404
     * @throws IOException if the transport fails
     */
    public Optional<WorkflowJob> find() throws IOException {
        return github().actions()
                .workflowJobs()
                .getJobForWorkflowRun(repository.owner(), repository.name(), id)
                .map(found -> new WorkflowJob(repository, found));
    }

    /**
     * Loads the job again ({@code GET /repos/{owner}/{repo}/actions/jobs/{job_id}}), or for the first time when this is
     * a handle. This object is not changed.
     *
     * @return the job as GitHub holds it now
     * @throws IllegalStateException if the job is gone
     * @throws IOException if the transport fails
     */
    public WorkflowJob refresh() throws IOException {
        return requirePresent(find(), "Workflow job " + id);
    }

    /**
     * Runs the job again ({@code POST /repos/{owner}/{repo}/actions/jobs/{job_id}/rerun}). This object is not changed.
     *
     * @return the job as GitHub holds it afterwards
     * @throws IllegalStateException if the job is gone
     * @throws IOException if the transport fails
     */
    public WorkflowJob rerun() throws IOException {
        github().actions().workflowRuns().reRunJobForWorkflowRun(repository.owner(), repository.name(), id());
        return refresh();
    }

    /**
     * Asks for the link to the logs of the job as plain text ({@code GET
     * /repos/{owner}/{repo}/actions/jobs/{job_id}/logs}). The link is short-lived and carries a signed token that
     * grants access without authentication, so treat it as a secret: do not log it or put it in a message, and fetch it
     * without the Authorization header of the client. This method downloads nothing.
     *
     * @return the link GitHub redirects to
     * @throws IOException if the transport fails
     */
    public URI requestLogsUrl() throws IOException {
        return github().actions()
                .workflowJobs()
                .downloadJobLogsForWorkflowRun(repository.owner(), repository.name(), id());
    }

    /**
     * Returns the time the workflow job was created.
     *
     * @return the creation time
     * @throws IllegalStateException if this is a handle that was not loaded with {@link #find()}
     */
    public Instant createdAt() {
        return loaded().createdAt();
    }

    /**
     * Returns the complete response this object was built from.
     *
     * @return the response record
     * @throws IllegalStateException if this is a handle that was not loaded with {@link #find()}
     */
    public GitHubJob response() {
        return loaded();
    }

    private GitHub github() {
        return Internals.github(repository);
    }

    private GitHubJob loaded() {
        if (response == null) {
            throw new IllegalStateException("Workflow job " + id + " is not loaded; call find()");
        }
        return response;
    }
}
