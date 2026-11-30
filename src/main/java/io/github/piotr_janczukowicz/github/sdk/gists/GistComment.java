package io.github.piotr_janczukowicz.github.sdk.gists;

import static io.github.piotr_janczukowicz.github.sdk.internal.Resources.requirePresent;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNotBlank;

import io.github.piotr_janczukowicz.github.api.gists.GitHubGistComment;
import io.github.piotr_janczukowicz.github.api.gists.GitHubUpdateCommentPayload;
import io.github.piotr_janczukowicz.github.sdk.User;
import io.github.piotr_janczukowicz.github.sdk.internal.Handles;
import java.io.IOException;
import java.time.Instant;
import java.util.Optional;

/**
 * A comment on a {@link Gist}, as GitHub returned it. The object is immutable, and {@link #response()} gives the
 * complete response for every field the accessors here do not cover.
 */
public final class GistComment {

    private final Gist gist;
    private final GitHubGistComment response;

    /**
     * Wraps a response. Applications normally get this object from the object that owns it; call the constructor only
     * to wrap a response that was loaded some other way.
     *
     * @param gist the gist the object belongs to
     * @param response the response record the object is built from
     * @throws NullPointerException if an argument is {@code null}
     */
    public GistComment(final Gist gist, final GitHubGistComment response) {
        this.gist = requireNonNull(gist, "gist");
        this.response = requireNonNull(response, "response");
    }

    /**
     * Returns the gist the comment belongs to.
     *
     * @return the gist
     */
    public Gist gist() {
        return gist;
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
     * Returns the user who wrote the comment.
     *
     * @return a handle of the author, or empty when GitHub reports none
     */
    public Optional<User> author() {
        return Handles.user(gist.sdk(), response.user());
    }

    /**
     * Loads the comment again ({@code GET /gists/{gist_id}/comments/{comment_id}}). This object is not changed.
     *
     * @return the comment as GitHub holds it now
     * @throws IllegalStateException if the comment is gone
     * @throws IOException if the transport fails
     */
    public GistComment refresh() throws IOException {
        return requirePresent(gist.findComment(id()), "Gist comment " + id());
    }

    /**
     * Changes the text ({@code PATCH /gists/{gist_id}/comments/{comment_id}}). This object is not changed.
     *
     * @param body the new text
     * @return the comment as GitHub holds it afterwards
     * @throws NullPointerException if {@code body} is {@code null}
     * @throws IllegalArgumentException if {@code body} is blank
     * @throws IOException if the transport fails
     */
    public GistComment update(final String body) throws IOException {
        return new GistComment(
                gist,
                gist.github()
                        .gists()
                        .comments()
                        .updateComment(gist.id(), id(), new GitHubUpdateCommentPayload(requireNotBlank(body, "body"))));
    }

    /**
     * Deletes the comment ({@code DELETE /gists/{gist_id}/comments/{comment_id}}).
     *
     * @throws IOException if the transport fails
     */
    public void delete() throws IOException {
        gist.github().gists().comments().deleteComment(gist.id(), id());
    }

    /**
     * Returns the time the gist comment was created.
     *
     * @return the creation time
     */
    public Instant createdAt() {
        return response.createdAt();
    }

    /**
     * Returns the time the gist comment was last updated.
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
    public GitHubGistComment response() {
        return response;
    }
}
