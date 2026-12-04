package io.github.piotr_janczukowicz.github.sdk.pulls;

import static io.github.piotr_janczukowicz.github.sdk.internal.Resources.requirePresent;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireAtLeast;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonEmpty;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNotBlank;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNotBlankElements;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.common.GitHubCommit;
import io.github.piotr_janczukowicz.github.api.common.GitHubDiffEntry;
import io.github.piotr_janczukowicz.github.api.common.GitHubPullRequestUpdateState;
import io.github.piotr_janczukowicz.github.api.common.GitHubSimpleUser;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubCreateReviewCommentPayload;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubCreateReviewCommentPayloadBuilder;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubCreateReviewPayload;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubCreateReviewPayloadBuilder;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubMergePullRequestAsyncPayload;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubMergePullRequestAsyncPayloadBuilder;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubMergePullRequestPayload;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubMergePullRequestPayloadBuilder;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubPullRequest;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubPullRequestBranchUpdateResult;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubPullRequestMergeAsyncResult;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubPullRequestMergeMethod;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubPullRequestReviewEvent;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubPullRequestReviewRequest;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubRemoveReviewersPayloadBuilder;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubRequestReviewersPayloadBuilder;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubUpdatePullRequestBranchPayload;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubUpdatePullRequestPayload;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubUpdatePullRequestPayloadBuilder;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import io.github.piotr_janczukowicz.github.sdk.internal.Internals;
import io.github.piotr_janczukowicz.github.sdk.issues.Issue;
import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;

/**
 * A pull request of a {@link Repository}, as GitHub returned it. The object is immutable: it keeps the data of the
 * moment it was loaded, and {@link #response()} gives the complete response for every field the accessors here do not
 * cover.
 */
public final class PullRequest {

    private static final int MINIMUM_LINE = 1;
    private static final String METHOD_PARAMETER = "method";

    private final Repository repository;
    private final GitHubPullRequest response;

    /**
     * Wraps a response. Applications normally get this object from the object that owns it; call the constructor only
     * to wrap a response that was loaded some other way.
     *
     * @param repository the repository the object belongs to
     * @param response the response record the object is built from
     * @throws NullPointerException if an argument is {@code null}
     */
    public PullRequest(final Repository repository, final GitHubPullRequest response) {
        this.repository = requireNonNull(repository, "repository");
        this.response = requireNonNull(response, "response");
    }

    /**
     * Returns the repository the pull request belongs to.
     *
     * @return the repository
     */
    public Repository repository() {
        return repository;
    }

    /**
     * Returns the pull request number within its repository.
     *
     * @return the number
     */
    public int number() {
        return response.number();
    }

    /**
     * Returns the pull request title.
     *
     * @return the title
     */
    public String title() {
        return response.title();
    }

    /**
     * Returns the pull request state as the client decoded it. A merged pull request is closed; {@link #isMerged()}
     * tells the two apart. The client maps a state it does not know to its own {@code UNRECOGNIZED} constant.
     *
     * @return the state
     */
    public GitHubPullRequestUpdateState state() {
        return response.state();
    }

    /**
     * Returns the user who opened the pull request.
     *
     * @return the author
     */
    public GitHubSimpleUser author() {
        return response.user();
    }

    /**
     * Tells whether the pull request is a draft.
     *
     * @return {@code true} for a draft
     */
    public boolean isDraft() {
        return Boolean.TRUE.equals(response.draft());
    }

    /**
     * Tells whether the pull request was merged, as of the moment it was loaded.
     *
     * @return {@code true} when merged
     */
    public boolean isMerged() {
        return response.merged();
    }

    /**
     * Loads the pull request again ({@code GET /repos/{owner}/{repo}/pulls/{pull_number}}). This object is not changed.
     *
     * @return the pull request as GitHub holds it now
     * @throws IOException if the transport fails
     * @throws IllegalStateException if the pull request is gone
     */
    public PullRequest refresh() throws IOException {
        return requirePresent(repository.pullRequest(number()), "Pull request " + number());
    }

    /**
     * Lists the changed files ({@code GET /repos/{owner}/{repo}/pulls/{pull_number}/files}). Pages are fetched only as
     * the stream is consumed; transport failures during iteration are {@link java.io.UncheckedIOException}.
     *
     * @return the changed files
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<GitHubDiffEntry> files() throws IOException {
        return github()
                .pullRequests()
                .pullRequest()
                .listFiles(repository.owner(), repository.name(), number())
                .stream();
    }

    /**
     * Lists the commits ({@code GET /repos/{owner}/{repo}/pulls/{pull_number}/commits}). Pages are fetched only as the
     * stream is consumed; transport failures during iteration are {@link java.io.UncheckedIOException}.
     *
     * @return the commits, oldest first
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<GitHubCommit> commits() throws IOException {
        return github()
                .pullRequests()
                .pullRequest()
                .listCommits(repository.owner(), repository.name(), number())
                .stream();
    }

    /**
     * Starts a change of several fields at once; nothing is sent until {@link PullRequestUpdate#send()}.
     *
     * @return a new update for this pull request
     */
    public PullRequestUpdate update() {
        return new PullRequestUpdate(this);
    }

    /**
     * Closes the pull request ({@code PATCH /repos/{owner}/{repo}/pulls/{pull_number}}). This object is not changed.
     *
     * @return the pull request as GitHub returned it after the change
     * @throws IOException if the transport fails
     */
    public PullRequest close() throws IOException {
        return apply(GitHubUpdatePullRequestPayloadBuilder.builder()
                .state(GitHubPullRequestUpdateState.CLOSED)
                .build());
    }

    /**
     * Reopens the pull request ({@code PATCH /repos/{owner}/{repo}/pulls/{pull_number}}). This object is not changed.
     *
     * @return the pull request as GitHub returned it after the change
     * @throws IOException if the transport fails
     */
    public PullRequest reopen() throws IOException {
        return apply(GitHubUpdatePullRequestPayloadBuilder.builder()
                .state(GitHubPullRequestUpdateState.OPEN)
                .build());
    }

    /**
     * Merges the pull request ({@code PUT /repos/{owner}/{repo}/pulls/{pull_number}/merge}) with GitHub's default
     * commit message and loads it again. This object is not changed.
     *
     * @param method how to merge
     * @return the pull request as GitHub holds it after the merge
     * @throws NullPointerException if {@code method} is {@code null}
     * @throws IOException if the transport fails
     * @throws IllegalStateException if the pull request is gone after the merge
     */
    public PullRequest merge(final GitHubPullRequestMergeMethod method) throws IOException {
        return sendMerge(GitHubMergePullRequestPayloadBuilder.builder()
                .mergeMethod(requireNonNull(method, METHOD_PARAMETER))
                .build());
    }

    /**
     * Merges the pull request ({@code PUT /repos/{owner}/{repo}/pulls/{pull_number}/merge}) with a commit message and
     * loads it again. This object is not changed.
     *
     * @param method how to merge
     * @param commitMessage the extra detail for the merge commit
     * @return the pull request as GitHub holds it after the merge
     * @throws NullPointerException if {@code method} or {@code commitMessage} is {@code null}
     * @throws IOException if the transport fails
     * @throws IllegalStateException if the pull request is gone after the merge
     */
    public PullRequest merge(final GitHubPullRequestMergeMethod method, final String commitMessage) throws IOException {
        return sendMerge(GitHubMergePullRequestPayloadBuilder.builder()
                .commitMessage(requireNonNull(commitMessage, "commitMessage"))
                .mergeMethod(requireNonNull(method, METHOD_PARAMETER))
                .build());
    }

    /**
     * Lists the reviews ({@code GET /repos/{owner}/{repo}/pulls/{pull_number}/reviews}). Pages are fetched only as the
     * stream is consumed; transport failures during iteration are {@link java.io.UncheckedIOException}.
     *
     * @return the reviews, oldest first
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<PullRequestReview> reviews() throws IOException {
        return github().pullRequests().reviews().listReviews(repository.owner(), repository.name(), number()).stream()
                .map(listed -> new PullRequestReview(this, listed));
    }

    /**
     * Loads one review ({@code GET /repos/{owner}/{repo}/pulls/{pull_number}/reviews/{review_id}}).
     *
     * @param id the review id
     * @return the review, or empty when GitHub has none with this id
     * @throws IOException if the transport fails
     */
    public Optional<PullRequestReview> review(final long id) throws IOException {
        return github().pullRequests()
                .reviews()
                .getReview(repository.owner(), repository.name(), number(), id)
                .map(loaded -> new PullRequestReview(this, loaded));
    }

    /**
     * Reviews the pull request with no text and submits the review at once ({@code POST
     * /repos/{owner}/{repo}/pulls/{pull_number}/reviews}). This object is not changed.
     *
     * @param event what the review says; GitHub requires text for every event but
     *     {@link GitHubPullRequestReviewEvent#APPROVE}, so use {@link #createReview(GitHubPullRequestReviewEvent,
     *     String)} for the others
     * @return the submitted review
     * @throws NullPointerException if {@code event} is {@code null}
     * @throws IOException if the transport fails
     */
    public PullRequestReview createReview(final GitHubPullRequestReviewEvent event) throws IOException {
        return createReview(event, null);
    }

    /**
     * Reviews the pull request and submits the review at once ({@code POST
     * /repos/{owner}/{repo}/pulls/{pull_number}/reviews}). This object is not changed.
     *
     * @param event what the review says
     * @param body the review text in Markdown, or {@code null} for none
     * @return the submitted review
     * @throws NullPointerException if {@code event} is {@code null}
     * @throws IOException if the transport fails
     */
    public PullRequestReview createReview(final GitHubPullRequestReviewEvent event, final @Nullable String body)
            throws IOException {
        return postReview(GitHubCreateReviewPayloadBuilder.builder()
                .body(body)
                .event(requireNonNull(event, "event"))
                .build());
    }

    /**
     * Starts a review that stays pending, visible only to its author, until
     * {@link PullRequestReview#submit(GitHubPullRequestReviewEvent)} is called ({@code POST
     * /repos/{owner}/{repo}/pulls/{pull_number}/reviews}). This object is not changed.
     *
     * @param body the review text in Markdown, or {@code null} for none
     * @return the pending review
     * @throws IOException if the transport fails
     */
    public PullRequestReview createPendingReview(final @Nullable String body) throws IOException {
        return postReview(GitHubCreateReviewPayloadBuilder.builder().body(body).build());
    }

    /**
     * Lists the inline comments on the diff, from every review ({@code GET
     * /repos/{owner}/{repo}/pulls/{pull_number}/comments}). Pages are fetched only as the stream is consumed; transport
     * failures during iteration are {@link java.io.UncheckedIOException}.
     *
     * @return the comments, oldest first
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<PullRequestReviewComment> reviewComments() throws IOException {
        return github()
                .pullRequests()
                .comments()
                .listReviewComments(repository.owner(), repository.name(), number())
                .stream()
                .map(listed -> new PullRequestReviewComment(this, listed));
    }

    /**
     * Adds an inline comment on one line of the diff, outside any review ({@code POST
     * /repos/{owner}/{repo}/pulls/{pull_number}/comments}). This object is not changed.
     *
     * @param commitId the sha of the commit to comment on, usually the head of the pull request
     * @param path the file path, relative to the repository root
     * @param line the line in the file to comment on
     * @param body the comment text in Markdown
     * @return the new comment
     * @throws NullPointerException if an argument is {@code null}
     * @throws IllegalArgumentException if {@code commitId}, {@code path} or {@code body} is blank, or {@code line} is
     *     below 1
     * @throws IOException if the transport fails
     */
    public PullRequestReviewComment commentOnLine(
            final String commitId, final String path, final int line, final String body) throws IOException {
        requireAtLeast(line, MINIMUM_LINE, "line");
        final GitHubCreateReviewCommentPayload payload = GitHubCreateReviewCommentPayloadBuilder.builder()
                .body(requireNotBlank(body, "body"))
                .commitId(requireNotBlank(commitId, "commitId"))
                .path(requireNotBlank(path, "path"))
                .line(line)
                .build();
        return new PullRequestReviewComment(
                this,
                github().pullRequests()
                        .comments()
                        .createReviewComment(repository.owner(), repository.name(), number(), payload));
    }

    /**
     * Loads the users and teams whose review is requested ({@code GET
     * /repos/{owner}/{repo}/pulls/{pull_number}/requested_reviewers}). This object is not changed.
     *
     * @return the requested reviewers, as the client returned them
     * @throws IOException if the transport fails
     */
    public GitHubPullRequestReviewRequest reviewRequests() throws IOException {
        return github().pullRequests()
                .reviewRequests()
                .listRequestedReviewers(repository.owner(), repository.name(), number());
    }

    /**
     * Requests reviews from users ({@code POST /repos/{owner}/{repo}/pulls/{pull_number}/requested_reviewers}) and
     * loads the pull request again. This object is not changed.
     *
     * @param logins the user logins
     * @return the pull request as GitHub holds it after the request
     * @throws IllegalArgumentException if no login is given or a login is blank
     * @throws NullPointerException if a login is {@code null}
     * @throws IllegalStateException if the pull request is gone after the request
     * @throws IOException if the transport fails
     */
    public PullRequest requestReviewers(final String... logins) throws IOException {
        github().pullRequests()
                .reviewRequests()
                .requestReviewers(
                        repository.owner(),
                        repository.name(),
                        number(),
                        GitHubRequestReviewersPayloadBuilder.builder()
                                .reviewers(requireLogins(logins))
                                .build());
        return refresh();
    }

    /**
     * Removes requested reviewers ({@code DELETE /repos/{owner}/{repo}/pulls/{pull_number}/requested_reviewers}) and
     * loads the pull request again. This object is not changed.
     *
     * @param logins the user logins
     * @return the pull request as GitHub holds it after the change
     * @throws IllegalArgumentException if no login is given or a login is blank
     * @throws NullPointerException if a login is {@code null}
     * @throws IllegalStateException if the pull request is gone after the change
     * @throws IOException if the transport fails
     */
    public PullRequest removeReviewers(final String... logins) throws IOException {
        github().pullRequests()
                .reviewRequests()
                .removeRequestedReviewers(
                        repository.owner(),
                        repository.name(),
                        number(),
                        GitHubRemoveReviewersPayloadBuilder.builder()
                                .reviewers(requireLogins(logins))
                                .build());
        return refresh();
    }

    /**
     * Loads the issue that stands behind this pull request. A pull request is an issue, so its conversation comments
     * are the issue's comments: use {@link Issue#comment(String)} and {@link Issue#comments()} on the result.
     *
     * @return the issue with the same number
     * @throws IOException if the transport fails
     * @throws IllegalStateException if the issue is gone
     */
    public Issue issue() throws IOException {
        return requirePresent(repository.issue(number()), "Issue " + number() + " of the pull request");
    }

    /**
     * Loads the pull request as a unified diff ({@code GET /repos/{owner}/{repo}/pulls/{pull_number}} with the diff
     * media type). The text is held in memory, so a very large diff can exceed the response limit of the client.
     *
     * @return the diff, or empty when GitHub answers HTTP 404
     * @throws IOException if the transport fails
     */
    public Optional<String> diff() throws IOException {
        return github().pullRequests().pullRequest().getDiff(repository.owner(), repository.name(), number());
    }

    /**
     * Loads the pull request as a patch series ({@code GET /repos/{owner}/{repo}/pulls/{pull_number}} with the patch
     * media type). The text is held in memory, so a very large patch can exceed the response limit of the client.
     *
     * @return the patch, or empty when GitHub answers HTTP 404
     * @throws IOException if the transport fails
     */
    public Optional<String> patch() throws IOException {
        return github().pullRequests().pullRequest().getPatch(repository.owner(), repository.name(), number());
    }

    /**
     * Asks GitHub to merge the base branch into the head branch ({@code PUT
     * /repos/{owner}/{repo}/pulls/{pull_number}/update-branch}). GitHub does the update in the background and answers
     * with a message at once, so the pull request is not changed when this returns; call {@link #refresh()} later. This
     * object is not changed.
     *
     * @return GitHub's answer, a message and a URL
     * @throws IOException if the transport fails
     */
    public GitHubPullRequestBranchUpdateResult updateBranch() throws IOException {
        return github().pullRequests().pullRequest().updateBranch(repository.owner(), repository.name(), number());
    }

    /**
     * Asks GitHub to merge the base branch into the head branch, but only when the head still is at the given commit
     * ({@code PUT /repos/{owner}/{repo}/pulls/{pull_number}/update-branch}). GitHub refuses the update when the head
     * has moved. See {@link #updateBranch()} for the background update.
     *
     * @param expectedHeadSha the commit the head is expected to be at
     * @return GitHub's answer, a message and a URL
     * @throws NullPointerException if {@code expectedHeadSha} is {@code null}
     * @throws IllegalArgumentException if {@code expectedHeadSha} is blank
     * @throws IOException if the transport fails
     */
    public GitHubPullRequestBranchUpdateResult updateBranch(final String expectedHeadSha) throws IOException {
        final GitHubUpdatePullRequestBranchPayload payload =
                new GitHubUpdatePullRequestBranchPayload(requireNotBlank(expectedHeadSha, "expectedHeadSha"));
        return github().pullRequests()
                .pullRequest()
                .updateBranch(repository.owner(), repository.name(), number(), payload);
    }

    /**
     * Merges the pull request in the background or puts it into the merge queue ({@code PUT
     * /repos/{owner}/{repo}/pulls/{pull_number}/merge-async}). Available on GitHub.com and GitHub Enterprise Cloud
     * only. The answer holds a status and details; when it is accepted, the details carry a UUID for
     * {@link #mergeAsyncResult(String)}. This object is not changed.
     *
     * @param method how to merge
     * @return GitHub's answer as the client record
     * @throws NullPointerException if {@code method} is {@code null}
     * @throws UnsupportedOperationException if the client is limited to another flavor of GitHub
     * @throws IOException if the transport fails
     */
    public GitHubPullRequestMergeAsyncResult mergeAsync(final GitHubPullRequestMergeMethod method) throws IOException {
        return mergeAsync(GitHubMergePullRequestAsyncPayloadBuilder.builder()
                .mergeMethod(requireNonNull(method, METHOD_PARAMETER))
                .build());
    }

    /**
     * Merges the pull request in the background with every option the client offers, such as the merge queue action and
     * bypassing rules ({@code PUT /repos/{owner}/{repo}/pulls/{pull_number}/merge-async}). Available on GitHub.com and
     * GitHub Enterprise Cloud only. This object is not changed.
     *
     * @param payload the merge options
     * @return GitHub's answer as the client record
     * @throws NullPointerException if {@code payload} is {@code null}
     * @throws UnsupportedOperationException if the client is limited to another flavor of GitHub
     * @throws IOException if the transport fails
     */
    public GitHubPullRequestMergeAsyncResult mergeAsync(final GitHubMergePullRequestAsyncPayload payload)
            throws IOException {
        return github().pullRequests()
                .pullRequest()
                .mergeAsync(repository.owner(), repository.name(), number(), requireNonNull(payload, "payload"));
    }

    /**
     * Loads the result of a background merge ({@code GET
     * /repos/{owner}/{repo}/pulls/{pull_number}/merge-async/{uuid}}). Available on GitHub.com and GitHub Enterprise
     * Cloud only.
     *
     * @param uuid the UUID from the details of {@link #mergeAsync(GitHubPullRequestMergeMethod)}
     * @return the result, or empty when GitHub answers HTTP 404
     * @throws NullPointerException if {@code uuid} is {@code null}
     * @throws IllegalArgumentException if {@code uuid} is blank
     * @throws UnsupportedOperationException if the client is limited to another flavor of GitHub
     * @throws IOException if the transport fails
     */
    public Optional<GitHubPullRequestMergeAsyncResult> mergeAsyncResult(final String uuid) throws IOException {
        return github().pullRequests()
                .pullRequest()
                .getMergeAsyncResult(repository.owner(), repository.name(), number(), requireNotBlank(uuid, "uuid"));
    }

    /**
     * Returns the body.
     *
     * @return the body, or empty when the pull request has none
     */
    public Optional<String> body() {
        return Optional.ofNullable(response.body());
    }

    /**
     * Returns the name of the branch the pull request merges into.
     *
     * @return the base branch name
     */
    public String base() {
        return response.base().ref();
    }

    /**
     * Tells whether maintainers may push to the head branch.
     *
     * @return {@code true} when maintainers may push to the head branch
     */
    public boolean maintainerCanModify() {
        return response.maintainerCanModify();
    }

    /**
     * Returns the time the pull request was created.
     *
     * @return the creation time
     */
    public Instant createdAt() {
        return response.createdAt();
    }

    /**
     * Returns the time the pull request was last updated.
     *
     * @return the time of the last update
     */
    public Instant updatedAt() {
        return response.updatedAt();
    }

    /**
     * Returns the complete response this object was built from.
     *
     * @return the response record
     */
    public GitHubPullRequest response() {
        return response;
    }

    PullRequest apply(final GitHubUpdatePullRequestPayload payload) throws IOException {
        return new PullRequest(
                repository,
                github().pullRequests().pullRequest().update(repository.owner(), repository.name(), number(), payload));
    }

    private PullRequestReview postReview(final GitHubCreateReviewPayload payload) throws IOException {
        return new PullRequestReview(
                this,
                github().pullRequests()
                        .reviews()
                        .createReview(repository.owner(), repository.name(), number(), payload));
    }

    private PullRequest sendMerge(final GitHubMergePullRequestPayload payload) throws IOException {
        github().pullRequests().pullRequest().merge(repository.owner(), repository.name(), number(), payload);
        return refresh();
    }

    private GitHub github() {
        return Internals.github(repository);
    }

    private static List<String> requireLogins(final String... logins) {
        return requireNonEmpty(requireNotBlankElements(logins, "logins"), "logins");
    }
}
