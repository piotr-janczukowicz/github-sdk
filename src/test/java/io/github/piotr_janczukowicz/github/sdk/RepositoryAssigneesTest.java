package io.github.piotr_janczukowicz.github.sdk;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.common.GitHubSimpleUser;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

@UnitTest
class RepositoryAssigneesTest {

    private static final String OWNER = "octocat";
    private static final String NAME = "hello-world";

    private final GitHub github = mock(GitHub.class, RETURNS_DEEP_STUBS);
    private final Repository sut = GitHubSdk.of(github).repository(OWNER, NAME);

    @Test
    void assignees_shouldStreamTheUsers_whenTheyExist() throws IOException {
        final GitHubSimpleUser user = mock(GitHubSimpleUser.class);
        when(user.login()).thenReturn("hubot");
        when(github.issues().assignees().listAssignees(OWNER, NAME).stream()).thenReturn(Stream.of(user));

        final List<String> assignees = sut.assignees().map(User::login).toList();

        assertThat(assignees).containsExactly("hubot");
    }

    @Test
    void canBeAssigned_shouldReturnTrue_whenGitHubAnswersYes() throws IOException {
        when(github.issues().assignees().checkUserCanBeAssigned(OWNER, NAME, "hubot"))
                .thenReturn(true);

        final boolean isAssignable = sut.canBeAssigned("hubot");

        assertThat(isAssignable).isTrue();
    }

    @Test
    void canBeAssigned_shouldReturnFalse_whenGitHubAnswersNo() throws IOException {
        when(github.issues().assignees().checkUserCanBeAssigned(OWNER, NAME, "ghost"))
                .thenReturn(false);

        final boolean isAssignable = sut.canBeAssigned("ghost");

        assertThat(isAssignable).isFalse();
    }

    @Test
    void canBeAssigned_shouldThrowNullPointerException_whenTheLoginIsNull() {
        final Throwable thrown = catchThrowable(() -> sut.canBeAssigned(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("login");
    }

    @Test
    void canBeAssigned_shouldThrowIllegalArgumentException_whenTheLoginIsBlank() {
        final Throwable thrown = catchThrowable(() -> sut.canBeAssigned(" "));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("login");
    }
}
