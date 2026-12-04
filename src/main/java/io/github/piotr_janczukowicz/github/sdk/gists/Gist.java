package io.github.piotr_janczukowicz.github.sdk.gists;

import static io.github.piotr_janczukowicz.github.sdk.internal.Resources.requirePresent;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNotBlank;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.common.GitHubSimpleUser;
import io.github.piotr_janczukowicz.github.api.gists.GitHubCreateCommentPayload;
import io.github.piotr_janczukowicz.github.api.gists.GitHubGistCommit;
import io.github.piotr_janczukowicz.github.api.gists.GitHubGistSimple;
import io.github.piotr_janczukowicz.github.api.gists.GitHubGistSimpleFile;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.internal.Internals;
import io.github.piotr_janczukowicz.util.MapUtils;
import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;

/**
 * A gist, as GitHub returned it. The object is immutable, and {@link #response()} gives the complete response for every
 * field the accessors here do not cover.
 */
public final class Gist {

    private static final String SHA = "sha";

    private final GitHubSdk sdk;
    private final GitHubGistSimple response;

    /**
     * Wraps a response. Applications normally get this object from the object that owns it; call the constructor only
     * to wrap a response that was loaded some other way.
     *
     * @param sdk the SDK that makes the calls
     * @param response the response record the object is built from
     * @throws NullPointerException if an argument is {@code null}
     */
    public Gist(final GitHubSdk sdk, final GitHubGistSimple response) {
        this.sdk = requireNonNull(sdk, "sdk");
        this.response = requireNonNull(response, "response");
    }

    /**
     * Returns the gist id.
     *
     * @return the id
     * @throws NullPointerException if the response has no id
     */
    public String id() {
        return requireNonNull(response.id(), "id");
    }

    /**
     * Returns the description.
     *
     * @return the description, or empty when the gist has none
     */
    public Optional<String> description() {
        return Optional.ofNullable(response.description());
    }

    /**
     * Tells whether the gist is listed publicly. A secret gist can still be read by anyone who has its link.
     *
     * @return {@code true} when the gist is public
     */
    public boolean isPublic() {
        return Boolean.TRUE.equals(response.isPublic());
    }

    /**
     * Returns the link to the gist on GitHub.
     *
     * @return the URL, or empty when the response has none
     */
    public Optional<String> htmlUrl() {
        return Optional.ofNullable(response.htmlUrl());
    }

    /**
     * Returns the user who owns the gist.
     *
     * @return the owner, or empty when the gist has no owner, which is the case for an anonymous gist
     */
    public Optional<GitHubSimpleUser> owner() {
        return Optional.ofNullable(response.owner());
    }

    /**
     * Returns the files of the gist, as the client decoded them, by file name.
     *
     * @return the files, empty when GitHub reports none
     */
    public Map<String, @Nullable GitHubGistSimpleFile> files() {
        final Map<String, @Nullable GitHubGistSimpleFile> files = response.files();
        return MapUtils.orEmpty(files);
    }

    /**
     * Returns the text of a file. GitHub cuts the content of a large file off in its responses; for such a file this
     * method returns empty, and the raw URL of the file in {@link #files()} serves the whole content.
     *
     * @param fileName the name of the file
     * @return the content, or empty when the gist has no such file or its content was cut off
     * @throws NullPointerException if {@code fileName} is {@code null}
     * @throws IllegalArgumentException if {@code fileName} is blank
     */
    public Optional<String> content(final String fileName) {
        return Optional.ofNullable(files().get(requireNotBlank(fileName, "fileName")))
                .filter(file -> !Boolean.TRUE.equals(file.truncated()))
                .map(GitHubGistSimpleFile::content);
    }

    /**
     * Starts a change of several fields and files at once; nothing is sent until {@link GistUpdate#send()}.
     *
     * @return a new update for this gist
     */
    public GistUpdate update() {
        return new GistUpdate(this);
    }

    /**
     * Loads the gist again ({@code GET /gists/{gist_id}}). This object is not changed.
     *
     * @return the gist as GitHub holds it now
     * @throws IOException if the transport fails
     * @throws IllegalStateException if the gist is gone
     */
    public Gist refresh() throws IOException {
        return requirePresent(sdk.gist(id()), "Gist " + id());
    }

    /**
     * Deletes the gist ({@code DELETE /gists/{gist_id}}).
     *
     * @throws IOException if the transport fails
     */
    public void delete() throws IOException {
        github().gists().gist().delete(id());
    }

    /**
     * Stars the gist ({@code PUT /gists/{gist_id}/star}).
     *
     * @throws IOException if the transport fails
     */
    public void star() throws IOException {
        github().gists().gist().star(id());
    }

    /**
     * Removes the star of the gist ({@code DELETE /gists/{gist_id}/star}).
     *
     * @throws IOException if the transport fails
     */
    public void unstar() throws IOException {
        github().gists().gist().unstar(id());
    }

    /**
     * Tells whether the authenticated user starred the gist ({@code GET /gists/{gist_id}/star}).
     *
     * @return {@code true} when the gist is starred
     * @throws IOException if the transport fails
     */
    public boolean isStarred() throws IOException {
        return github().gists().gist().checkIsStarred(id());
    }

    /**
     * Forks the gist into the account of the authenticated user ({@code POST /gists/{gist_id}/forks}). GitHub does not
     * let a user fork their own gist. The fork is loaded with one more request.
     *
     * @return the new gist
     * @throws IOException if the transport fails
     * @throws IllegalStateException if GitHub does not have the fork it just created
     */
    public Gist fork() throws IOException {
        final String forkId = github().gists().gist().fork(id()).id();
        return requirePresent(sdk.gist(forkId), "Gist " + forkId);
    }

    /**
     * Lists the forks of the gist ({@code GET /gists/{gist_id}/forks}). Pages are fetched only as the stream is
     * consumed; transport failures during iteration are {@link java.io.UncheckedIOException}.
     *
     * @return the forks
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<Gist> forks() throws IOException {
        return github().gists().gist().listForks(id()).stream().map(listed -> new Gist(sdk, listed));
    }

    /**
     * Lists the revisions of the gist ({@code GET /gists/{gist_id}/commits}) as GitHub returns them. Pages are fetched
     * only as the stream is consumed; transport failures during iteration are {@link java.io.UncheckedIOException}.
     *
     * @return the revisions, newest first
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<GitHubGistCommit> commits() throws IOException {
        return github().gists().gist().listCommits(id()).stream();
    }

    /**
     * Loads the gist as it was at a revision ({@code GET /gists/{gist_id}/{sha}}).
     *
     * @param sha the sha of the revision, from {@link #commits()}
     * @return the gist at that revision, or empty when GitHub answers HTTP 404
     * @throws NullPointerException if {@code sha} is {@code null}
     * @throws IllegalArgumentException if {@code sha} is blank
     * @throws IOException if the transport fails
     */
    public Optional<Gist> revision(final String sha) throws IOException {
        return github().gists()
                .gist()
                .getRevision(id(), requireNotBlank(sha, SHA))
                .map(found -> new Gist(sdk, found));
    }

    /**
     * Lists the comments ({@code GET /gists/{gist_id}/comments}). Pages are fetched only as the stream is consumed;
     * transport failures during iteration are {@link java.io.UncheckedIOException}.
     *
     * @return the comments, oldest first
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<GistComment> comments() throws IOException {
        return github().gists().comments().listComments(id()).stream().map(listed -> new GistComment(this, listed));
    }

    /**
     * Loads one comment ({@code GET /gists/{gist_id}/comments/{comment_id}}).
     *
     * @param commentId the comment id
     * @return the comment, or empty when GitHub answers HTTP 404
     * @throws IOException if the transport fails
     */
    public Optional<GistComment> findComment(final long commentId) throws IOException {
        return github().gists().comments().getComment(id(), commentId).map(found -> new GistComment(this, found));
    }

    /**
     * Adds a comment ({@code POST /gists/{gist_id}/comments}).
     *
     * @param body the comment text
     * @return the new comment
     * @throws NullPointerException if {@code body} is {@code null}
     * @throws IllegalArgumentException if {@code body} is blank
     * @throws IOException if the transport fails
     */
    public GistComment comment(final String body) throws IOException {
        return new GistComment(
                this,
                github().gists()
                        .comments()
                        .createComment(id(), new GitHubCreateCommentPayload(requireNotBlank(body, "body"))));
    }

    /**
     * Returns the time the gist was created.
     *
     * @return the creation time, or empty when GitHub gives none
     */
    public Optional<Instant> createdAt() {
        return Optional.ofNullable(response.createdAt());
    }

    /**
     * Returns the time the gist was last updated.
     *
     * @return the time of the last update, or empty when GitHub gives none
     */
    public Optional<Instant> updatedAt() {
        return Optional.ofNullable(response.updatedAt());
    }

    /**
     * Returns the complete response this object was built from.
     *
     * @return the response record
     */
    public GitHubGistSimple response() {
        return response;
    }

    GitHub github() {
        return Internals.github(sdk);
    }

    GitHubSdk sdk() {
        return sdk;
    }
}
