package io.github.piotr_janczukowicz.github.sdk;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.common.GitHubMinimalRepository;
import io.github.piotr_janczukowicz.github.api.common.GitHubSimpleUser;
import io.github.piotr_janczukowicz.github.api.teams.GitHubTeamFull;
import io.github.piotr_janczukowicz.github.api.teams.GitHubTeamMember;
import io.github.piotr_janczukowicz.github.sdk.internal.Internals;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

@UnitTest
class TeamTest {

    private static final String ORG = "octo-org";
    private static final String SLUG = "core";

    private final GitHub github = mock(GitHub.class, RETURNS_DEEP_STUBS);
    private final GitHubSdk sdk = GitHubSdk.of(github);
    private final Organization organization = sdk.organization(ORG);
    private final GitHubTeamFull response = teamResponse();
    private final Team sut = new Team(organization, response);
    private final Team handle = Internals.teamHandle(organization, SLUG);

    @Test
    void constructor_shouldExposeTheResponse_whenTeamIsLoaded() {
        when(response.name()).thenReturn("Core team");

        assertSoftly(softly -> {
            softly.assertThat(sut.organization()).isSameAs(organization);
            softly.assertThat(sut.slug()).isEqualTo(SLUG);
            softly.assertThat(sut.name()).isEqualTo("Core team");
            softly.assertThat(sut.response()).isSameAs(response);
        });
    }

    @Test
    void members_shouldStreamTheMembers_whenTheTeamHasMembers() throws IOException {
        final GitHubTeamMember member = mock(GitHubTeamMember.class);
        when(member.login()).thenReturn("hubot");
        when(github.teams().members().listMembersInOrg(ORG, SLUG).stream()).thenReturn(Stream.of(member));

        final List<String> members = sut.members().map(User::login).toList();

        assertThat(members).containsExactly("hubot");
    }

    @Test
    void repositories_shouldReturnHandlesOfTheListedRepositories_whenTheTeamHasRepositories() throws IOException {
        final GitHubSimpleUser owner = mock(GitHubSimpleUser.class);
        when(owner.login()).thenReturn(ORG);
        final GitHubMinimalRepository listed = mock(GitHubMinimalRepository.class);
        when(listed.owner()).thenReturn(owner);
        when(listed.name()).thenReturn("hello-world");
        when(github.teams().team().listReposInOrg(ORG, SLUG).stream()).thenReturn(Stream.of(listed));

        final List<Repository> repositories = sut.repositories().toList();

        assertSoftly(softly -> {
            softly.assertThat(repositories).hasSize(1);
            softly.assertThat(repositories.getFirst().owner()).isEqualTo(ORG);
            softly.assertThat(repositories.getFirst().name()).isEqualTo("hello-world");
        });
    }

    @Test
    void refresh_shouldReturnReloadedTeam_whenGitHubHasIt() throws IOException {
        final GitHubTeamFull reloaded = mock(GitHubTeamFull.class);
        when(github.teams().team().getByName(ORG, SLUG)).thenReturn(Optional.of(reloaded));

        final Team refreshed = sut.refresh();

        assertSoftly(softly -> {
            softly.assertThat(refreshed.response()).isSameAs(reloaded);
            softly.assertThat(refreshed.organization()).isSameAs(organization);
        });
    }

    @Test
    void refresh_shouldThrowIllegalStateException_whenTeamIsGone() throws IOException {
        when(github.teams().team().getByName(ORG, SLUG)).thenReturn(Optional.empty());

        final Throwable thrown = catchThrowable(sut::refresh);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("Team core is gone");
    }

    @Test
    void slug_shouldReturnSlug_whenTeamIsAHandle() {
        final String slug = handle.slug();

        assertThat(slug).isEqualTo(SLUG);
    }

    @Test
    void accessors_shouldThrowIllegalStateException_whenTeamIsAHandle() {
        final List<Throwable> thrown = List.of(
                catchThrowable(handle::name),
                catchThrowable(handle::description),
                catchThrowable(handle::privacy),
                catchThrowable(handle::notificationSetting),
                catchThrowable(handle::parent),
                catchThrowable(handle::createdAt),
                catchThrowable(handle::updatedAt),
                catchThrowable(handle::response));

        assertThat(thrown)
                .isNotEmpty()
                .allSatisfy(each -> assertThat(each)
                        .isInstanceOf(IllegalStateException.class)
                        .hasMessage("Team octo-org/core is not loaded; call find()"));
    }

    @Test
    void members_shouldListBySlug_whenTeamIsAHandle() throws IOException {
        final GitHubTeamMember member = mock(GitHubTeamMember.class);
        when(member.login()).thenReturn("hubot");
        when(github.teams().members().listMembersInOrg(ORG, SLUG).stream()).thenReturn(Stream.of(member));

        final List<String> members = handle.members().map(User::login).toList();

        assertThat(members).containsExactly("hubot");
    }

    @Test
    void find_shouldReturnLoadedTeam_whenGitHubAnswers() throws IOException {
        final GitHubTeamFull loaded = teamResponse();
        when(loaded.name()).thenReturn("Core team");
        when(github.teams().team().getByName(ORG, SLUG)).thenReturn(Optional.of(loaded));

        final Optional<Team> found = handle.find();

        assertSoftly(softly -> {
            softly.assertThat(found.map(Team::name)).hasValue("Core team");
            softly.assertThat(found.map(Team::organization)).containsSame(organization);
        });
    }

    @Test
    void find_shouldReturnEmpty_whenGitHubAnswers404() throws IOException {
        when(github.teams().team().getByName(ORG, SLUG)).thenReturn(Optional.empty());

        final Optional<Team> found = handle.find();

        assertThat(found).isEmpty();
    }

    @Test
    void refresh_shouldLoad_whenTeamIsAHandle() throws IOException {
        final GitHubTeamFull loaded = teamResponse();
        when(github.teams().team().getByName(ORG, SLUG)).thenReturn(Optional.of(loaded));

        final Team refreshed = handle.refresh();

        assertThat(refreshed.response()).isSameAs(loaded);
    }

    @Test
    void teamHandle_shouldMakeNoRequest_whenBuilt() {
        final GitHub client = mock(GitHub.class);

        final Team built = Internals.teamHandle(GitHubSdk.of(client).organization(ORG), SLUG);

        assertThat(built.slug()).isEqualTo(SLUG);
        verifyNoInteractions(client);
    }

    private static GitHubTeamFull teamResponse() {
        final GitHubTeamFull response = mock(GitHubTeamFull.class);
        lenient().when(response.slug()).thenReturn(SLUG);
        return response;
    }
}
