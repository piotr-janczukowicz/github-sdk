package io.github.piotr_janczukowicz.github.sdk;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.github.api.common.GitHubTeamSimple;
import io.github.piotr_janczukowicz.github.api.teams.GitHubTeamFull;
import io.github.piotr_janczukowicz.github.api.teams.GitHubTeamNotificationSetting;
import io.github.piotr_janczukowicz.github.api.teams.GitHubTeamPrivacy;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.util.Optional;
import org.junit.jupiter.api.Test;

@UnitTest
class TeamFieldsTest {

    private static Team sut(final GitHubTeamFull response) {
        return new Team(mock(Organization.class), response);
    }

    @Test
    void description_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitHubTeamFull response = mock(GitHubTeamFull.class);
        final String value = "sample";
        when(response.description()).thenReturn(value);
        assertThat(sut(response).description()).contains(value);
    }

    @Test
    void description_shouldBeEmpty_whenTheResponseHasNone() {
        final GitHubTeamFull response = mock(GitHubTeamFull.class);
        when(response.description()).thenReturn(null);
        assertThat(sut(response).description()).isEmpty();
    }

    @Test
    void privacy_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitHubTeamFull response = mock(GitHubTeamFull.class);
        final GitHubTeamPrivacy value = GitHubTeamPrivacy.SECRET;
        when(response.privacy()).thenReturn(value);
        assertThat(sut(response).privacy()).contains(value);
    }

    @Test
    void privacy_shouldBeEmpty_whenTheResponseHasNone() {
        final GitHubTeamFull response = mock(GitHubTeamFull.class);
        when(response.privacy()).thenReturn(null);
        assertThat(sut(response).privacy()).isEmpty();
    }

    @Test
    void notificationSetting_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitHubTeamFull response = mock(GitHubTeamFull.class);
        final GitHubTeamNotificationSetting value = GitHubTeamNotificationSetting.NOTIFICATIONS_ENABLED;
        when(response.notificationSetting()).thenReturn(value);
        assertThat(sut(response).notificationSetting()).contains(value);
    }

    @Test
    void notificationSetting_shouldBeEmpty_whenTheResponseHasNone() {
        final GitHubTeamFull response = mock(GitHubTeamFull.class);
        when(response.notificationSetting()).thenReturn(null);
        assertThat(sut(response).notificationSetting()).isEmpty();
    }

    @Test
    void parent_shouldReturnTeamHandle_whenTheResponseHasOne() {
        final GitHubTeamFull response = mock(GitHubTeamFull.class);
        final GitHubTeamSimple parent = mock(GitHubTeamSimple.class);
        when(parent.slug()).thenReturn("platform");
        when(response.parent()).thenReturn(parent);

        final Optional<Team> found = sut(response).parent();

        assertThat(found.map(Team::slug)).hasValue("platform");
    }

    @Test
    void parent_shouldBeEmpty_whenTheResponseHasNone() {
        final GitHubTeamFull response = mock(GitHubTeamFull.class);
        when(response.parent()).thenReturn(null);
        assertThat(sut(response).parent()).isEmpty();
    }
}
