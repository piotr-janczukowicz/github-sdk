package io.github.piotr_janczukowicz.github.sdk.content;

import static io.github.piotr_janczukowicz.util.ValidationUtils.requireAtLeast;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNotBlank;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.checks.GitHubListCheckRunsForRefFilter;
import io.github.piotr_janczukowicz.github.api.checks.GitHubListCheckRunsForRefFilterBuilder;
import io.github.piotr_janczukowicz.github.api.commits.GitHubCommitStatusState;
import io.github.piotr_janczukowicz.github.api.commits.GitHubCreateCommitCommentPayload;
import io.github.piotr_janczukowicz.github.api.commits.GitHubCreateCommitCommentPayloadBuilder;
import io.github.piotr_janczukowicz.github.api.commits.GitHubCreateCommitStatusPayload;
import io.github.piotr_janczukowicz.github.api.commits.GitHubCreateCommitStatusPayloadBuilder;
import io.github.piotr_janczukowicz.github.api.common.GitHubCommit;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import io.github.piotr_janczukowicz.github.sdk.User;
import io.github.piotr_janczukowicz.github.sdk.checks.CheckRun;
import io.github.piotr_janczukowicz.github.sdk.checks.CheckSuite;
import io.github.piotr_janczukowicz.github.sdk.checks.CombinedStatus;
import io.github.piotr_janczukowicz.github.sdk.checks.CommitStatus;
import io.github.piotr_janczukowicz.github.sdk.internal.Handles;
import io.github.piotr_janczukowicz.github.sdk.internal.Internals;
import io.github.piotr_janczukowicz.json.OptionalNull;
import java.io.IOException;
import java.util.Optional;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;

/**
 * A commit of a {@link Repository}. The object is immutable and is either loaded or a handle; a commit never changes,
 * so it has no {@code refresh()}. A loaded commit holds GitHub's response, and {@link #response()} gives it complete
 * for every field the accessors here do not cover. A handle holds only the repository and the SHA:
 * {@link #repository()}, {@link #sha()}, {@link #find()}, the listings and the actions work on it, and
 * {@link #message()}, {@link #author()} and {@link #response()} throw {@link IllegalStateException} until
 * {@link #find()} loads the commit.
 */
public final class Commit {

    static {
        Internals.registerCommitFactory((repository, sha) -> new Commit(repository, requireNotBlank(sha, "sha"), null));
    }

    private final Repository repository;
    private final String sha;
    private final @Nullable GitHubCommit response;

    /**
     * Wraps a response. Applications normally get this object from the object that owns it; call the constructor only
     * to wrap a response that was loaded some other way.
     *
     * @param repository the repository the object belongs to
     * @param response the response record the object is built from
     * @throws NullPointerException if an argument is {@code null}
     */
    public Commit(final Repository repository, final GitHubCommit response) {
        this(repository, requireNonNull(response, "response").sha(), response);
    }

    private Commit(final Repository repository, final String sha, final @Nullable GitHubCommit response) {
        this.repository = requireNonNull(repository, "repository");
        this.sha = sha;
        this.response = response;
    }

    /**
     * Returns the repository the commit belongs to.
     *
     * @return the repository
     */
    public Repository repository() {
        return repository;
    }

    /**
     * Returns the commit hash.
     *
     * @return the SHA
     */
    public String sha() {
        return sha;
    }

    /**
     * Loads the commit ({@code GET /repos/{owner}/{repo}/commits/{ref}}). This object is not changed.
     *
     * @return the loaded commit, or empty when GitHub answers HTTP 404
     * @throws IOException if the transport fails
     */
    public Optional<Commit> find() throws IOException {
        return repository.commit(sha);
    }

    /**
     * Returns the commit message.
     *
     * @return the message
     * @throws IllegalStateException if this is a handle that was not loaded with {@link #find()}
     */
    public String message() {
        return loaded().commit().message();
    }

    /**
     * Returns the GitHub user who wrote the commit.
     *
     * @return a handle of the author, or empty when the commit is not linked to a GitHub user
     * @throws IllegalStateException if this is a handle that was not loaded with {@link #find()}
     */
    public Optional<User> author() {
        return Handles.user(Internals.sdk(repository), loaded().author());
    }

    /**
     * Lists the check runs of the commit ({@code GET /repos/{owner}/{repo}/commits/{ref}/check-runs}). The stream is
     * lazy and can be used once.
     *
     * @return the check runs
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<CheckRun> checkRuns() throws IOException {
        return github().checks().runs().listForRef(repository.owner(), repository.name(), sha()).stream()
                .map(listed -> new CheckRun(repository, listed));
    }

    /**
     * Lists the check runs of the commit that have one name ({@code GET
     * /repos/{owner}/{repo}/commits/{ref}/check-runs?check_name=...}). The stream is lazy and can be used once.
     *
     * @param name the name of the check, for example {@code build}
     * @return the check runs with this name
     * @throws NullPointerException if {@code name} is {@code null}
     * @throws IllegalArgumentException if {@code name} is blank
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<CheckRun> checkRuns(final String name) throws IOException {
        final GitHubListCheckRunsForRefFilter filter = GitHubListCheckRunsForRefFilterBuilder.builder()
                .checkName(requireNotBlank(name, "name"))
                .build();
        return github().checks().runs().listForRef(repository.owner(), repository.name(), sha(), filter).stream()
                .map(listed -> new CheckRun(repository, listed));
    }

    /**
     * Lists every status that services reported for the commit ({@code GET
     * /repos/{owner}/{repo}/commits/{ref}/statuses}). The stream is lazy and can be used once.
     *
     * @return the statuses, newest first
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<CommitStatus> statuses() throws IOException {
        return github()
                .commits()
                .statuses()
                .listCommitStatusesForRef(repository.owner(), repository.name(), sha())
                .stream()
                .map(listed -> new CommitStatus(this, listed));
    }

    /**
     * Loads the combined state of the commit's statuses ({@code GET /repos/{owner}/{repo}/commits/{ref}/status}).
     *
     * @return the combined status, or empty when GitHub does not have the commit
     * @throws IOException if the transport fails
     */
    public Optional<CombinedStatus> combinedStatus() throws IOException {
        return github().commits()
                .statuses()
                .getCombinedStatusForRef(repository.owner(), repository.name(), sha())
                .map(loaded -> new CombinedStatus(this, loaded));
    }

    /**
     * Reports a status for the commit with no description or link ({@code POST /repos/{owner}/{repo}/statuses/{sha}}).
     * This object is not changed.
     *
     * @param state the state to report
     * @param context the name of the service or check that reports, for example {@code ci/build}
     * @return the new status
     * @throws NullPointerException if {@code state} or {@code context} is {@code null}
     * @throws IllegalArgumentException if {@code context} is blank
     * @throws IOException if the transport fails
     */
    public CommitStatus createStatus(final GitHubCommitStatusState state, final String context) throws IOException {
        return createStatus(state, context, null, null);
    }

    /**
     * Reports a status for the commit ({@code POST /repos/{owner}/{repo}/statuses/{sha}}). This object is not changed.
     *
     * @param state the state to report
     * @param context the name of the service or check that reports, for example {@code ci/build}
     * @param description a short description, or {@code null} for none
     * @param targetUrl a link to the service's page about the status, or {@code null} for none
     * @return the new status
     * @throws NullPointerException if {@code state} is {@code null}
     * @throws IllegalArgumentException if {@code context} is blank
     * @throws IOException if the transport fails
     */
    public CommitStatus createStatus(
            final GitHubCommitStatusState state,
            final String context,
            final @Nullable String description,
            final @Nullable String targetUrl)
            throws IOException {
        final GitHubCreateCommitStatusPayload payload = GitHubCreateCommitStatusPayloadBuilder.builder()
                .state(requireNonNull(state, "state"))
                .targetUrl(targetUrl == null ? null : OptionalNull.of(targetUrl))
                .description(description == null ? null : OptionalNull.of(description))
                .context(requireNotBlank(context, "context"))
                .build();
        return new CommitStatus(
                this,
                github().commits()
                        .statuses()
                        .createCommitStatus(repository.owner(), repository.name(), sha(), payload));
    }

    /**
     * Lists the comments on the commit ({@code GET /repos/{owner}/{repo}/commits/{commit_sha}/comments}). The stream is
     * lazy and can be used once.
     *
     * @return the comments, oldest first
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<CommitComment> comments() throws IOException {
        return github()
                .commits()
                .comments()
                .listCommentsForCommit(repository.owner(), repository.name(), sha())
                .stream()
                .map(listed -> new CommitComment(repository, listed));
    }

    /**
     * Comments on the commit as a whole ({@code POST /repos/{owner}/{repo}/commits/{commit_sha}/comments}).
     *
     * @param body the comment text
     * @return the new comment
     * @throws NullPointerException if {@code body} is {@code null}
     * @throws IllegalArgumentException if {@code body} is blank
     * @throws IOException if the transport fails
     */
    public CommitComment comment(final String body) throws IOException {
        return createComment(GitHubCreateCommitCommentPayloadBuilder.builder()
                .body(requireNotBlank(body, "body"))
                .build());
    }

    /**
     * Comments on a line of a file in the commit ({@code POST /repos/{owner}/{repo}/commits/{commit_sha}/comments}).
     *
     * @param body the comment text
     * @param path the path of the file
     * @param line the line of the file
     * @return the new comment
     * @throws NullPointerException if {@code body} or {@code path} is {@code null}
     * @throws IllegalArgumentException if {@code body} or {@code path} is blank, or {@code line} is less than 1
     * @throws IOException if the transport fails
     */
    public CommitComment comment(final String body, final String path, final int line) throws IOException {
        return createComment(GitHubCreateCommitCommentPayloadBuilder.builder()
                .body(requireNotBlank(body, "body"))
                .path(requireNotBlank(path, "path"))
                .line(requireAtLeast(line, 1, "line"))
                .build());
    }

    /**
     * Lists the check suites of the commit ({@code GET /repos/{owner}/{repo}/commits/{ref}/check-suites}). The stream
     * is lazy and can be used once.
     *
     * @return the check suites
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<CheckSuite> checkSuites() throws IOException {
        return github().checks().suites().listSuitesForRef(repository.owner(), repository.name(), sha()).stream()
                .map(listed -> new CheckSuite(repository, listed));
    }

    /**
     * Returns the complete response this object was built from.
     *
     * @return the response record
     * @throws IllegalStateException if this is a handle that was not loaded with {@link #find()}
     */
    public GitHubCommit response() {
        return loaded();
    }

    private CommitComment createComment(final GitHubCreateCommitCommentPayload payload) throws IOException {
        return new CommitComment(
                repository,
                github().commits()
                        .comments()
                        .createCommitComment(repository.owner(), repository.name(), sha(), payload));
    }

    private GitHub github() {
        return Internals.github(repository);
    }

    private GitHubCommit loaded() {
        if (response == null) {
            throw new IllegalStateException("Commit " + sha + " is not loaded; call find()");
        }
        return response;
    }
}
