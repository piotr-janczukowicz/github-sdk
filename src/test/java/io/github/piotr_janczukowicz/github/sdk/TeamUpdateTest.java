package io.github.piotr_janczukowicz.github.sdk;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.teams.GitHubTeamFull;
import io.github.piotr_janczukowicz.github.api.teams.GitHubTeamNotificationSetting;
import io.github.piotr_janczukowicz.github.api.teams.GitHubTeamPrivacy;
import io.github.piotr_janczukowicz.github.api.teams.GitHubUpdateTeamPayload;
import io.github.piotr_janczukowicz.github.sdk.fixtures.OrganizationFixtures;
import io.github.piotr_janczukowicz.json.OptionalNull;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

@UnitTest
class TeamUpdateTest {

    private static final String ORG = OrganizationFixtures.ORG;
    private static final String SLUG = OrganizationFixtures.SLUG;

    private final GitHub github = mock(GitHub.class, RETURNS_DEEP_STUBS);
    private final Organization organization = GitHubSdk.of(github).organization(ORG);
    private final Team team = new Team(organization, OrganizationFixtures.team());

    @Test
    void send_shouldSendOnlyTheSetFieldsAndReturnTheTeam_whenSeveralFieldsAreSet() throws IOException {
        final GitHubTeamFull updated = OrganizationFixtures.team();
        final ArgumentCaptor<GitHubUpdateTeamPayload> payload = ArgumentCaptor.forClass(GitHubUpdateTeamPayload.class);
        when(github.teams().team().updateInOrg(eq(ORG), eq(SLUG), any(GitHubUpdateTeamPayload.class)))
                .thenReturn(updated);

        final Team result = team.update()
                .name("Core")
                .description("The core team")
                .privacy(GitHubTeamPrivacy.CLOSED)
                .notificationSetting(GitHubTeamNotificationSetting.NOTIFICATIONS_DISABLED)
                .send();

        verify(github.teams().team()).updateInOrg(eq(ORG), eq(SLUG), payload.capture());
        assertSoftly(softly -> {
            softly.assertThat(payload.getValue().name()).isEqualTo("Core");
            softly.assertThat(payload.getValue().description()).isEqualTo("The core team");
            softly.assertThat(payload.getValue().privacy()).isEqualTo(GitHubTeamPrivacy.CLOSED);
            softly.assertThat(payload.getValue().notificationSetting())
                    .isEqualTo(GitHubTeamNotificationSetting.NOTIFICATIONS_DISABLED);
            softly.assertThat(payload.getValue().permission()).isNull();
            softly.assertThat(payload.getValue().parentTeamId()).isNull();
            softly.assertThat(payload.getValue().parentTeamSlug()).isNull();
            softly.assertThat(result.response()).isSameAs(updated);
            softly.assertThat(result.organization()).isSameAs(organization);
        });
    }

    @Test
    void send_shouldSendTheParentTeamIdOnly_whenTheIdIsSetAfterTheSlug() throws IOException {
        final GitHubUpdateTeamPayload payload =
                sentPayload(team.update().parentTeamSlug("platform").parentTeamId(7L));

        assertSoftly(softly -> {
            softly.assertThat(payload.parentTeamId()).isEqualTo(OptionalNull.of(7L));
            softly.assertThat(payload.parentTeamSlug()).isNull();
        });
    }

    @Test
    void send_shouldSendTheParentTeamSlugOnly_whenTheSlugIsSetAfterTheId() throws IOException {
        final GitHubUpdateTeamPayload payload =
                sentPayload(team.update().parentTeamId(7L).parentTeamSlug("platform"));

        assertSoftly(softly -> {
            softly.assertThat(payload.parentTeamSlug()).isEqualTo(OptionalNull.of("platform"));
            softly.assertThat(payload.parentTeamId()).isNull();
        });
    }

    @Test
    void send_shouldSendANullParentTeamId_whenTheParentIsCleared() throws IOException {
        final GitHubUpdateTeamPayload payload =
                sentPayload(team.update().parentTeamSlug("platform").clearParentTeam());

        assertSoftly(softly -> {
            softly.assertThat(payload.parentTeamId()).isEqualTo(OptionalNull.ofNull());
            softly.assertThat(payload.parentTeamSlug()).isNull();
        });
    }

    @Test
    void send_shouldThrowIllegalStateExceptionWithoutARequest_whenNothingIsSet() {
        final TeamUpdate update = team.update();

        final Throwable thrown = catchThrowable(update::send);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("nothing");
        verifyNoInteractions(github.teams().team());
    }

    @Test
    void name_shouldThrowIllegalArgumentException_whenNameIsBlank() {
        final TeamUpdate update = team.update();

        final Throwable thrown = catchThrowable(() -> update.name(" "));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("name");
    }

    @Test
    void description_shouldThrowNullPointerException_whenDescriptionIsNull() {
        final TeamUpdate update = team.update();

        final Throwable thrown = catchThrowable(() -> update.description(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("description");
    }

    @Test
    void privacy_shouldThrowNullPointerException_whenPrivacyIsNull() {
        final TeamUpdate update = team.update();

        final Throwable thrown = catchThrowable(() -> update.privacy(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("privacy");
    }

    @Test
    void notificationSetting_shouldThrowNullPointerException_whenSettingIsNull() {
        final TeamUpdate update = team.update();

        final Throwable thrown = catchThrowable(() -> update.notificationSetting(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("notificationSetting");
    }

    @Test
    void parentTeamSlug_shouldThrowIllegalArgumentException_whenSlugIsBlank() {
        final TeamUpdate update = team.update();

        final Throwable thrown = catchThrowable(() -> update.parentTeamSlug(" "));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("parentTeamSlug");
    }

    private GitHubUpdateTeamPayload sentPayload(final TeamUpdate update) throws IOException {
        final ArgumentCaptor<GitHubUpdateTeamPayload> payload = ArgumentCaptor.forClass(GitHubUpdateTeamPayload.class);
        final GitHubTeamFull updated = OrganizationFixtures.team();
        when(github.teams().team().updateInOrg(eq(ORG), eq(SLUG), any(GitHubUpdateTeamPayload.class)))
                .thenReturn(updated);
        update.send();
        verify(github.teams().team()).updateInOrg(eq(ORG), eq(SLUG), payload.capture());
        return payload.getValue();
    }
}
