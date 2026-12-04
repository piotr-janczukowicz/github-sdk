package io.github.piotr_janczukowicz.github.sdk.advisories;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.github.api.common.GitHubCvssSeverities;
import io.github.piotr_janczukowicz.github.api.common.GitHubSimpleUser;
import io.github.piotr_janczukowicz.github.api.common.GitHubTeam;
import io.github.piotr_janczukowicz.github.api.securityadvisories.GitHubRepositoryAdvisory;
import io.github.piotr_janczukowicz.github.api.securityadvisories.GitHubRepositoryAdvisoryCreditSummary;
import io.github.piotr_janczukowicz.github.api.securityadvisories.GitHubRepositoryAdvisoryVulnerability;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.util.List;
import org.junit.jupiter.api.Test;

@UnitTest
class AdvisoryFieldsTest {

    private static Advisory sut(final GitHubRepositoryAdvisory response) {
        return new Advisory(mock(Repository.class), response);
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
    void collaboratingUsers_shouldReturnTheValues_whenTheResponseHasThem() {
        final GitHubRepositoryAdvisory response = mock(GitHubRepositoryAdvisory.class);
        final List<GitHubSimpleUser> value = List.of(mock(GitHubSimpleUser.class));
        when(response.collaboratingUsers()).thenReturn(value);
        assertThat(sut(response).collaboratingUsers()).isEqualTo(value);
    }

    @Test
    void collaboratingUsers_shouldBeEmpty_whenTheResponseHasNone() {
        final GitHubRepositoryAdvisory response = mock(GitHubRepositoryAdvisory.class);
        when(response.collaboratingUsers()).thenReturn(null);
        assertThat(sut(response).collaboratingUsers()).isEmpty();
    }

    @Test
    void collaboratingTeams_shouldReturnTheValues_whenTheResponseHasThem() {
        final GitHubRepositoryAdvisory response = mock(GitHubRepositoryAdvisory.class);
        final List<GitHubTeam> value = List.of(mock(GitHubTeam.class));
        when(response.collaboratingTeams()).thenReturn(value);
        assertThat(sut(response).collaboratingTeams()).isEqualTo(value);
    }

    @Test
    void collaboratingTeams_shouldBeEmpty_whenTheResponseHasNone() {
        final GitHubRepositoryAdvisory response = mock(GitHubRepositoryAdvisory.class);
        when(response.collaboratingTeams()).thenReturn(null);
        assertThat(sut(response).collaboratingTeams()).isEmpty();
    }
}
