package io.github.piotr_janczukowicz.github.sdk.content;

import static io.github.piotr_janczukowicz.github.sdk.internal.Resources.requirePresent;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNotBlank;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.commits.GitHubUpdateCommitCommentPayload;
import io.github.piotr_janczukowicz.github.api.common.GitHubCommitComment;
import io.github.piotr_janczukowicz.github.api.common.GitHubSimpleUser;
import io.github.piotr_janczukowicz.github.api.reactions.GitHubCreateReactionPayload;
import io.github.piotr_janczukowicz.github.api.reactions.GitHubReactionContent;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import io.github.piotr_janczukowicz.github.sdk.internal.Internals;
import io.github.piotr_janczukowicz.github.sdk.reactions.Reaction;
import java.io.IOException;
import java.time.Instant;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.stream.Stream;

/**
 * A comment on a commit of a {@link Repository}, as GitHub returned it. The object is immutable, and
 * {@link #response()} gives the complete response for every field the accessors here do not cover.
 */
public final class CommitComment {

    private final Repository repository;
    private final GitHubCommitComment response;

    /**
     * Wraps a response. Applications normally get this object from the object that owns it; call the constructor only
     * to wrap a response that was loaded some other way.
     *
     * @param repository the repository the object belongs to
     * @param response the response record the object is built from
     * @throws NullPointerException if an argument is {@code null}
     */
    public CommitComment(final Repository repository, final GitHubCommitComment response) {
        this.repository = requireNonNull(repository, "repository");
        this.response = requireNonNull(response, "response");
    }

    /**
     * Returns the repository the comment belongs to.
     *
     * @return the repository
     */
    public Repository repository() {
        return repository;
    }

    /**
     * Returns the comment id.
     *
     * @return the id
     */
    public long id() {
        return response.id();
    }

    /**
     * Returns the comment text.
     *
     * @return the body
     */
    public String body() {
        return response.body();
    }

    /**
     * Returns the sha of the commit the comment is on.
     *
     * @return the commit sha
     */
    public String commitId() {
        return response.commitId();
    }

    /**
     * Returns the user who wrote the comment.
     *
     * @return the author, or empty when GitHub reports none
     */
    public Optional<GitHubSimpleUser> author() {
        return Optional.ofNullable(response.user());
    }

    /**
     * Returns the file the comment is on.
     *
     * @return the path, or empty for a comment on the commit as a whole
     */
    public Optional<String> path() {
        return Optional.ofNullable(response.path());
    }

    /**
     * Returns the line of the file the comment is on.
     *
     * @return the line, or empty for a comment that is not on a line
     */
    public OptionalInt line() {
        final Integer line = response.line();
        return line == null ? OptionalInt.empty() : OptionalInt.of(line);
    }

    /**
     * Loads the comment again ({@code GET /repos/{owner}/{repo}/comments/{comment_id}}). This object is not changed.
     *
     * @return the comment as GitHub holds it now
     * @throws IOException if the transport fails
     * @throws IllegalStateException if the comment is gone
     */
    public CommitComment refresh() throws IOException {
        return requirePresent(repository.commitComment(id()), "Commit comment " + id());
    }

    /**
     * Changes the text ({@code PATCH /repos/{owner}/{repo}/comments/{comment_id}}). This object is not changed.
     *
     * @param body the new text
     * @return the comment as GitHub holds it afterwards
     * @throws NullPointerException if {@code body} is {@code null}
     * @throws IllegalArgumentException if {@code body} is blank
     * @throws IOException if the transport fails
     */
    public CommitComment update(final String body) throws IOException {
        final GitHub github = Internals.github(repository);
        return new CommitComment(
                repository,
                github.commits()
                        .comments()
                        .updateCommitComment(
                                repository.owner(),
                                repository.name(),
                                id(),
                                new GitHubUpdateCommitCommentPayload(requireNotBlank(body, "body"))));
    }

    /**
     * Deletes the comment ({@code DELETE /repos/{owner}/{repo}/comments/{comment_id}}).
     *
     * @throws IOException if the transport fails
     */
    public void delete() throws IOException {
        final GitHub github = Internals.github(repository);
        github.commits().comments().deleteCommitComment(repository.owner(), repository.name(), id());
    }

    /**
     * Reacts to the comment ({@code POST /repos/{owner}/{repo}/comments/{comment_id}/reactions}). If the current user
     * already reacted with the same emoji, GitHub returns that reaction. This object is not changed.
     *
     * @param content the emoji
     * @return the reaction
     * @throws NullPointerException if {@code content} is {@code null}
     * @throws IOException if the transport fails
     */
    public Reaction react(final GitHubReactionContent content) throws IOException {
        return new Reaction(
                this,
                Internals.github(repository)
                        .reactions()
                        .createForCommitComment(
                                repository.owner(),
                                repository.name(),
                                id(),
                                new GitHubCreateReactionPayload(requireNonNull(content, "content"))));
    }

    /**
     * Lists the reactions to the comment ({@code GET /repos/{owner}/{repo}/comments/{comment_id}/reactions}). Pages are
     * fetched only as the stream is consumed; transport failures during iteration are
     * {@link java.io.UncheckedIOException}.
     *
     * @return the reactions
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<Reaction> reactions() throws IOException {
        return Internals.github(repository)
                .reactions()
                .listForCommitComment(repository.owner(), repository.name(), id())
                .stream()
                .map(reaction -> new Reaction(this, reaction));
    }

    /**
     * Returns the time the commit comment was created.
     *
     * @return the creation time
     */
    public Instant createdAt() {
        return response.createdAt();
    }

    /**
     * Returns the time the commit comment was last updated.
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
    public GitHubCommitComment response() {
        return response;
    }
}
