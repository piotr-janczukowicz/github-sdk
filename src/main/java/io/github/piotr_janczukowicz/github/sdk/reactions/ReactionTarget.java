package io.github.piotr_janczukowicz.github.sdk.reactions;

import io.github.piotr_janczukowicz.github.api.reactions.GitHubReactionsApi;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import io.github.piotr_janczukowicz.github.sdk.content.CommitComment;
import io.github.piotr_janczukowicz.github.sdk.content.Release;
import io.github.piotr_janczukowicz.github.sdk.internal.Internals;
import io.github.piotr_janczukowicz.github.sdk.issues.Issue;
import io.github.piotr_janczukowicz.github.sdk.issues.IssueComment;
import io.github.piotr_janczukowicz.github.sdk.pulls.PullRequestReviewComment;
import java.io.IOException;

/**
 * The repository and the core call that deletes a reaction of one owner kind (issue, issue comment, pull request review
 * comment, commit comment or release). It keeps {@link Reaction} one class for the five kinds. A target uses the ids of
 * the owner the reaction was made on.
 *
 * @param repository the repository the owner belongs to
 * @param remover deletes one reaction of the owner
 */
record ReactionTarget(Repository repository, Remover remover) {

    static ReactionTarget of(final Issue issue) {
        final Repository repository = issue.repository();
        final long number = issue.number();
        return new ReactionTarget(
                repository,
                reactionId ->
                        api(repository).deleteForIssue(repository.owner(), repository.name(), number, reactionId));
    }

    static ReactionTarget of(final IssueComment comment) {
        final Repository repository = comment.issue().repository();
        final long commentId = comment.id();
        return new ReactionTarget(
                repository,
                reactionId -> api(repository)
                        .deleteForIssueComment(repository.owner(), repository.name(), commentId, reactionId));
    }

    static ReactionTarget of(final PullRequestReviewComment comment) {
        final Repository repository = comment.pullRequest().repository();
        final long commentId = comment.id();
        return new ReactionTarget(
                repository,
                reactionId -> api(repository)
                        .deleteForPullRequestComment(repository.owner(), repository.name(), commentId, reactionId));
    }

    static ReactionTarget of(final CommitComment comment) {
        final Repository repository = comment.repository();
        final long commentId = comment.id();
        return new ReactionTarget(
                repository,
                reactionId -> api(repository)
                        .deleteForCommitComment(repository.owner(), repository.name(), commentId, reactionId));
    }

    static ReactionTarget of(final Release release) {
        final Repository repository = release.repository();
        final long releaseId = release.response().id();
        return new ReactionTarget(
                repository,
                reactionId ->
                        api(repository).deleteForRelease(repository.owner(), repository.name(), releaseId, reactionId));
    }

    private static GitHubReactionsApi api(final Repository repository) {
        return Internals.github(repository).reactions();
    }

    /** Deletes one reaction of the owner. */
    @FunctionalInterface
    interface Remover {
        void remove(long reactionId) throws IOException;
    }
}
