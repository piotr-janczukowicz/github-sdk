package io.github.piotr_janczukowicz.github.sdk.issues;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.common.GitHubIssueComment;
import io.github.piotr_janczukowicz.github.api.common.GitHubIssueCommentBuilder;
import io.github.piotr_janczukowicz.github.api.common.GitHubSimpleUser;
import io.github.piotr_janczukowicz.github.api.issues.GitHubUpdateCommentPayload;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.User;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

@UnitTest
class IssueCommentTest {

    private static final String OWNER = "octocat";
    private static final String NAME = "hello-world";
    private static final long ID = 2002L;

    private final GitHub github = mock(GitHub.class, RETURNS_DEEP_STUBS);
    private final Issue issue = new Issue(GitHubSdk.of(github).repository(OWNER, NAME), IssuesFixtures.issue());
    private final GitHubIssueComment response = IssuesFixtures.issueComment();
    private final IssueComment sut = new IssueComment(issue, response);

    @Test
    void issue_shouldReturnTheIssue_whenCommentIsLoaded() {
        final Issue result = sut.issue();

        assertThat(result).isSameAs(issue);
    }

    @Test
    void id_shouldReturnTheId_whenCommentIsLoaded() {
        final long result = sut.id();

        assertThat(result).isEqualTo(ID);
    }

    @Test
    void body_shouldReturnTheBody_whenTheResponseHasOne() {
        final Optional<String> body = sut.body();

        assertThat(body).hasValueSatisfying(text -> assertThat(text).contains("First comment"));
    }

    @Test
    void response_shouldReturnTheResponse_whenCommentIsLoaded() {
        final GitHubIssueComment result = sut.response();

        assertThat(result).isSameAs(response);
    }

    @Test
    void body_shouldBeEmpty_whenTheResponseHasNoBody() {
        final IssueComment withoutBody = new IssueComment(
                issue, GitHubIssueCommentBuilder.builder(response).body(null).build());

        final Optional<String> body = withoutBody.body();

        assertThat(body).isEmpty();
    }

    @Test
    void author_shouldBeEmpty_whenTheResponseHasNoUser() {
        final Optional<User> author = sut.author();

        assertThat(author).isEmpty();
    }

    @Test
    void author_shouldReturnTheUser_whenTheResponseHasOne() {
        final GitHubSimpleUser user = mock(GitHubSimpleUser.class);
        when(user.login()).thenReturn("hubot");
        final IssueComment withAuthor = new IssueComment(
                issue, GitHubIssueCommentBuilder.builder(response).user(user).build());

        final Optional<User> author = withAuthor.author();

        assertThat(author.map(User::login)).contains("hubot");
    }

    @Test
    void update_shouldSendTheBodyAndReturnTheUpdatedComment_whenCalledWithABody() throws IOException {
        final GitHubIssueComment updated =
                GitHubIssueCommentBuilder.builder(response).body("Edited").build();
        when(github.issues()
                        .comments()
                        .updateComment(eq(OWNER), eq(NAME), eq(ID), any(GitHubUpdateCommentPayload.class)))
                .thenReturn(updated);
        final ArgumentCaptor<GitHubUpdateCommentPayload> payload =
                ArgumentCaptor.forClass(GitHubUpdateCommentPayload.class);

        final IssueComment edited = sut.update("Edited");

        verify(github.issues().comments()).updateComment(eq(OWNER), eq(NAME), eq(ID), payload.capture());
        assertSoftly(softly -> {
            softly.assertThat(payload.getValue().body()).isEqualTo("Edited");
            softly.assertThat(edited.response()).isSameAs(updated);
            softly.assertThat(edited.issue()).isSameAs(issue);
            softly.assertThat(sut.body()).contains("First comment");
        });
    }

    @Test
    void update_shouldThrowNullPointerException_whenBodyIsNull() {
        final Throwable thrown = catchThrowable(() -> sut.update(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("body");
    }

    @Test
    void refresh_shouldReturnTheReloadedComment_whenGitHubHasIt() throws IOException {
        final GitHubIssueComment reloaded =
                GitHubIssueCommentBuilder.builder(response).body("Reloaded").build();
        when(github.issues().comments().getComment(OWNER, NAME, ID)).thenReturn(Optional.of(reloaded));

        final IssueComment refreshed = sut.refresh();

        assertSoftly(softly -> {
            softly.assertThat(refreshed.response()).isSameAs(reloaded);
            softly.assertThat(refreshed.issue()).isSameAs(issue);
            softly.assertThat(sut.body()).contains("First comment");
        });
    }

    @Test
    void refresh_shouldThrowIllegalStateException_whenTheCommentIsGone() throws IOException {
        when(github.issues().comments().getComment(OWNER, NAME, ID)).thenReturn(Optional.empty());

        final Throwable thrown = catchThrowable(sut::refresh);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("2002");
    }

    @Test
    void delete_shouldDeleteTheComment_whenCalled() throws IOException {
        sut.delete();

        verify(github.issues().comments()).deleteComment(OWNER, NAME, ID);
    }

    @Test
    void update_shouldThrowIllegalArgumentException_whenBodyIsBlank() {
        final Throwable thrown = catchThrowable(() -> sut.update(" "));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("body");
    }

    @Test
    void pin_shouldReturnThePinnedCommentOfTheSameIssue_whenCalled() throws IOException {
        final GitHubIssueComment pinned =
                GitHubIssueCommentBuilder.builder(response).body("Pinned").build();
        when(github.issues().comments().pinComment(OWNER, NAME, ID)).thenReturn(pinned);

        final IssueComment result = sut.pin();

        assertSoftly(softly -> {
            softly.assertThat(result.response()).isSameAs(pinned);
            softly.assertThat(result.issue()).isSameAs(issue);
            softly.assertThat(sut.response()).isSameAs(response);
        });
    }

    @Test
    void unpin_shouldUnpinTheComment_whenCalled() throws IOException {
        sut.unpin();

        verify(github.issues().comments()).unpinComment(OWNER, NAME, ID);
    }
}
