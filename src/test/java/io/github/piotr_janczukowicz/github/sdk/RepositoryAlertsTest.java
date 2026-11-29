package io.github.piotr_janczukowicz.github.sdk;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.codescanning.GitHubCodeScanningAlert;
import io.github.piotr_janczukowicz.github.api.codescanning.GitHubCodeScanningAlertItems;
import io.github.piotr_janczukowicz.github.api.codescanning.GitHubCodeScanningCodeScanningApi;
import io.github.piotr_janczukowicz.github.api.dependabot.GitHubDependabotAlert;
import io.github.piotr_janczukowicz.github.api.dependabot.GitHubDependabotAlertsApi;
import io.github.piotr_janczukowicz.github.api.dependabot.GitHubListAlertsForRepoFilter;
import io.github.piotr_janczukowicz.github.api.secretscanning.GitHubListSecretScanningAlertsFilter;
import io.github.piotr_janczukowicz.github.api.secretscanning.GitHubSecretScanningAlert;
import io.github.piotr_janczukowicz.github.api.secretscanning.GitHubSecretScanningAlertWithMetadata;
import io.github.piotr_janczukowicz.github.api.secretscanning.GitHubSecretScanningAlertsApi;
import io.github.piotr_janczukowicz.github.sdk.fixtures.SecurityFixtures;
import io.github.piotr_janczukowicz.github.sdk.security.CodeScanningAlert;
import io.github.piotr_janczukowicz.github.sdk.security.DependabotAlert;
import io.github.piotr_janczukowicz.github.sdk.security.RepositorySecurity;
import io.github.piotr_janczukowicz.github.sdk.security.SecretScanningAlert;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

@UnitTest
class RepositoryAlertsTest {

    private static final String OWNER = "octocat";
    private static final String NAME = "hello-world";

    private final GitHub github = mock(GitHub.class, RETURNS_DEEP_STUBS);
    private final Repository sut = GitHubSdk.of(github).repository(OWNER, NAME);

    @Test
    void dependabotAlerts_shouldStreamTheAlerts_whenTheyExist() throws IOException {
        final GitHubDependabotAlert listed = SecurityFixtures.dependabotAlert();
        when(github
                        .dependabot()
                        .alerts()
                        .listAlertsForRepo(eq(OWNER), eq(NAME), any(GitHubListAlertsForRepoFilter.class))
                        .stream())
                .thenReturn(Stream.of(listed));

        final List<DependabotAlert> alerts = sut.dependabotAlerts().toList();

        assertThat(alerts)
                .singleElement()
                .satisfies(alert -> assertSoftly(softly -> {
                    softly.assertThat(alert.response()).isSameAs(listed);
                    softly.assertThat(alert.repository()).isSameAs(sut);
                }));
    }

    @Test
    void dependabotAlerts_shouldThrowNullPointerException_whenFilterIsNull() {
        final Throwable thrown = catchThrowable(() -> sut.dependabotAlerts(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("filter");
    }

    @Test
    void dependabotAlert_shouldReturnTheAlert_whenGitHubHasIt() throws IOException {
        final GitHubDependabotAlertsApi api = github.dependabot().alerts();
        final GitHubDependabotAlert loaded = SecurityFixtures.dependabotAlert();
        doReturn(Optional.of(loaded)).when(api).getAlert(OWNER, NAME, SecurityFixtures.DEPENDABOT_NUMBER);

        final Optional<DependabotAlert> found = sut.dependabotAlert(SecurityFixtures.DEPENDABOT_NUMBER);

        assertSoftly(softly -> {
            softly.assertThat(found).isPresent();
            softly.assertThat(found.orElseThrow().response()).isSameAs(loaded);
            softly.assertThat(found.orElseThrow().repository()).isSameAs(sut);
        });
    }

    @Test
    void dependabotAlert_shouldBeEmpty_whenGitHubDoesNotHaveIt() throws IOException {
        final GitHubDependabotAlertsApi api = github.dependabot().alerts();
        doReturn(Optional.empty()).when(api).getAlert(OWNER, NAME, 1);

        final Optional<DependabotAlert> found = sut.dependabotAlert(1);

        assertThat(found).isEmpty();
    }

    @Test
    void secretScanningAlerts_shouldLoadEachListedAlert_whenTheyExist() throws IOException {
        final GitHubSecretScanningAlert listed = mock(GitHubSecretScanningAlert.class);
        when(listed.number()).thenReturn(SecurityFixtures.SECRET_NUMBER);
        final GitHubSecretScanningAlertWithMetadata loaded = SecurityFixtures.secretAlert();
        when(github
                        .secretScanning()
                        .alerts()
                        .listAlertsForRepo(eq(OWNER), eq(NAME), any(GitHubListSecretScanningAlertsFilter.class))
                        .stream())
                .thenReturn(Stream.of(listed));
        final GitHubSecretScanningAlertsApi api = github.secretScanning().alerts();
        doReturn(Optional.of(loaded)).when(api).getAlert(OWNER, NAME, SecurityFixtures.SECRET_NUMBER);

        final List<SecretScanningAlert> alerts = sut.secretScanningAlerts().toList();

        assertThat(alerts)
                .singleElement()
                .satisfies(alert -> assertThat(alert.response()).isSameAs(loaded));
    }

    @Test
    void secretScanningAlerts_shouldSkipTheItem_whenAListedAlertIsGone() throws IOException {
        final GitHubSecretScanningAlert listed = mock(GitHubSecretScanningAlert.class);
        when(listed.number()).thenReturn(SecurityFixtures.SECRET_NUMBER);
        when(github
                        .secretScanning()
                        .alerts()
                        .listAlertsForRepo(eq(OWNER), eq(NAME), any(GitHubListSecretScanningAlertsFilter.class))
                        .stream())
                .thenReturn(Stream.of(listed));
        final GitHubSecretScanningAlertsApi api = github.secretScanning().alerts();
        doReturn(Optional.empty()).when(api).getAlert(OWNER, NAME, SecurityFixtures.SECRET_NUMBER);

        final long count = sut.secretScanningAlerts().count();

        assertThat(count).isZero();
    }

    @Test
    void secretScanningAlerts_shouldThrowNullPointerException_whenFilterIsNull() {
        final Throwable thrown = catchThrowable(() -> sut.secretScanningAlerts(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("filter");
    }

    @Test
    void secretScanningAlert_shouldReturnTheAlert_whenGitHubHasIt() throws IOException {
        final GitHubSecretScanningAlertsApi api = github.secretScanning().alerts();
        final GitHubSecretScanningAlertWithMetadata loaded = SecurityFixtures.secretAlert();
        doReturn(Optional.of(loaded)).when(api).getAlert(OWNER, NAME, SecurityFixtures.SECRET_NUMBER);

        final Optional<SecretScanningAlert> found = sut.secretScanningAlert(SecurityFixtures.SECRET_NUMBER);

        assertSoftly(softly -> {
            softly.assertThat(found).isPresent();
            softly.assertThat(found.orElseThrow().response()).isSameAs(loaded);
            softly.assertThat(found.orElseThrow().repository()).isSameAs(sut);
        });
    }

    @Test
    void secretScanningAlert_shouldBeEmpty_whenGitHubDoesNotHaveIt() throws IOException {
        final GitHubSecretScanningAlertsApi api = github.secretScanning().alerts();
        doReturn(Optional.empty()).when(api).getAlert(OWNER, NAME, 1);

        final Optional<SecretScanningAlert> found = sut.secretScanningAlert(1);

        assertThat(found).isEmpty();
    }

    @Test
    void codeScanningAlerts_shouldLoadEachListedAlert_whenTheyExist() throws IOException {
        final GitHubCodeScanningAlertItems listed = mock(GitHubCodeScanningAlertItems.class);
        when(listed.number()).thenReturn(SecurityFixtures.CODE_NUMBER);
        final GitHubCodeScanningAlert loaded = SecurityFixtures.codeAlert();
        when(github.codeScanning().codeScanning().listAlertsForRepo(OWNER, NAME).stream())
                .thenReturn(Stream.of(listed));
        final GitHubCodeScanningCodeScanningApi api = github.codeScanning().codeScanning();
        doReturn(Optional.of(loaded)).when(api).getAlert(OWNER, NAME, SecurityFixtures.CODE_NUMBER);

        final List<CodeScanningAlert> alerts = sut.codeScanningAlerts().toList();

        assertThat(alerts)
                .singleElement()
                .satisfies(alert -> assertThat(alert.response()).isSameAs(loaded));
    }

    @Test
    void codeScanningAlerts_shouldSkipTheItem_whenAListedAlertIsGone() throws IOException {
        final GitHubCodeScanningAlertItems listed = mock(GitHubCodeScanningAlertItems.class);
        when(listed.number()).thenReturn(SecurityFixtures.CODE_NUMBER);
        when(github.codeScanning().codeScanning().listAlertsForRepo(OWNER, NAME).stream())
                .thenReturn(Stream.of(listed));
        final GitHubCodeScanningCodeScanningApi api = github.codeScanning().codeScanning();
        doReturn(Optional.empty()).when(api).getAlert(OWNER, NAME, SecurityFixtures.CODE_NUMBER);

        final long count = sut.codeScanningAlerts().count();

        assertThat(count).isZero();
    }

    @Test
    void codeScanningAlert_shouldReturnTheAlert_whenGitHubHasIt() throws IOException {
        final GitHubCodeScanningCodeScanningApi api = github.codeScanning().codeScanning();
        final GitHubCodeScanningAlert loaded = SecurityFixtures.codeAlert();
        doReturn(Optional.of(loaded)).when(api).getAlert(OWNER, NAME, SecurityFixtures.CODE_NUMBER);

        final Optional<CodeScanningAlert> found = sut.codeScanningAlert(SecurityFixtures.CODE_NUMBER);

        assertSoftly(softly -> {
            softly.assertThat(found).isPresent();
            softly.assertThat(found.orElseThrow().response()).isSameAs(loaded);
            softly.assertThat(found.orElseThrow().repository()).isSameAs(sut);
        });
    }

    @Test
    void codeScanningAlert_shouldBeEmpty_whenGitHubDoesNotHaveIt() throws IOException {
        final GitHubCodeScanningCodeScanningApi api = github.codeScanning().codeScanning();
        doReturn(Optional.empty()).when(api).getAlert(OWNER, NAME, 1);

        final Optional<CodeScanningAlert> found = sut.codeScanningAlert(1);

        assertThat(found).isEmpty();
    }

    @Test
    void security_shouldReturnTheSwitchesWithoutRequest_whenCalled() {
        final RepositorySecurity security = sut.security();

        assertThat(security).isNotNull();
        verifyNoInteractions(github);
    }
}
