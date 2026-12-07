package io.github.piotr_janczukowicz.github.sdk.reactions;

import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;

import io.github.piotr_janczukowicz.github.api.reactions.GitHubReaction;
import io.github.piotr_janczukowicz.github.api.reactions.GitHubReactionContent;
import io.github.piotr_janczukowicz.github.sdk.User;
import io.github.piotr_janczukowicz.github.sdk.content.CommitComment;
import io.github.piotr_janczukowicz.github.sdk.content.Release;
import io.github.piotr_janczukowicz.github.sdk.internal.Handles;
import io.github.piotr_janczukowicz.github.sdk.internal.Internals;
import io.github.piotr_janczukowicz.github.sdk.issues.Issue;
import io.github.piotr_janczukowicz.github.sdk.issues.IssueComment;
import io.github.piotr_janczukowicz.github.sdk.pulls.PullRequestReviewComment;
import java.io.IOException;
import java.time.Instant;
import java.util.Optional;

/**
 * A reaction to an {@link Issue}, an {@link IssueComment}, a {@link PullRequestReviewComment}, a {@link CommitComment}
 * or a {@link Release}, as GitHub returned it. The object is immutable, and {@link #response()} gives the complete
 * response for every field the accessors here do not cover. Unlike the other objects it does not navigate to a parent,
 * because the same type serves several kinds of parent.
 */
public final class Reaction {
    private static final String COMMENT = "comment";

    private final ReactionTarget target;
    private final GitHubReaction response;

    /**
     * Wraps a response. Applications normally get this object from the object that owns it; call the constructor only
     * to wrap a response that was loaded some other way.
     *
     * @param issue the issue the reaction was made on
     * @param response the response record the object is built from
     * @throws NullPointerException if an argument is {@code null}
     */
    public Reaction(final Issue issue, final GitHubReaction response) {
        this(ReactionTarget.of(requireNonNull(issue, "issue")), response);
    }

    /**
     * Wraps a response. Applications normally get this object from the object that owns it; call the constructor only
     * to wrap a response that was loaded some other way.
     *
     * @param comment the issue comment the reaction was made on
     * @param response the response record the object is built from
     * @throws NullPointerException if an argument is {@code null}
     */
    public Reaction(final IssueComment comment, final GitHubReaction response) {
        this(ReactionTarget.of(requireNonNull(comment, COMMENT)), response);
    }

    /**
     * Wraps a response. Applications normally get this object from the object that owns it; call the constructor only
     * to wrap a response that was loaded some other way.
     *
     * @param comment the pull request review comment the reaction was made on
     * @param response the response record the object is built from
     * @throws NullPointerException if an argument is {@code null}
     */
    public Reaction(final PullRequestReviewComment comment, final GitHubReaction response) {
        this(ReactionTarget.of(requireNonNull(comment, COMMENT)), response);
    }

    /**
     * Wraps a response. Applications normally get this object from the object that owns it; call the constructor only
     * to wrap a response that was loaded some other way.
     *
     * @param comment the commit comment the reaction was made on
     * @param response the response record the object is built from
     * @throws NullPointerException if an argument is {@code null}
     */
    public Reaction(final CommitComment comment, final GitHubReaction response) {
        this(ReactionTarget.of(requireNonNull(comment, COMMENT)), response);
    }

    /**
     * Wraps a response. Applications normally get this object from the object that owns it; call the constructor only
     * to wrap a response that was loaded some other way.
     *
     * @param release the release the reaction was made on
     * @param response the response record the object is built from
     * @throws NullPointerException if an argument is {@code null}
     */
    public Reaction(final Release release, final GitHubReaction response) {
        this(ReactionTarget.of(requireNonNull(release, "release")), response);
    }

    private Reaction(final ReactionTarget target, final GitHubReaction response) {
        this.target = target;
        this.response = requireNonNull(response, "response");
    }

    /**
     * Returns the reaction id.
     *
     * @return the id
     */
    public long id() {
        return response.id();
    }

    /**
     * Returns the emoji of the reaction.
     *
     * @return the content
     */
    public GitHubReactionContent content() {
        return response.content();
    }

    /**
     * Returns the user who reacted.
     *
     * @return a handle of the user, or empty when GitHub does not return one
     */
    public Optional<User> user() {
        return Handles.user(Internals.sdk(target.repository()), response.user());
    }

    /**
     * Deletes the reaction from the object it belongs to ({@code DELETE .../reactions/{reaction_id}}).
     *
     * @throws IOException if the transport fails
     */
    public void delete() throws IOException {
        target.remover().remove(id());
    }

    /**
     * Returns the time the reaction was created.
     *
     * @return the creation time
     */
    public Instant createdAt() {
        return response.createdAt();
    }

    /**
     * Returns the complete response this object was built from.
     *
     * @return the response record
     */
    public GitHubReaction response() {
        return response;
    }
}
