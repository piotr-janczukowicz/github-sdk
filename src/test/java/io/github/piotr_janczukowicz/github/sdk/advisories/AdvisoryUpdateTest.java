package io.github.piotr_janczukowicz.github.sdk.advisories;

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
import io.github.piotr_janczukowicz.github.api.securityadvisories.GitHubRepositoryAdvisory;
import io.github.piotr_janczukowicz.github.api.securityadvisories.GitHubRepositoryAdvisoryCreditPayload;
import io.github.piotr_janczukowicz.github.api.securityadvisories.GitHubRepositoryAdvisoryPackagePayload;
import io.github.piotr_janczukowicz.github.api.securityadvisories.GitHubRepositoryAdvisorySeverity;
import io.github.piotr_janczukowicz.github.api.securityadvisories.GitHubRepositoryAdvisoryUpdateState;
import io.github.piotr_janczukowicz.github.api.securityadvisories.GitHubRepositoryAdvisoryVulnerabilityPayload;
import io.github.piotr_janczukowicz.github.api.securityadvisories.GitHubSecurityAdvisoriesRepositoryAdvisoriesApi;
import io.github.piotr_janczukowicz.github.api.securityadvisories.GitHubSecurityAdvisoryCreditType;
import io.github.piotr_janczukowicz.github.api.securityadvisories.GitHubSecurityAdvisoryEcosystem;
import io.github.piotr_janczukowicz.github.api.securityadvisories.GitHubUpdateRepositoryAdvisoryPayload;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import io.github.piotr_janczukowicz.github.sdk.fixtures.AdvisoryFixtures;
import io.github.piotr_janczukowicz.json.OptionalNull;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

@UnitTest
class AdvisoryUpdateTest {

    private static final String OWNER = "octocat";
    private static final String NAME = "hello-world";
    private static final String GHSA = AdvisoryFixtures.GHSA;

    private final GitHub github = mock(GitHub.class, RETURNS_DEEP_STUBS);
    private final GitHubSecurityAdvisoriesRepositoryAdvisoriesApi api =
            github.securityAdvisories().repositoryAdvisories();
    private final Repository repository = GitHubSdk.of(github).repository(OWNER, NAME);
    private final Advisory advisory = new Advisory(repository, AdvisoryFixtures.advisory());

    @Test
    void send_shouldSendOnlyTheSetFieldsAndReturnTheAdvisory_whenTextAndStateAreSet() throws IOException {
        final GitHubRepositoryAdvisory updated = AdvisoryFixtures.advisory();
        when(api.updateRepositoryAdvisory(
                        eq(OWNER), eq(NAME), eq(GHSA), any(GitHubUpdateRepositoryAdvisoryPayload.class)))
                .thenReturn(updated);

        final Advisory result = advisory.update()
                .summary("Injection in parser")
                .description("A crafted input runs code.")
                .cveId("CVE-2026-0001")
                .state(GitHubRepositoryAdvisoryUpdateState.PUBLISHED)
                .send();

        final GitHubUpdateRepositoryAdvisoryPayload payload = sentPayload();
        assertSoftly(softly -> {
            softly.assertThat(payload.summary()).isEqualTo("Injection in parser");
            softly.assertThat(payload.description()).isEqualTo("A crafted input runs code.");
            softly.assertThat(payload.cveId()).isEqualTo(OptionalNull.of("CVE-2026-0001"));
            softly.assertThat(payload.state()).isEqualTo(GitHubRepositoryAdvisoryUpdateState.PUBLISHED);
            softly.assertThat(payload.vulnerabilities()).isNull();
            softly.assertThat(payload.severity()).isNull();
            softly.assertThat(payload.cvssVectorString()).isNull();
            softly.assertThat(result.response()).isSameAs(updated);
            softly.assertThat(result.repository()).isSameAs(repository);
        });
    }

    @Test
    void send_shouldSendTheLists_whenTheyAreSet() throws IOException {
        final GitHubRepositoryAdvisoryVulnerabilityPayload vulnerability =
                new GitHubRepositoryAdvisoryVulnerabilityPayload(
                        new GitHubRepositoryAdvisoryPackagePayload(
                                GitHubSecurityAdvisoryEcosystem.MAVEN, OptionalNull.of("acme")),
                        null,
                        null,
                        null);
        final GitHubRepositoryAdvisoryCreditPayload credit =
                new GitHubRepositoryAdvisoryCreditPayload("hubot", GitHubSecurityAdvisoryCreditType.FINDER);
        stubUpdate();

        advisory.update()
                .vulnerabilities(List.of(vulnerability))
                .cweIds(List.of("CWE-79"))
                .credits(List.of(credit))
                .collaboratingUsers(List.of("hubot"))
                .collaboratingTeams(List.of("core"))
                .send();

        final GitHubUpdateRepositoryAdvisoryPayload payload = sentPayload();
        assertSoftly(softly -> {
            softly.assertThat(payload.vulnerabilities()).containsExactly(vulnerability);
            softly.assertThat(payload.cweIds()).isEqualTo(OptionalNull.of(List.of("CWE-79")));
            softly.assertThat(payload.credits()).isEqualTo(OptionalNull.of(List.of(credit)));
            softly.assertThat(payload.collaboratingUsers()).isEqualTo(OptionalNull.of(List.of("hubot")));
            softly.assertThat(payload.collaboratingTeams()).isEqualTo(OptionalNull.of(List.of("core")));
        });
    }

    @Test
    void send_shouldSendTheSeverityOnly_whenTheSeverityIsSetAfterTheVector() throws IOException {
        stubUpdate();

        advisory.update()
                .cvssVectorString("CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:H/A:H")
                .severity(GitHubRepositoryAdvisorySeverity.HIGH)
                .send();

        final GitHubUpdateRepositoryAdvisoryPayload payload = sentPayload();
        assertSoftly(softly -> {
            softly.assertThat(payload.severity()).isEqualTo(OptionalNull.of(GitHubRepositoryAdvisorySeverity.HIGH));
            softly.assertThat(payload.cvssVectorString()).isNull();
        });
    }

    @Test
    void send_shouldSendTheVectorOnly_whenTheVectorIsSetAfterTheSeverity() throws IOException {
        stubUpdate();

        advisory.update()
                .severity(GitHubRepositoryAdvisorySeverity.HIGH)
                .cvssVectorString("CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:H/A:H")
                .send();

        final GitHubUpdateRepositoryAdvisoryPayload payload = sentPayload();
        assertSoftly(softly -> {
            softly.assertThat(payload.cvssVectorString())
                    .isEqualTo(OptionalNull.of("CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:H/A:H"));
            softly.assertThat(payload.severity()).isNull();
        });
    }

    @Test
    void send_shouldSendANullCveId_whenTheCveIdIsCleared() throws IOException {
        stubUpdate();

        advisory.update().clearCveId().send();

        assertThat(sentPayload().cveId()).isEqualTo(OptionalNull.ofNull());
    }

    @Test
    void send_shouldThrowIllegalStateExceptionWithoutARequest_whenNothingIsSet() {
        final AdvisoryUpdate update = advisory.update();

        final Throwable thrown = catchThrowable(update::send);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("nothing");
        verifyNoInteractions(api);
    }

    @Test
    void summary_shouldThrowIllegalArgumentException_whenSummaryIsBlank() {
        final AdvisoryUpdate update = advisory.update();

        final Throwable thrown = catchThrowable(() -> update.summary(" "));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("summary");
    }

    @Test
    void description_shouldThrowNullPointerException_whenDescriptionIsNull() {
        final AdvisoryUpdate update = advisory.update();

        final Throwable thrown = catchThrowable(() -> update.description(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("description");
    }

    @Test
    void cveId_shouldThrowIllegalArgumentException_whenCveIdIsBlank() {
        final AdvisoryUpdate update = advisory.update();

        final Throwable thrown = catchThrowable(() -> update.cveId(" "));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("cveId");
    }

    @Test
    void cweIds_shouldThrowIllegalArgumentException_whenAnIdIsBlank() {
        final AdvisoryUpdate update = advisory.update();
        final List<String> ids = Arrays.asList("CWE-79", " ");

        final Throwable thrown = catchThrowable(() -> update.cweIds(ids));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("cweIds");
    }

    @Test
    void vulnerabilities_shouldThrowNullPointerException_whenVulnerabilitiesAreNull() {
        final AdvisoryUpdate update = advisory.update();

        final Throwable thrown = catchThrowable(() -> update.vulnerabilities(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("vulnerabilities");
    }

    @Test
    void severity_shouldThrowNullPointerException_whenSeverityIsNull() {
        final AdvisoryUpdate update = advisory.update();

        final Throwable thrown = catchThrowable(() -> update.severity(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("severity");
    }

    @Test
    void state_shouldThrowNullPointerException_whenStateIsNull() {
        final AdvisoryUpdate update = advisory.update();

        final Throwable thrown = catchThrowable(() -> update.state(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("state");
    }

    private void stubUpdate() throws IOException {
        final GitHubRepositoryAdvisory updated = AdvisoryFixtures.advisory();
        when(api.updateRepositoryAdvisory(
                        eq(OWNER), eq(NAME), eq(GHSA), any(GitHubUpdateRepositoryAdvisoryPayload.class)))
                .thenReturn(updated);
    }

    private GitHubUpdateRepositoryAdvisoryPayload sentPayload() throws IOException {
        final ArgumentCaptor<GitHubUpdateRepositoryAdvisoryPayload> payload =
                ArgumentCaptor.forClass(GitHubUpdateRepositoryAdvisoryPayload.class);
        verify(api).updateRepositoryAdvisory(eq(OWNER), eq(NAME), eq(GHSA), payload.capture());
        return payload.getValue();
    }
}
