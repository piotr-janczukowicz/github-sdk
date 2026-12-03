package io.github.piotr_janczukowicz.github.sdk.reactions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.reactions.GitHubReaction;
import io.github.piotr_janczukowicz.github.api.reactions.GitHubReactionBuilder;
import io.github.piotr_janczukowicz.github.api.reactions.GitHubReactionContent;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.content.CommitComment;
import io.github.piotr_janczukowicz.github.sdk.content.Release;
import io.github.piotr_janczukowicz.github.sdk.fixtures.IssuesFixtures;
import io.github.piotr_janczukowicz.github.sdk.fixtures.ReactionsFixtures;
import io.github.piotr_janczukowicz.github.sdk.issues.Issue;
import io.github.piotr_janczukowicz.github.sdk.issues.IssueComment;
import io.github.piotr_janczukowicz.github.sdk.pulls.PullRequestReviewComment;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import org.junit.jupiter.api.Test;

@UnitTest
class ReactionTest {

    private static final String OWNER = "octocat";
    private static final String NAME = "hello-world";

    private final GitHub github = mock(GitHub.class, RETURNS_DEEP_STUBS);
    private final Issue issue = new Issue(GitHubSdk.of(github).repository(OWNER, NAME), IssuesFixtures.issue());
    private final GitHubReaction response = ReactionsFixtures.reaction();
    private final Reaction sut = new Reaction(issue, response);

    @Test
    void accessors_shouldExposeTheResponse_whenReactionIsLoaded() {
        assertSoftly(softly -> {
            softly.assertThat(sut.id()).isEqualTo(ReactionsFixtures.REACTION_ID);
            softly.assertThat(sut.content()).isEqualTo(GitHubReactionContent.HEART);
            softly.assertThat(sut.user()).containsSame(response.user());
            softly.assertThat(sut.response()).isSameAs(response);
        });
    }

    @Test
    void user_shouldBeEmpty_whenTheResponseHasNoUser() {
        final GitHubReaction withoutUser =
                GitHubReactionBuilder.builder(response).user(null).build();
        final Reaction reaction = new Reaction(issue, withoutUser);

        assertThat(reaction.user()).isEmpty();
    }

    @Test
    void delete_shouldRemoveTheReactionFromItsOwner_whenCalled() throws IOException {
        sut.delete();

        verify(github.reactions()).deleteForIssue(OWNER, NAME, issue.number(), ReactionsFixtures.REACTION_ID);
    }

    @Test
    void delete_shouldPassTheFailureOn_whenTheDeletionFails() throws IOException {
        final IOException failure = new IOException("transport failed");
        doThrow(failure)
                .when(github.reactions())
                .deleteForIssue(OWNER, NAME, issue.number(), ReactionsFixtures.REACTION_ID);

        final Throwable thrown = catchThrowable(sut::delete);

        assertThat(thrown).isSameAs(failure);
    }

    @Test
    void constructor_shouldThrowNullPointerException_whenResponseIsNull() {
        final Throwable thrown = catchThrowable(() -> new Reaction(issue, null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("response");
    }

    @Test
    void constructor_shouldThrowNullPointerException_whenIssueIsNull() {
        final Throwable thrown = catchThrowable(() -> new Reaction((Issue) null, response));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("issue");
    }

    @Test
    void constructor_shouldThrowNullPointerException_whenIssueCommentIsNull() {
        final Throwable thrown = catchThrowable(() -> new Reaction((IssueComment) null, response));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("comment");
    }

    @Test
    void constructor_shouldThrowNullPointerException_whenPullRequestReviewCommentIsNull() {
        final Throwable thrown = catchThrowable(() -> new Reaction((PullRequestReviewComment) null, response));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("comment");
    }

    @Test
    void constructor_shouldThrowNullPointerException_whenCommitCommentIsNull() {
        final Throwable thrown = catchThrowable(() -> new Reaction((CommitComment) null, response));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("comment");
    }

    @Test
    void constructor_shouldThrowNullPointerException_whenReleaseIsNull() {
        final Throwable thrown = catchThrowable(() -> new Reaction((Release) null, response));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("release");
    }
}
