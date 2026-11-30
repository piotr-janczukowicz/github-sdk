package io.github.piotr_janczukowicz.github.sdk.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.common.GitHubSimpleUser;
import io.github.piotr_janczukowicz.github.api.common.GitHubTeam;
import io.github.piotr_janczukowicz.github.api.teams.GitHubTeamMember;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.Organization;
import io.github.piotr_janczukowicz.github.sdk.Team;
import io.github.piotr_janczukowicz.github.sdk.User;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.lang.reflect.Constructor;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

@UnitTest
class HandlesTest {

    private final GitHub github = mock(GitHub.class);
    private final GitHubSdk sdk = GitHubSdk.of(github);
    private final Organization organization = sdk.organization("octo-org");

    @Test
    void constructor_shouldThrowUnsupportedOperationException_whenCalled() throws ReflectiveOperationException {
        final Constructor<Handles> constructor = Handles.class.getDeclaredConstructor();
        constructor.setAccessible(true);

        final Throwable thrown = catchThrowable(constructor::newInstance);

        assertThat(thrown).hasCauseInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void user_shouldReturnHandleOfTheLogin_whenSummaryHasOne() {
        final GitHubSimpleUser summary = user("octocat");

        final Optional<User> handle = Handles.user(sdk, summary);

        assertThat(handle.map(User::login)).hasValue("octocat");
        verifyNoInteractions(github);
    }

    @Test
    void user_shouldBeEmpty_whenSummaryIsNull() {
        final Optional<User> handle = Handles.user(sdk, null);

        assertThat(handle).isEmpty();
    }

    @Test
    void user_shouldBeEmpty_whenSummaryHasBlankLogin() {
        final GitHubSimpleUser summary = user(" ");

        final Optional<User> handle = Handles.user(sdk, summary);

        assertThat(handle).isEmpty();
    }

    @Test
    void users_shouldReturnHandlesInOrder_whenListHasSummaries() {
        final List<GitHubSimpleUser> summaries = List.of(user("octocat"), user(" "), user("hubot"));

        final List<User> handles = Handles.users(sdk, summaries);

        assertThat(handles).extracting(User::login).containsExactly("octocat", "hubot");
    }

    @Test
    void users_shouldBeEmpty_whenListIsNull() {
        final List<User> handles = Handles.users(sdk, (List<GitHubSimpleUser>) null);

        assertThat(handles).isEmpty();
    }

    @Test
    void users_shouldReturnHandlesInOrder_whenStreamHasSummaries() {
        final Stream<GitHubSimpleUser> summaries = Stream.of(user("octocat"), null, user("hubot"));

        final List<String> logins =
                Handles.users(sdk, summaries).map(User::login).toList();

        assertThat(logins).containsExactly("octocat", "hubot");
    }

    @Test
    void members_shouldReturnHandlesInOrder_whenStreamHasMembers() {
        final GitHubTeamMember named = mock(GitHubTeamMember.class);
        when(named.login()).thenReturn("octocat");
        final GitHubTeamMember unnamed = mock(GitHubTeamMember.class);
        final Stream<GitHubTeamMember> members = Stream.of(named, null, unnamed);

        final List<String> logins =
                Handles.members(sdk, members).map(User::login).toList();

        assertThat(logins).containsExactly("octocat");
    }

    @Test
    void teams_shouldReturnHandlesInTheOrganization_whenListHasSummaries() {
        final List<GitHubTeam> summaries = Arrays.asList(team("core"), null, team(" "), team("docs"));

        final List<Team> handles = Handles.teams(organization, summaries);

        assertSoftly(softly -> {
            softly.assertThat(handles).extracting(Team::slug).containsExactly("core", "docs");
            softly.assertThat(handles).extracting(Team::organization).containsOnly(organization);
        });
    }

    @Test
    void teams_shouldBeEmpty_whenListIsNull() {
        final List<Team> handles = Handles.teams(organization, (List<GitHubTeam>) null);

        assertThat(handles).isEmpty();
    }

    @Test
    void teams_shouldLeaveOutSummaries_whenSlugIsNull() {
        final Stream<GitHubTeam> summaries = Stream.of(mock(GitHubTeam.class), team("core"));

        final List<String> slugs =
                Handles.teams(organization, summaries).map(Team::slug).toList();

        assertThat(slugs).containsExactly("core");
    }

    private static GitHubSimpleUser user(final String login) {
        final GitHubSimpleUser summary = mock(GitHubSimpleUser.class);
        when(summary.login()).thenReturn(login);
        return summary;
    }

    private static GitHubTeam team(final String slug) {
        final GitHubTeam summary = mock(GitHubTeam.class);
        when(summary.slug()).thenReturn(slug);
        return summary;
    }
}
