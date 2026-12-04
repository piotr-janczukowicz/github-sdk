package io.github.piotr_janczukowicz.github.sdk.pulls;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.common.GitHubCommit;
import io.github.piotr_janczukowicz.github.api.common.GitHubDiffEntry;
import io.github.piotr_janczukowicz.github.api.common.GitHubIssue;
import io.github.piotr_janczukowicz.github.api.common.GitHubPullRequestReviewComment;
import io.github.piotr_janczukowicz.github.api.common.GitHubPullRequestUpdateState;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubCreateReviewCommentPayload;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubCreateReviewPayload;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubMergePullRequestPayload;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubPullRequest;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubPullRequestBuilder;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubPullRequestMergeMethod;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubPullRequestReview;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubPullRequestReviewEvent;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubPullRequestReviewRequest;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubPullRequestReviewState;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubPullRequestsReviewsApi;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubRemoveReviewersPayload;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubRequestReviewersPayload;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubUpdatePullRequestPayload;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import io.github.piotr_janczukowicz.github.sdk.fixtures.IssuesFixtures;
import io.github.piotr_janczukowicz.github.sdk.fixtures.PullRequestsFixtures;
import io.github.piotr_janczukowicz.github.sdk.fixtures.ReviewsFixtures;
import io.github.piotr_janczukowicz.github.sdk.issues.Issue;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

@UnitTest
class PullRequestTest {

    private static final String OWNER = "octocat";
    private static final String NAME = "hello-world";
    private static final long NUMBER = 7;

    private final GitHub github = mock(GitHub.class, RETURNS_DEEP_STUBS);
    private final Repository repository = GitHubSdk.of(github).repository(OWNER, NAME);
    private final GitHubPullRequest response = PullRequestsFixtures.pullRequest();
    private final PullRequest sut = new PullRequest(repository, response);

    @Test
    void accessors_shouldExposeTheResponse_whenPullRequestIsLoaded() {
        assertSoftly(softly -> {
            softly.assertThat(sut.repository()).isSameAs(repository);
            softly.assertThat(sut.number()).isEqualTo(NUMBER);
            softly.assertThat(sut.title()).isEqualTo("Add feature");
            softly.assertThat(sut.state()).isEqualTo(GitHubPullRequestUpdateState.OPEN);
            softly.assertThat(sut.author()).isSameAs(response.user());
            softly.assertThat(sut.isDraft()).isFalse();
            softly.assertThat(sut.isMerged()).isFalse();
            softly.assertThat(sut.response()).isSameAs(response);
        });
    }

    @Test
    void isDraft_shouldBeTrue_whenTheResponseSaysDraft() {
        final PullRequest draft = new PullRequest(
                repository,
                GitHubPullRequestBuilder.builder(response).draft(true).build());

        final boolean isDraft = draft.isDraft();

        assertThat(isDraft).isTrue();
    }

    @Test
    void isMerged_shouldBeTrue_whenTheResponseSaysMerged() {
        final PullRequest merged = new PullRequest(
                repository,
                GitHubPullRequestBuilder.builder(response).merged(true).build());

        final boolean isMerged = merged.isMerged();

        assertThat(isMerged).isTrue();
    }

    @Test
    void refresh_shouldReturnTheReloadedPullRequest_whenGitHubHasIt() throws IOException {
        final GitHubPullRequest reloaded =
                GitHubPullRequestBuilder.builder(response).title("Renamed").build();
        when(github.pullRequests().pullRequest().get(OWNER, NAME, NUMBER)).thenReturn(Optional.of(reloaded));

        final PullRequest refreshed = sut.refresh();

        assertSoftly(softly -> {
            softly.assertThat(refreshed.response()).isSameAs(reloaded);
            softly.assertThat(sut.title()).isEqualTo("Add feature");
        });
    }

    @Test
    void refresh_shouldThrowIllegalStateException_whenThePullRequestIsGone() throws IOException {
        when(github.pullRequests().pullRequest().get(OWNER, NAME, NUMBER)).thenReturn(Optional.empty());

        final Throwable thrown = catchThrowable(sut::refresh);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("7");
    }

    @Test
    void close_shouldSendClosedAndReturnTheResponse_whenCalled() throws IOException {
        final GitHubPullRequest closed = GitHubPullRequestBuilder.builder(response)
                .state(GitHubPullRequestUpdateState.CLOSED)
                .build();
        when(github.pullRequests()
                        .pullRequest()
                        .update(eq(OWNER), eq(NAME), eq(NUMBER), any(GitHubUpdatePullRequestPayload.class)))
                .thenReturn(closed);
        final ArgumentCaptor<GitHubUpdatePullRequestPayload> payload =
                ArgumentCaptor.forClass(GitHubUpdatePullRequestPayload.class);

        final PullRequest result = sut.close();

        verify(github.pullRequests().pullRequest()).update(eq(OWNER), eq(NAME), eq(NUMBER), payload.capture());
        assertSoftly(softly -> {
            softly.assertThat(payload.getValue().state()).isEqualTo(GitHubPullRequestUpdateState.CLOSED);
            softly.assertThat(result.state()).isEqualTo(GitHubPullRequestUpdateState.CLOSED);
            softly.assertThat(sut.state()).isEqualTo(GitHubPullRequestUpdateState.OPEN);
        });
    }

    @Test
    void reopen_shouldSendOpenAndReturnTheResponse_whenCalled() throws IOException {
        when(github.pullRequests()
                        .pullRequest()
                        .update(eq(OWNER), eq(NAME), eq(NUMBER), any(GitHubUpdatePullRequestPayload.class)))
                .thenReturn(response);
        final ArgumentCaptor<GitHubUpdatePullRequestPayload> payload =
                ArgumentCaptor.forClass(GitHubUpdatePullRequestPayload.class);

        final PullRequest result = sut.reopen();

        verify(github.pullRequests().pullRequest()).update(eq(OWNER), eq(NAME), eq(NUMBER), payload.capture());
        assertSoftly(softly -> {
            softly.assertThat(payload.getValue().state()).isEqualTo(GitHubPullRequestUpdateState.OPEN);
            softly.assertThat(result.response()).isSameAs(response);
        });
    }

    @Test
    void merge_shouldSendTheMethodAndReturnTheReloadedPullRequest_whenCalledWithAMethod() throws IOException {
        final GitHubPullRequest merged =
                GitHubPullRequestBuilder.builder(response).merged(true).build();
        when(github.pullRequests().pullRequest().get(OWNER, NAME, NUMBER)).thenReturn(Optional.of(merged));
        final ArgumentCaptor<GitHubMergePullRequestPayload> payload =
                ArgumentCaptor.forClass(GitHubMergePullRequestPayload.class);

        final PullRequest result = sut.merge(GitHubPullRequestMergeMethod.SQUASH);

        verify(github.pullRequests().pullRequest()).merge(eq(OWNER), eq(NAME), eq(NUMBER), payload.capture());
        assertSoftly(softly -> {
            softly.assertThat(payload.getValue().mergeMethod()).isEqualTo(GitHubPullRequestMergeMethod.SQUASH);
            softly.assertThat(payload.getValue().commitMessage()).isNull();
            softly.assertThat(result.isMerged()).isTrue();
            softly.assertThat(sut.isMerged()).isFalse();
        });
    }

    @Test
    void merge_shouldSendTheCommitMessage_whenCalledWithAMessage() throws IOException {
        when(github.pullRequests().pullRequest().get(OWNER, NAME, NUMBER)).thenReturn(Optional.of(response));
        final ArgumentCaptor<GitHubMergePullRequestPayload> payload =
                ArgumentCaptor.forClass(GitHubMergePullRequestPayload.class);

        sut.merge(GitHubPullRequestMergeMethod.MERGE, "Merge the feature");

        verify(github.pullRequests().pullRequest()).merge(eq(OWNER), eq(NAME), eq(NUMBER), payload.capture());
        assertSoftly(softly -> {
            softly.assertThat(payload.getValue().mergeMethod()).isEqualTo(GitHubPullRequestMergeMethod.MERGE);
            softly.assertThat(payload.getValue().commitMessage()).isEqualTo("Merge the feature");
        });
    }

    @Test
    void merge_shouldThrowNullPointerException_whenMethodIsNull() {
        final Throwable thrown = catchThrowable(() -> sut.merge(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("method");
    }

    @Test
    void merge_shouldThrowNullPointerException_whenCommitMessageIsNull() {
        final Throwable thrown = catchThrowable(() -> sut.merge(GitHubPullRequestMergeMethod.MERGE, null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("commitMessage");
    }

    @Test
    void reviews_shouldStreamTheReviews_whenTheyExist() throws IOException {
        final GitHubPullRequestReview listed = ReviewsFixtures.review();
        when(github.pullRequests().reviews().listReviews(OWNER, NAME, NUMBER).stream())
                .thenReturn(Stream.of(listed));

        final List<PullRequestReview> reviews = sut.reviews().toList();

        assertThat(reviews)
                .singleElement()
                .satisfies(review -> assertSoftly(softly -> {
                    softly.assertThat(review.response()).isSameAs(listed);
                    softly.assertThat(review.pullRequest()).isSameAs(sut);
                }));
    }

    @Test
    void review_shouldReturnTheReview_whenTheIdExists() throws IOException {
        final GitHubPullRequestReview loaded = ReviewsFixtures.review();
        final GitHubPullRequestsReviewsApi reviews = github.pullRequests().reviews();
        doReturn(Optional.of(loaded)).when(reviews).getReview(OWNER, NAME, NUMBER, ReviewsFixtures.REVIEW_ID);

        final Optional<PullRequestReview> review = sut.review(ReviewsFixtures.REVIEW_ID);

        assertThat(review).map(PullRequestReview::response).containsSame(loaded);
    }

    @Test
    void review_shouldBeEmpty_whenTheIdDoesNotExist() throws IOException {
        final GitHubPullRequestsReviewsApi reviews = github.pullRequests().reviews();
        doReturn(Optional.empty()).when(reviews).getReview(OWNER, NAME, NUMBER, ReviewsFixtures.REVIEW_ID);

        final Optional<PullRequestReview> review = sut.review(ReviewsFixtures.REVIEW_ID);

        assertThat(review).isEmpty();
    }

    @Test
    void createReview_shouldSubmitTheReviewWithTheEventAndBody_whenBothAreGiven() throws IOException {
        final GitHubPullRequestReview created = ReviewsFixtures.review();
        when(github.pullRequests().reviews().createReview(eq(OWNER), eq(NAME), eq(NUMBER), any()))
                .thenReturn(created);
        final ArgumentCaptor<GitHubCreateReviewPayload> payload =
                ArgumentCaptor.forClass(GitHubCreateReviewPayload.class);

        final PullRequestReview review = sut.createReview(GitHubPullRequestReviewEvent.COMMENT, "Thoughts");

        verify(github.pullRequests().reviews()).createReview(eq(OWNER), eq(NAME), eq(NUMBER), payload.capture());
        assertSoftly(softly -> {
            softly.assertThat(payload.getValue().event()).isEqualTo(GitHubPullRequestReviewEvent.COMMENT);
            softly.assertThat(payload.getValue().body()).isEqualTo("Thoughts");
            softly.assertThat(review.response()).isSameAs(created);
            softly.assertThat(review.pullRequest()).isSameAs(sut);
        });
    }

    @Test
    void createReview_shouldSendNoBody_whenOnlyTheEventIsGiven() throws IOException {
        when(github.pullRequests().reviews().createReview(eq(OWNER), eq(NAME), eq(NUMBER), any()))
                .thenReturn(ReviewsFixtures.review());
        final ArgumentCaptor<GitHubCreateReviewPayload> payload =
                ArgumentCaptor.forClass(GitHubCreateReviewPayload.class);

        sut.createReview(GitHubPullRequestReviewEvent.APPROVE);

        verify(github.pullRequests().reviews()).createReview(eq(OWNER), eq(NAME), eq(NUMBER), payload.capture());
        assertSoftly(softly -> {
            softly.assertThat(payload.getValue().event()).isEqualTo(GitHubPullRequestReviewEvent.APPROVE);
            softly.assertThat(payload.getValue().body()).isNull();
        });
    }

    @Test
    void createReview_shouldThrowNullPointerException_whenEventIsNull() {
        final Throwable thrown = catchThrowable(() -> sut.createReview(null, "text"));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("event");
    }

    @Test
    void createPendingReview_shouldCreateAReviewWithoutEvent_whenCalled() throws IOException {
        when(github.pullRequests().reviews().createReview(eq(OWNER), eq(NAME), eq(NUMBER), any()))
                .thenReturn(ReviewsFixtures.reviewInState(GitHubPullRequestReviewState.PENDING));
        final ArgumentCaptor<GitHubCreateReviewPayload> payload =
                ArgumentCaptor.forClass(GitHubCreateReviewPayload.class);

        final PullRequestReview review = sut.createPendingReview("Work in progress");

        verify(github.pullRequests().reviews()).createReview(eq(OWNER), eq(NAME), eq(NUMBER), payload.capture());
        assertSoftly(softly -> {
            softly.assertThat(payload.getValue().event()).isNull();
            softly.assertThat(payload.getValue().body()).isEqualTo("Work in progress");
            softly.assertThat(review.isPending()).isTrue();
        });
    }

    @Test
    void reviewComments_shouldStreamTheComments_whenTheyExist() throws IOException {
        final GitHubPullRequestReviewComment listed = ReviewsFixtures.comment();
        when(github.pullRequests().comments().listReviewComments(OWNER, NAME, NUMBER).stream())
                .thenReturn(Stream.of(listed));

        final List<PullRequestReviewComment> comments = sut.reviewComments().toList();

        assertThat(comments)
                .singleElement()
                .satisfies(comment -> assertSoftly(softly -> {
                    softly.assertThat(comment.response()).isSameAs(listed);
                    softly.assertThat(comment.pullRequest()).isSameAs(sut);
                }));
    }

    @Test
    void commentOnLine_shouldSendTheLocationAndBody_whenCalled() throws IOException {
        final GitHubPullRequestReviewComment created = ReviewsFixtures.comment();
        when(github.pullRequests().comments().createReviewComment(eq(OWNER), eq(NAME), eq(NUMBER), any()))
                .thenReturn(created);
        final ArgumentCaptor<GitHubCreateReviewCommentPayload> payload =
                ArgumentCaptor.forClass(GitHubCreateReviewCommentPayload.class);

        final PullRequestReviewComment comment = sut.commentOnLine("abc123", "src/Main.java", 12, "Rename this");

        verify(github.pullRequests().comments())
                .createReviewComment(eq(OWNER), eq(NAME), eq(NUMBER), payload.capture());
        assertSoftly(softly -> {
            softly.assertThat(payload.getValue().commitId()).isEqualTo("abc123");
            softly.assertThat(payload.getValue().path()).isEqualTo("src/Main.java");
            softly.assertThat(payload.getValue().line()).isEqualTo(12);
            softly.assertThat(payload.getValue().body()).isEqualTo("Rename this");
            softly.assertThat(comment.response()).isSameAs(created);
            softly.assertThat(comment.pullRequest()).isSameAs(sut);
        });
    }

    @Test
    void commentOnLine_shouldThrowNullPointerException_whenBodyIsNull() {
        final Throwable thrown = catchThrowable(() -> sut.commentOnLine("abc123", "a.txt", 1, null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("body");
    }

    @Test
    void commentOnLine_shouldThrowNullPointerException_whenCommitIdIsNull() {
        final Throwable thrown = catchThrowable(() -> sut.commentOnLine(null, "a.txt", 1, "text"));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("commitId");
    }

    @Test
    void commentOnLine_shouldThrowNullPointerException_whenPathIsNull() {
        final Throwable thrown = catchThrowable(() -> sut.commentOnLine("abc123", null, 1, "text"));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("path");
    }

    @Test
    void reviewRequests_shouldReturnTheClientRecord_whenCalled() throws IOException {
        final GitHubPullRequestReviewRequest requests = mock(GitHubPullRequestReviewRequest.class);
        when(github.pullRequests().reviewRequests().listRequestedReviewers(OWNER, NAME, NUMBER))
                .thenReturn(requests);

        final GitHubPullRequestReviewRequest result = sut.reviewRequests();

        assertThat(result).isSameAs(requests);
    }

    @Test
    void requestReviewers_shouldSendTheLoginsAndReturnTheReloadedPullRequest_whenCalled() throws IOException {
        final GitHubPullRequest reloaded =
                GitHubPullRequestBuilder.builder(response).title("Reviewed").build();
        when(github.pullRequests().pullRequest().get(OWNER, NAME, NUMBER)).thenReturn(Optional.of(reloaded));
        final ArgumentCaptor<GitHubRequestReviewersPayload> payload =
                ArgumentCaptor.forClass(GitHubRequestReviewersPayload.class);

        final PullRequest result = sut.requestReviewers("hubot", "octocat");

        verify(github.pullRequests().reviewRequests())
                .requestReviewers(eq(OWNER), eq(NAME), eq(NUMBER), payload.capture());
        assertSoftly(softly -> {
            softly.assertThat(payload.getValue().reviewers()).containsExactly("hubot", "octocat");
            softly.assertThat(payload.getValue().teamReviewers()).isNullOrEmpty();
            softly.assertThat(result.response()).isSameAs(reloaded);
        });
    }

    @Test
    void requestReviewers_shouldThrowIllegalArgumentException_whenNoLoginIsGiven() {
        final Throwable thrown = catchThrowable(sut::requestReviewers);

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("logins");
    }

    @Test
    void removeReviewers_shouldSendTheLoginsAndReturnTheReloadedPullRequest_whenCalled() throws IOException {
        when(github.pullRequests().pullRequest().get(OWNER, NAME, NUMBER)).thenReturn(Optional.of(response));
        final ArgumentCaptor<GitHubRemoveReviewersPayload> payload =
                ArgumentCaptor.forClass(GitHubRemoveReviewersPayload.class);

        final PullRequest result = sut.removeReviewers("hubot");

        verify(github.pullRequests().reviewRequests())
                .removeRequestedReviewers(eq(OWNER), eq(NAME), eq(NUMBER), payload.capture());
        assertSoftly(softly -> {
            softly.assertThat(payload.getValue().reviewers()).containsExactly("hubot");
            softly.assertThat(result.response()).isSameAs(response);
        });
    }

    @Test
    void removeReviewers_shouldThrowIllegalArgumentException_whenNoLoginIsGiven() {
        final Throwable thrown = catchThrowable(sut::removeReviewers);

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("logins");
    }

    @Test
    void issue_shouldLoadTheIssueWithTheSameNumber_whenItExists() throws IOException {
        final GitHubIssue issueResponse = IssuesFixtures.issue();
        when(github.issues().issue().get(OWNER, NAME, NUMBER)).thenReturn(Optional.of(issueResponse));

        final Issue issue = sut.issue();

        assertSoftly(softly -> {
            softly.assertThat(issue.response()).isSameAs(issueResponse);
            softly.assertThat(issue.repository()).isSameAs(repository);
        });
    }

    @Test
    void issue_shouldThrowIllegalStateException_whenTheIssueIsGone() throws IOException {
        when(github.issues().issue().get(OWNER, NAME, NUMBER)).thenReturn(Optional.empty());

        final Throwable thrown = catchThrowable(sut::issue);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("7");
    }

    @Test
    void files_shouldStreamTheFilesOfThePullRequest_whenTheyExist() throws IOException {
        final GitHubDiffEntry file = mock(GitHubDiffEntry.class);
        when(github.pullRequests().pullRequest().listFiles(OWNER, NAME, NUMBER).stream())
                .thenReturn(Stream.of(file));

        final List<GitHubDiffEntry> files = sut.files().toList();

        assertThat(files).containsExactly(file);
    }

    @Test
    void commits_shouldStreamTheCommitsOfThePullRequest_whenTheyExist() throws IOException {
        final GitHubCommit commit = mock(GitHubCommit.class);
        when(github.pullRequests().pullRequest().listCommits(OWNER, NAME, NUMBER).stream())
                .thenReturn(Stream.of(commit));

        final List<GitHubCommit> commits = sut.commits().toList();

        assertThat(commits).containsExactly(commit);
    }

    @Test
    void commentOnLine_shouldThrowIllegalArgumentException_whenBodyIsBlank() {
        final Throwable thrown = catchThrowable(() -> sut.commentOnLine("abc123", "a.txt", 1, " "));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("body");
    }

    @Test
    void commentOnLine_shouldThrowIllegalArgumentException_whenCommitIdIsBlank() {
        final Throwable thrown = catchThrowable(() -> sut.commentOnLine(" ", "a.txt", 1, "text"));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("commitId");
    }

    @Test
    void commentOnLine_shouldThrowIllegalArgumentException_whenPathIsBlank() {
        final Throwable thrown = catchThrowable(() -> sut.commentOnLine("abc123", " ", 1, "text"));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("path");
    }

    @Test
    void commentOnLine_shouldThrowIllegalArgumentException_whenLineIsBelowOne() {
        final Throwable thrown = catchThrowable(() -> sut.commentOnLine("abc123", "a.txt", 0, "text"));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("line");
    }

    @Test
    void requestReviewers_shouldThrowIllegalArgumentException_whenNoValueIsGiven() {
        final Throwable thrown = catchThrowable(() -> sut.requestReviewers());

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("logins");
    }

    @Test
    void removeReviewers_shouldThrowIllegalArgumentException_whenNoValueIsGiven() {
        final Throwable thrown = catchThrowable(() -> sut.removeReviewers());

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("logins");
    }

    @Test
    void requestReviewers_shouldThrowIllegalArgumentException_whenALoginIsBlank() {
        final Throwable thrown = catchThrowable(() -> sut.requestReviewers("hubot", " "));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("logins");
    }

    @Test
    void removeReviewers_shouldThrowIllegalArgumentException_whenALoginIsBlank() {
        final Throwable thrown = catchThrowable(() -> sut.removeReviewers(" "));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("logins");
    }

    @Test
    void requestReviewers_shouldThrowNullPointerException_whenALoginIsNull() {
        final Throwable thrown = catchThrowable(() -> sut.requestReviewers("hubot", null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("logins");
    }

    @Test
    void removeReviewers_shouldThrowNullPointerException_whenALoginIsNull() {
        final Throwable thrown = catchThrowable(() -> sut.removeReviewers("hubot", null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("logins");
    }
}
