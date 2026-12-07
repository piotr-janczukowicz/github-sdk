package io.github.piotr_janczukowicz.github.sdk;

import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.delete;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.get;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.patch;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.post;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.put;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireTarget.REPO;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireTarget.repository;
import static org.assertj.core.api.Assertions.assertThatCode;

import io.github.piotr_janczukowicz.github.api.actions.GitHubListWorkflowRunsForRepoFilter;
import io.github.piotr_janczukowicz.github.api.activity.GitHubListRepoNotificationsForAuthenticatedUserFilter;
import io.github.piotr_janczukowicz.github.api.checks.GitHubCreateCheckRunPayloadBuilder;
import io.github.piotr_janczukowicz.github.api.checks.GitHubSetCheckSuitePreferencesPayloadBuilder;
import io.github.piotr_janczukowicz.github.api.common.GitHubRepositoryRuleEnforcement;
import io.github.piotr_janczukowicz.github.api.dependabot.GitHubListDependabotAlertsForRepoFilter;
import io.github.piotr_janczukowicz.github.api.deployments.GitHubCreateDeploymentPayloadBuilder;
import io.github.piotr_janczukowicz.github.api.deployments.GitHubCreateOrUpdateEnvironmentPayloadBuilder;
import io.github.piotr_janczukowicz.github.api.deployments.GitHubListDeploymentsFilter;
import io.github.piotr_janczukowicz.github.api.pages.GitHubCreatePagesSitePayloadBuilder;
import io.github.piotr_janczukowicz.github.api.pages.GitHubPagesBuildType;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubListActivitiesFilter;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubRepositoryRulesetPayloadTarget;
import io.github.piotr_janczukowicz.github.api.secretscanning.GitHubListSecretScanningAlertsFilter;
import io.github.piotr_janczukowicz.github.sdk.wire.WireCall;
import io.github.piotr_janczukowicz.github.sdk.wire.WireSweep;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@IntegrationTest
class RepositoryExtrasWireTest {

    private static final String SHA = "a".repeat(40);

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                post(
                        "Repository.createCheckRun(name, headSha)",
                        REPO + "/check-runs",
                        sdk -> repository(sdk).createCheckRun("build", "abc123")),
                post(
                        "Repository.createCheckRun(payload)",
                        REPO + "/check-runs",
                        sdk -> repository(sdk)
                                .createCheckRun(GitHubCreateCheckRunPayloadBuilder.builder()
                                        .name("build")
                                        .headSha("abc123")
                                        .build())),
                get(
                        "Repository.checkRun(id)",
                        REPO + "/check-runs/5",
                        sdk -> repository(sdk).checkRun(5L)),
                post(
                        "Repository.createCheckSuite(headSha)",
                        REPO + "/check-suites",
                        sdk -> repository(sdk).createCheckSuite("abc123")),
                patch(
                        "Repository.updateCheckSuitePreferences(payload)",
                        REPO + "/check-suites/preferences",
                        sdk -> repository(sdk)
                                .updateCheckSuitePreferences(GitHubSetCheckSuitePreferencesPayloadBuilder.builder()
                                        .build())),
                get(
                        "Repository.checkSuite(id)",
                        REPO + "/check-suites/21",
                        sdk -> repository(sdk).checkSuite(21L)),
                get(
                        "Repository.workflows()",
                        REPO + "/actions/workflows",
                        sdk -> repository(sdk).workflows().toList()),
                get(
                        "Repository.workflow(idOrFileName)",
                        REPO + "/actions/workflows/ci.yml",
                        sdk -> repository(sdk).workflow("ci.yml")),
                get(
                        "Repository.workflowRuns()",
                        REPO + "/actions/runs",
                        sdk -> repository(sdk).workflowRuns().toList()),
                get(
                        "Repository.workflowRuns(filter)",
                        REPO + "/actions/runs",
                        sdk -> repository(sdk)
                                .workflowRuns(GitHubListWorkflowRunsForRepoFilter.empty())
                                .toList()),
                get(
                        "Repository.workflowRun(id)",
                        REPO + "/actions/runs/8",
                        sdk -> repository(sdk).workflowRun(8L)),
                get(
                        "Repository.artifacts()",
                        REPO + "/actions/artifacts",
                        sdk -> repository(sdk).artifacts().toList()),
                get(
                        "Repository.artifact(id)",
                        REPO + "/actions/artifacts/3",
                        sdk -> repository(sdk).artifact(3L)),
                get(
                        "Repository.variables()",
                        REPO + "/actions/variables",
                        sdk -> repository(sdk).variables().toList()),
                get(
                        "Repository.variable(name)",
                        REPO + "/actions/variables/STAGE",
                        sdk -> repository(sdk).variable("STAGE")),
                post(
                        "Repository.createVariable(name, value)",
                        REPO + "/actions/variables",
                        sdk -> repository(sdk).createVariable("STAGE", "prod")),
                get(
                        "Repository.secrets()",
                        REPO + "/actions/secrets",
                        sdk -> repository(sdk).secrets().toList()),
                delete(
                        "Repository.deleteSecret(name)",
                        REPO + "/actions/secrets/TOKEN",
                        sdk -> repository(sdk).deleteSecret("TOKEN")),
                get(
                        "Repository.commitComments()",
                        REPO + "/comments",
                        sdk -> repository(sdk).commitComments().toList()),
                get(
                        "Repository.commitComment(id)",
                        REPO + "/comments/11",
                        sdk -> repository(sdk).commitComment(11L)),
                get(
                        "Repository.autolinks()",
                        REPO + "/autolinks",
                        sdk -> repository(sdk).autolinks().toList()),
                get(
                        "Repository.autolink(id)",
                        REPO + "/autolinks/31",
                        sdk -> repository(sdk).autolink(31L)),
                post(
                        "Repository.addAutolink(keyPrefix, urlTemplate)",
                        REPO + "/autolinks",
                        sdk -> repository(sdk).addAutolink("TICKET-", "https://example.com/<num>")),
                get(
                        "Repository.rulesets()",
                        REPO + "/rulesets",
                        sdk -> repository(sdk).rulesets().toList()),
                get(
                        "Repository.ruleset(id)",
                        REPO + "/rulesets/41",
                        sdk -> repository(sdk).ruleset(41L)),
                post(
                        "Repository.newRuleset(name, target, enforcement).create()",
                        REPO + "/rulesets",
                        sdk -> repository(sdk)
                                .newRuleset(
                                        "protect",
                                        GitHubRepositoryRulesetPayloadTarget.BRANCH,
                                        GitHubRepositoryRuleEnforcement.ACTIVE)
                                .includeRefs("~DEFAULT_BRANCH")
                                .send()),
                get(
                        "Repository.ruleSuites()",
                        REPO + "/rulesets/rule-suites",
                        sdk -> repository(sdk).ruleSuites().toList()),
                get(
                        "Repository.ruleSuite(id)",
                        REPO + "/rulesets/rule-suites/3",
                        sdk -> repository(sdk).ruleSuite(3L)),
                get(
                        "Repository.events()",
                        REPO + "/events",
                        sdk -> repository(sdk).events().toList()),
                get(
                        "Repository.networkEvents()",
                        "/networks/octocat/hello-world/events",
                        sdk -> repository(sdk).networkEvents().toList()),
                get(
                        "Repository.license()",
                        REPO + "/license",
                        sdk -> repository(sdk).license()),
                get(
                        "Repository.readme()",
                        REPO + "/readme",
                        sdk -> repository(sdk).readme()),
                get(
                        "Repository.readme(directory)",
                        REPO + "/readme/docs",
                        sdk -> repository(sdk).readme("docs")),
                get(
                        "Repository.teams()",
                        REPO + "/teams",
                        sdk -> repository(sdk).teams().toList()),
                get(
                        "Repository.activities()",
                        REPO + "/activity",
                        sdk -> repository(sdk).activities().toList()),
                get(
                        "Repository.activities(filter)",
                        REPO + "/activity",
                        sdk -> repository(sdk)
                                .activities(GitHubListActivitiesFilter.empty())
                                .toList()),
                get(
                        "Repository.codeownersErrors()",
                        REPO + "/codeowners/errors",
                        sdk -> repository(sdk).codeownersErrors()),
                get(
                        "Repository.compare(base, head)",
                        REPO + "/compare/main...feature",
                        sdk -> repository(sdk).compare("main", "feature")),
                get(
                        "Repository.refs(prefix)",
                        REPO + "/git/matching-refs/heads/f",
                        sdk -> repository(sdk).refs("heads/f").toList()),
                get(
                        "Repository.ref(ref)",
                        REPO + "/git/ref/heads/main",
                        sdk -> repository(sdk).ref("heads/main")),
                post(
                        "Repository.createRef(ref, sha)",
                        REPO + "/git/refs",
                        sdk -> repository(sdk).createRef("refs/heads/topic", SHA)),
                post(
                        "Repository.createBranch(branch, sha)",
                        REPO + "/git/refs",
                        sdk -> repository(sdk).createBranch("topic", SHA)),
                post(
                        "Repository.createTagObject(tag, message, commitSha)",
                        REPO + "/git/tags",
                        sdk -> repository(sdk).createTagObject("v1", "Release", SHA)),
                post(
                        "Repository.createAnnotatedTag(tag, message, commitSha)",
                        REPO + "/git/tags",
                        sdk -> repository(sdk).createAnnotatedTag("v1", "Release", SHA)),
                get(
                        "Repository.tagObject(sha)",
                        REPO + "/git/tags/" + SHA,
                        sdk -> repository(sdk).tagObject(SHA)),
                get(
                        "Repository.tree(sha)",
                        REPO + "/git/trees/" + SHA,
                        sdk -> repository(sdk).tree(SHA)),
                get(
                        "Repository.tree(sha, isRecursive)",
                        REPO + "/git/trees/" + SHA,
                        sdk -> repository(sdk).tree(SHA, true)),
                get(
                        "Repository.blob(sha)",
                        REPO + "/git/blobs/" + SHA,
                        sdk -> repository(sdk).blob(SHA)),
                get(
                        "Repository.newCommit(branch, message).send()",
                        REPO + "/git/ref/heads/main",
                        sdk -> repository(sdk)
                                .newCommit("main", "Add")
                                .writeFile("a.txt", "text")
                                .send()),
                get(
                        "Repository.notifications()",
                        REPO + "/notifications",
                        sdk -> repository(sdk).notifications().toList()),
                get(
                        "Repository.notifications(filter)",
                        REPO + "/notifications",
                        sdk -> repository(sdk)
                                .notifications(GitHubListRepoNotificationsForAuthenticatedUserFilter.empty())
                                .toList()),
                put(
                        "Repository.markNotificationsRead()",
                        REPO + "/notifications",
                        sdk -> repository(sdk).markNotificationsRead()),
                get(
                        "Repository.deployKeys()",
                        REPO + "/keys",
                        sdk -> repository(sdk).deployKeys().toList()),
                get(
                        "Repository.deployKey(id)",
                        REPO + "/keys/6",
                        sdk -> repository(sdk).deployKey(6L)),
                post(
                        "Repository.addDeployKey(title, key)",
                        REPO + "/keys",
                        sdk -> repository(sdk).addDeployKey("ci", "ssh-ed25519 AAAA")),
                post(
                        "Repository.addDeployKey(title, key, isReadOnly)",
                        REPO + "/keys",
                        sdk -> repository(sdk).addDeployKey("ci", "ssh-ed25519 AAAA", false)),
                get(
                        "Repository.deployments()",
                        REPO + "/deployments",
                        sdk -> repository(sdk).deployments().toList()),
                get(
                        "Repository.deployments(filter)",
                        REPO + "/deployments",
                        sdk -> repository(sdk)
                                .deployments(GitHubListDeploymentsFilter.empty())
                                .toList()),
                get(
                        "Repository.deployment(id)",
                        REPO + "/deployments/7",
                        sdk -> repository(sdk).deployment(7L)),
                post(
                        "Repository.createDeployment(ref, environment)",
                        REPO + "/deployments",
                        sdk -> repository(sdk).createDeployment("main", "production")),
                post(
                        "Repository.createDeployment(payload)",
                        REPO + "/deployments",
                        sdk -> repository(sdk)
                                .createDeployment(GitHubCreateDeploymentPayloadBuilder.builder()
                                        .ref("main")
                                        .build())),
                get(
                        "Repository.environments()",
                        REPO + "/environments",
                        sdk -> repository(sdk).environments().toList()),
                get(
                        "Repository.environment(name)",
                        REPO + "/environments/production",
                        sdk -> repository(sdk).environment("production")),
                put(
                        "Repository.saveEnvironment(name)",
                        REPO + "/environments/production",
                        sdk -> repository(sdk).saveEnvironment("production")),
                put(
                        "Repository.saveEnvironment(name, payload)",
                        REPO + "/environments/production",
                        sdk -> repository(sdk)
                                .saveEnvironment(
                                        "production",
                                        GitHubCreateOrUpdateEnvironmentPayloadBuilder.builder()
                                                .build())),
                get(
                        "Repository.pages()",
                        REPO + "/pages",
                        sdk -> repository(sdk).pages()),
                post(
                        "Repository.enablePages(branch)",
                        REPO + "/pages",
                        sdk -> repository(sdk).enablePages("main")),
                post(
                        "Repository.enablePages(payload)",
                        REPO + "/pages",
                        sdk -> repository(sdk)
                                .enablePages(GitHubCreatePagesSitePayloadBuilder.builder()
                                        .buildType(GitHubPagesBuildType.WORKFLOW)
                                        .build())),
                get(
                        "Repository.dependabotAlerts()",
                        REPO + "/dependabot/alerts",
                        sdk -> repository(sdk).dependabotAlerts().toList()),
                get(
                        "Repository.dependabotAlerts(filter)",
                        REPO + "/dependabot/alerts",
                        sdk -> repository(sdk)
                                .dependabotAlerts(GitHubListDependabotAlertsForRepoFilter.empty())
                                .toList()),
                get(
                        "Repository.dependabotAlert(number)",
                        REPO + "/dependabot/alerts/7",
                        sdk -> repository(sdk).dependabotAlert(7)),
                get(
                        "Repository.secretScanningAlerts()",
                        REPO + "/secret-scanning/alerts",
                        sdk -> repository(sdk).secretScanningAlerts().toList()),
                get(
                        "Repository.secretScanningAlerts(filter)",
                        REPO + "/secret-scanning/alerts",
                        sdk -> repository(sdk)
                                .secretScanningAlerts(GitHubListSecretScanningAlertsFilter.empty())
                                .toList()),
                get(
                        "Repository.secretScanningAlert(number)",
                        REPO + "/secret-scanning/alerts/5",
                        sdk -> repository(sdk).secretScanningAlert(5)),
                get(
                        "Repository.codeScanningAlerts()",
                        REPO + "/code-scanning/alerts",
                        sdk -> repository(sdk).codeScanningAlerts().toList()),
                get(
                        "Repository.codeScanningAlert(number)",
                        REPO + "/code-scanning/alerts/3",
                        sdk -> repository(sdk).codeScanningAlert(3)),
                get(
                        "Repository.oidcSubjectClaim()",
                        REPO + "/actions/oidc/customization/sub",
                        sdk -> repository(sdk).oidcSubjectClaim()),
                put(
                        "Repository.updateOidcSubjectClaim(isDefaultUsed, includeClaimKeys, isImmutableSubjectUsed)",
                        REPO + "/actions/oidc/customization/sub",
                        sdk -> repository(sdk).updateOidcSubjectClaim(false, List.of("repo"), null)),
                get(
                        "Repository.communityProfile()",
                        REPO + "/community/profile",
                        sdk -> repository(sdk).communityProfile()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) {
        assertThatCode(() -> WireSweep.run(HTTP, call)).doesNotThrowAnyException();
    }
}
