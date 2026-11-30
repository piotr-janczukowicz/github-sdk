package io.github.piotr_janczukowicz.github.sdk.advisories;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.common.GitHubCvssSeverities;
import io.github.piotr_janczukowicz.github.api.common.GitHubSimpleUser;
import io.github.piotr_janczukowicz.github.api.common.GitHubTeam;
import io.github.piotr_janczukowicz.github.api.securityadvisories.GitHubRepositoryAdvisory;
import io.github.piotr_janczukowicz.github.api.securityadvisories.GitHubRepositoryAdvisoryCreditSummary;
import io.github.piotr_janczukowicz.github.api.securityadvisories.GitHubRepositoryAdvisoryVulnerability;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.Team;
import io.github.piotr_janczukowicz.github.sdk.User;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.util.List;
import org.junit.jupiter.api.Test;

@UnitTest
class AdvisoryFieldsTest {

    private static Advisory sut(final GitHubRepositoryAdvisory response) {
        return new Advisory(GitHubSdk.of(mock(GitHub.class)).repository("octo-org", "hello-world"), response);
    }

    @Test
    void description_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitHubRepositoryAdvisory response = mock(GitHubRepositoryAdvisory.class);
        final String value = "sample";
        when(response.description()).thenReturn(value);
        assertThat(sut(response).description()).contains(value);
    }

    @Test
    void description_shouldBeEmpty_whenTheResponseHasNone() {
        final GitHubRepositoryAdvisory response = mock(GitHubRepositoryAdvisory.class);
        when(response.description()).thenReturn(null);
        assertThat(sut(response).description()).isEmpty();
    }

    @Test
    void cveId_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitHubRepositoryAdvisory response = mock(GitHubRepositoryAdvisory.class);
        final String value = "sample";
        when(response.cveId()).thenReturn(value);
        assertThat(sut(response).cveId()).contains(value);
    }

    @Test
    void cveId_shouldBeEmpty_whenTheResponseHasNone() {
        final GitHubRepositoryAdvisory response = mock(GitHubRepositoryAdvisory.class);
        when(response.cveId()).thenReturn(null);
        assertThat(sut(response).cveId()).isEmpty();
    }

    @Test
    void vulnerabilities_shouldReturnTheValues_whenTheResponseHasThem() {
        final GitHubRepositoryAdvisory response = mock(GitHubRepositoryAdvisory.class);
        final List<GitHubRepositoryAdvisoryVulnerability> value =
                List.of(mock(GitHubRepositoryAdvisoryVulnerability.class));
        when(response.vulnerabilities()).thenReturn(value);
        assertThat(sut(response).vulnerabilities()).isEqualTo(value);
    }

    @Test
    void vulnerabilities_shouldBeEmpty_whenTheResponseHasNone() {
        final GitHubRepositoryAdvisory response = mock(GitHubRepositoryAdvisory.class);
        when(response.vulnerabilities()).thenReturn(null);
        assertThat(sut(response).vulnerabilities()).isEmpty();
    }

    @Test
    void cweIds_shouldReturnTheValues_whenTheResponseHasThem() {
        final GitHubRepositoryAdvisory response = mock(GitHubRepositoryAdvisory.class);
        final List<String> value = List.of("sample");
        when(response.cweIds()).thenReturn(value);
        assertThat(sut(response).cweIds()).isEqualTo(value);
    }

    @Test
    void cweIds_shouldBeEmpty_whenTheResponseHasNone() {
        final GitHubRepositoryAdvisory response = mock(GitHubRepositoryAdvisory.class);
        when(response.cweIds()).thenReturn(null);
        assertThat(sut(response).cweIds()).isEmpty();
    }

    @Test
    void credits_shouldReturnTheValues_whenTheResponseHasThem() {
        final GitHubRepositoryAdvisory response = mock(GitHubRepositoryAdvisory.class);
        final List<GitHubRepositoryAdvisoryCreditSummary> value =
                List.of(mock(GitHubRepositoryAdvisoryCreditSummary.class));
        when(response.credits()).thenReturn(value);
        assertThat(sut(response).credits()).isEqualTo(value);
    }

    @Test
    void credits_shouldBeEmpty_whenTheResponseHasNone() {
        final GitHubRepositoryAdvisory response = mock(GitHubRepositoryAdvisory.class);
        when(response.credits()).thenReturn(null);
        assertThat(sut(response).credits()).isEmpty();
    }

    @Test
    void cvssSeverities_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitHubRepositoryAdvisory response = mock(GitHubRepositoryAdvisory.class);
        final GitHubCvssSeverities value = mock(GitHubCvssSeverities.class);
        when(response.cvssSeverities()).thenReturn(value);
        assertThat(sut(response).cvssSeverities()).contains(value);
    }

    @Test
    void cvssSeverities_shouldBeEmpty_whenTheResponseHasNone() {
        final GitHubRepositoryAdvisory response = mock(GitHubRepositoryAdvisory.class);
        when(response.cvssSeverities()).thenReturn(null);
        assertThat(sut(response).cvssSeverities()).isEmpty();
    }

    @Test
    void collaboratingUsers_shouldReturnUserHandles_whenTheResponseHasThem() {
        final GitHubRepositoryAdvisory response = mock(GitHubRepositoryAdvisory.class);
        final GitHubSimpleUser user = mock(GitHubSimpleUser.class);
        when(user.login()).thenReturn("hubot");
        when(response.collaboratingUsers()).thenReturn(List.of(user));

        final List<User> users = sut(response).collaboratingUsers();

        assertThat(users).extracting(User::login).containsExactly("hubot");
    }

    @Test
    void collaboratingUsers_shouldBeEmpty_whenTheResponseHasNone() {
        final GitHubRepositoryAdvisory response = mock(GitHubRepositoryAdvisory.class);
        when(response.collaboratingUsers()).thenReturn(null);
        assertThat(sut(response).collaboratingUsers()).isEmpty();
    }

    @Test
    void collaboratingTeams_shouldReturnTeamHandles_whenTheResponseHasThem() {
        final GitHubRepositoryAdvisory response = mock(GitHubRepositoryAdvisory.class);
        final GitHubTeam team = mock(GitHubTeam.class);
        when(team.slug()).thenReturn("core");
        when(response.collaboratingTeams()).thenReturn(List.of(team));

        final List<Team> teams = sut(response).collaboratingTeams();

        assertSoftly(softly -> {
            softly.assertThat(teams).extracting(Team::slug).containsExactly("core");
            softly.assertThat(teams)
                    .extracting(found -> found.organization().login())
                    .containsExactly("octo-org");
        });
    }

    @Test
    void collaboratingTeams_shouldBeEmpty_whenTheResponseHasNone() {
        final GitHubRepositoryAdvisory response = mock(GitHubRepositoryAdvisory.class);
        when(response.collaboratingTeams()).thenReturn(null);
        assertThat(sut(response).collaboratingTeams()).isEmpty();
    }
}
