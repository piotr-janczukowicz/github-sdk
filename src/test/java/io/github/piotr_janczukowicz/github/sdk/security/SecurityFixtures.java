package io.github.piotr_janczukowicz.github.sdk.security;

import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;

import io.github.piotr_janczukowicz.github.api.codescanning.GitHubCodeScanningAlert;
import io.github.piotr_janczukowicz.github.api.codescanning.GitHubCodeScanningAlertRule;
import io.github.piotr_janczukowicz.github.api.codescanning.GitHubCodeScanningAlertState;
import io.github.piotr_janczukowicz.github.api.dependabot.GitHubDependabotAlert;
import io.github.piotr_janczukowicz.github.api.dependabot.GitHubDependabotAlertDependency;
import io.github.piotr_janczukowicz.github.api.dependabot.GitHubDependabotAlertPackage;
import io.github.piotr_janczukowicz.github.api.dependabot.GitHubDependabotAlertSecurityAdvisory;
import io.github.piotr_janczukowicz.github.api.dependabot.GitHubDependabotAlertSeverity;
import io.github.piotr_janczukowicz.github.api.dependabot.GitHubDependabotAlertState;
import io.github.piotr_janczukowicz.github.api.secretscanning.GitHubSecretScanningAlertResolutionResponse;
import io.github.piotr_janczukowicz.github.api.secretscanning.GitHubSecretScanningAlertState;
import io.github.piotr_janczukowicz.github.api.secretscanning.GitHubSecretScanningAlertWithMetadata;

final class SecurityFixtures {

    private SecurityFixtures() {
        throw new UnsupportedOperationException("Utility class");
    }

    static final int DEPENDABOT_NUMBER = 7;

    static final int SECRET_NUMBER = 5;

    static final int CODE_NUMBER = 3;

    private static final String HTML = "https://github.com/octocat/hello-world/security/";

    static GitHubDependabotAlert dependabotAlert() {
        return dependabotAlertWith(GitHubDependabotAlertState.OPEN);
    }

    static GitHubDependabotAlert dependabotAlertWith(final GitHubDependabotAlertState state) {
        final GitHubDependabotAlertPackage dependencyPackage = mock(GitHubDependabotAlertPackage.class);
        lenient().when(dependencyPackage.name()).thenReturn("lodash");
        final GitHubDependabotAlertDependency dependency = mock(GitHubDependabotAlertDependency.class);
        lenient().when(dependency.packageValue()).thenReturn(dependencyPackage);
        final GitHubDependabotAlertSecurityAdvisory advisory = mock(GitHubDependabotAlertSecurityAdvisory.class);
        lenient().when(advisory.severity()).thenReturn(GitHubDependabotAlertSeverity.HIGH);
        lenient().when(advisory.summary()).thenReturn("Prototype pollution");
        final GitHubDependabotAlert alert = mock(GitHubDependabotAlert.class);
        lenient().when(alert.number()).thenReturn(DEPENDABOT_NUMBER);
        lenient().when(alert.state()).thenReturn(state);
        lenient().when(alert.dependency()).thenReturn(dependency);
        lenient().when(alert.securityAdvisory()).thenReturn(advisory);
        lenient().when(alert.htmlUrl()).thenReturn(HTML + "dependabot/7");
        return alert;
    }

    static GitHubDependabotAlert dependabotAlertWithoutPackage() {
        final GitHubDependabotAlertDependency dependency = mock(GitHubDependabotAlertDependency.class);
        lenient().when(dependency.packageValue()).thenReturn(null);
        final GitHubDependabotAlert alert = mock(GitHubDependabotAlert.class);
        lenient().when(alert.number()).thenReturn(DEPENDABOT_NUMBER);
        lenient().when(alert.dependency()).thenReturn(dependency);
        return alert;
    }

    static GitHubSecretScanningAlertWithMetadata secretAlert() {
        return secretAlertWith(GitHubSecretScanningAlertState.OPEN, null, true);
    }

    static GitHubSecretScanningAlertWithMetadata secretAlertWith(
            final GitHubSecretScanningAlertState state,
            final GitHubSecretScanningAlertResolutionResponse resolution,
            final Boolean isLeaked) {
        final GitHubSecretScanningAlertWithMetadata alert = mock(GitHubSecretScanningAlertWithMetadata.class);
        lenient().when(alert.number()).thenReturn(SECRET_NUMBER);
        lenient().when(alert.state()).thenReturn(state);
        lenient().when(alert.resolution()).thenReturn(resolution);
        lenient().when(alert.secretType()).thenReturn("github_personal_access_token");
        lenient().when(alert.publiclyLeaked()).thenReturn(isLeaked);
        lenient().when(alert.htmlUrl()).thenReturn(HTML + "secret-scanning/5");
        return alert;
    }

    static GitHubCodeScanningAlert codeAlert() {
        return codeAlertWith(GitHubCodeScanningAlertState.OPEN);
    }

    static GitHubCodeScanningAlert codeAlertWith(final GitHubCodeScanningAlertState state) {
        final GitHubCodeScanningAlertRule rule = mock(GitHubCodeScanningAlertRule.class);
        lenient().when(rule.id()).thenReturn("java/sql-injection");
        lenient().when(rule.name()).thenReturn("SQL injection");
        final GitHubCodeScanningAlert alert = mock(GitHubCodeScanningAlert.class);
        lenient().when(alert.number()).thenReturn(CODE_NUMBER);
        lenient().when(alert.state()).thenReturn(state);
        lenient().when(alert.rule()).thenReturn(rule);
        lenient().when(alert.htmlUrl()).thenReturn(HTML + "code-scanning/3");
        return alert;
    }
}
