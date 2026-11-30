package io.github.piotr_janczukowicz.github.sdk.content;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.common.GitHubCommit;
import io.github.piotr_janczukowicz.github.api.common.GitHubCommitBuilder;
import io.github.piotr_janczukowicz.github.api.common.GitHubSimpleUser;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import io.github.piotr_janczukowicz.github.sdk.User;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.util.Optional;
import org.junit.jupiter.api.Test;

@UnitTest
class CommitTest {

    private final Repository repository = GitHubSdk.of(mock(GitHub.class)).repository("octocat", "hello-world");
    private final GitHubCommit response = RepositoryContentFixtures.commit();
    private final Commit sut = new Commit(repository, response);

    @Test
    void accessors_shouldExposeTheResponse_whenCommitIsLoaded() {
        assertSoftly(softly -> {
            softly.assertThat(sut.repository()).isSameAs(repository);
            softly.assertThat(sut.sha()).isEqualTo("abc123");
            softly.assertThat(sut.message()).isEqualTo("Fix the bug");
            softly.assertThat(sut.response()).isSameAs(response);
        });
    }

    @Test
    void author_shouldBeEmpty_whenTheResponseHasNoAuthor() {
        final Optional<User> author = sut.author();

        assertThat(author).isEmpty();
    }

    @Test
    void author_shouldReturnTheUser_whenTheResponseHasOne() {
        final GitHubSimpleUser user = mock(GitHubSimpleUser.class);
        when(user.login()).thenReturn("hubot");
        final Commit withAuthor = new Commit(
                repository, GitHubCommitBuilder.builder(response).author(user).build());

        final Optional<User> author = withAuthor.author();

        assertThat(author.map(User::login)).contains("hubot");
    }

    @Test
    void comment_shouldThrowIllegalArgumentException_whenTheLineIsLessThanOne() {
        final Throwable thrown = catchThrowable(() -> sut.comment("Note", "a.txt", 0));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("line");
    }
}
