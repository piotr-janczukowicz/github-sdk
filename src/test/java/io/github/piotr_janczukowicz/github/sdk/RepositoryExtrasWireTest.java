package io.github.piotr_janczukowicz.github.sdk;

import static io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall.REPO;
import static io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall.call;
import static io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall.repository;
import static io.github.piotr_janczukowicz.http.HttpMethod.DELETE;
import static io.github.piotr_janczukowicz.http.HttpMethod.GET;
import static io.github.piotr_janczukowicz.http.HttpMethod.PATCH;
import static io.github.piotr_janczukowicz.http.HttpMethod.POST;
import static io.github.piotr_janczukowicz.http.HttpMethod.PUT;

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
import io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall;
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
                call(
                        "Repository.createCheckRun(name, headSha)",
                        POST,
                        REPO + "/check-runs",
                        sdk -> repository(sdk).createCheckRun("build", "abc123")),
                call(
                        "Repository.createCheckRun(payload)",
                        POST,
                        REPO + "/check-runs",
                        sdk -> repository(sdk)
                                .createCheckRun(GitHubCreateCheckRunPayloadBuilder.builder()
                                        .name("build")
                                        .headSha("abc123")
                                        .build())),
                call(
                        "Repository.checkRun(id)",
                        GET,
                        REPO + "/check-runs/5",
                        sdk -> repository(sdk).checkRun(5L)),
                call(
                        "Repository.createCheckSuite(headSha)",
                        POST,
                        REPO + "/check-suites",
                        sdk -> repository(sdk).createCheckSuite("abc123")),
                call(
                        "Repository.updateCheckSuitePreferences(payload)",
                        PATCH,
                        REPO + "/check-suites/preferences",
                        sdk -> repository(sdk)
                                .updateCheckSuitePreferences(GitHubSetCheckSuitePreferencesPayloadBuilder.builder()
                                        .build())),
                call(
                        "Repository.checkSuite(id)",
                        GET,
                        REPO + "/check-suites/21",
                        sdk -> repository(sdk).checkSuite(21L)),
                call(
                        "Repository.workflows()",
                        GET,
                        REPO + "/actions/workflows",
                        sdk -> repository(sdk).workflows().toList()),
                call(
                        "Repository.workflow(idOrFileName)",
                        GET,
                        REPO + "/actions/workflows/ci.yml",
                        sdk -> repository(sdk).workflow("ci.yml")),
                call(
                        "Repository.workflowRuns()",
                        GET,
                        REPO + "/actions/runs",
                        sdk -> repository(sdk).workflowRuns().toList()),
                call(
                        "Repository.workflowRuns(filter)",
                        GET,
                        REPO + "/actions/runs",
                        sdk -> repository(sdk)
                                .workflowRuns(GitHubListWorkflowRunsForRepoFilter.empty())
                                .toList()),
                call(
                        "Repository.workflowRun(id)",
                        GET,
                        REPO + "/actions/runs/8",
                        sdk -> repository(sdk).workflowRun(8L)),
                call(
                        "Repository.artifacts()",
                        GET,
                        REPO + "/actions/artifacts",
                        sdk -> repository(sdk).artifacts().toList()),
                call(
                        "Repository.artifact(id)",
                        GET,
                        REPO + "/actions/artifacts/3",
                        sdk -> repository(sdk).artifact(3L)),
                call(
                        "Repository.variables()",
                        GET,
                        REPO + "/actions/variables",
                        sdk -> repository(sdk).variables().toList()),
                call(
                        "Repository.variable(name)",
                        GET,
                        REPO + "/actions/variables/STAGE",
                        sdk -> repository(sdk).variable("STAGE")),
                call(
                        "Repository.createVariable(name, value)",
                        POST,
                        REPO + "/actions/variables",
                        sdk -> repository(sdk).createVariable("STAGE", "prod")),
                call(
                        "Repository.secrets()",
                        GET,
                        REPO + "/actions/secrets",
                        sdk -> repository(sdk).secrets().toList()),
                call(
                        "Repository.deleteSecret(name)",
                        DELETE,
                        REPO + "/actions/secrets/TOKEN",
                        sdk -> repository(sdk).deleteSecret("TOKEN")),
                call(
                        "Repository.commitComments()",
                        GET,
                        REPO + "/comments",
                        sdk -> repository(sdk).commitComments().toList()),
                call(
                        "Repository.commitComment(id)",
                        GET,
                        REPO + "/comments/11",
                        sdk -> repository(sdk).commitComment(11L)),
                call(
                        "Repository.autolinks()",
                        GET,
                        REPO + "/autolinks",
                        sdk -> repository(sdk).autolinks().toList()),
                call(
                        "Repository.autolink(id)",
                        GET,
                        REPO + "/autolinks/31",
                        sdk -> repository(sdk).autolink(31L)),
                call(
                        "Repository.addAutolink(keyPrefix, urlTemplate)",
                        POST,
                        REPO + "/autolinks",
                        sdk -> repository(sdk).addAutolink("TICKET-", "https://example.com/<num>")),
                call(
                        "Repository.rulesets()",
                        GET,
                        REPO + "/rulesets",
                        sdk -> repository(sdk).rulesets().toList()),
                call(
                        "Repository.ruleset(id)",
                        GET,
                        REPO + "/rulesets/41",
                        sdk -> repository(sdk).ruleset(41L)),
                call(
                        "Repository.newRuleset(name, target, enforcement).create()",
                        POST,
                        REPO + "/rulesets",
                        sdk -> repository(sdk)
                                .newRuleset(
                                        "protect",
                                        GitHubRepositoryRulesetPayloadTarget.BRANCH,
                                        GitHubRepositoryRuleEnforcement.ACTIVE)
                                .includeRefs("~DEFAULT_BRANCH")
                                .send()),
                call(
                        "Repository.ruleSuites()",
                        GET,
                        REPO + "/rulesets/rule-suites",
                        sdk -> repository(sdk).ruleSuites().toList()),
                call(
                        "Repository.ruleSuite(id)",
                        GET,
                        REPO + "/rulesets/rule-suites/3",
                        sdk -> repository(sdk).ruleSuite(3L)),
                call(
                        "Repository.events()",
                        GET,
                        REPO + "/events",
                        sdk -> repository(sdk).events().toList()),
                call(
                        "Repository.networkEvents()",
                        GET,
                        "/networks/octocat/hello-world/events",
                        sdk -> repository(sdk).networkEvents().toList()),
                call(
                        "Repository.license()",
                        GET,
                        REPO + "/license",
                        sdk -> repository(sdk).license()),
                call(
                        "Repository.readme()",
                        GET,
                        REPO + "/readme",
                        sdk -> repository(sdk).readme()),
                call(
                        "Repository.readme(directory)",
                        GET,
                        REPO + "/readme/docs",
                        sdk -> repository(sdk).readme("docs")),
                call(
                        "Repository.teams()",
                        GET,
                        REPO + "/teams",
                        sdk -> repository(sdk).teams().toList()),
                call(
                        "Repository.activities()",
                        GET,
                        REPO + "/activity",
                        sdk -> repository(sdk).activities().toList()),
                call(
                        "Repository.activities(filter)",
                        GET,
                        REPO + "/activity",
                        sdk -> repository(sdk)
                                .activities(GitHubListActivitiesFilter.empty())
                                .toList()),
                call(
                        "Repository.codeownersErrors()",
                        GET,
                        REPO + "/codeowners/errors",
                        sdk -> repository(sdk).codeownersErrors()),
                call(
                        "Repository.compare(base, head)",
                        GET,
                        REPO + "/compare/main...feature",
                        sdk -> repository(sdk).compare("main", "feature")),
                call(
                        "Repository.refs(prefix)",
                        GET,
                        REPO + "/git/matching-refs/heads/f",
                        sdk -> repository(sdk).refs("heads/f").toList()),
                call(
                        "Repository.ref(ref)",
                        GET,
                        REPO + "/git/ref/heads/main",
                        sdk -> repository(sdk).ref("heads/main")),
                call(
                        "Repository.createRef(ref, sha)",
                        POST,
                        REPO + "/git/refs",
                        sdk -> repository(sdk).createRef("refs/heads/topic", SHA)),
                call(
                        "Repository.createBranch(branch, sha)",
                        POST,
                        REPO + "/git/refs",
                        sdk -> repository(sdk).createBranch("topic", SHA)),
                call(
                        "Repository.createTagObject(tag, message, commitSha)",
                        POST,
                        REPO + "/git/tags",
                        sdk -> repository(sdk).createTagObject("v1", "Release", SHA)),
                call(
                        "Repository.createAnnotatedTag(tag, message, commitSha)",
                        POST,
                        REPO + "/git/tags",
                        sdk -> repository(sdk).createAnnotatedTag("v1", "Release", SHA)),
                call(
                        "Repository.tagObject(sha)",
                        GET,
                        REPO + "/git/tags/" + SHA,
                        sdk -> repository(sdk).tagObject(SHA)),
                call(
                        "Repository.tree(sha)",
                        GET,
                        REPO + "/git/trees/" + SHA,
                        sdk -> repository(sdk).tree(SHA)),
                call(
                        "Repository.tree(sha, isRecursive)",
                        GET,
                        REPO + "/git/trees/" + SHA,
                        sdk -> repository(sdk).tree(SHA, true)),
                call(
                        "Repository.blob(sha)",
                        GET,
                        REPO + "/git/blobs/" + SHA,
                        sdk -> repository(sdk).blob(SHA)),
                call(
                        "Repository.newCommit(branch, message).send()",
                        GET,
                        REPO + "/git/ref/heads/main",
                        sdk -> repository(sdk)
                                .newCommit("main", "Add")
                                .writeFile("a.txt", "text")
                                .send()),
                call(
                        "Repository.notifications()",
                        GET,
                        REPO + "/notifications",
                        sdk -> repository(sdk).notifications().toList()),
                call(
                        "Repository.notifications(filter)",
                        GET,
                        REPO + "/notifications",
                        sdk -> repository(sdk)
                                .notifications(GitHubListRepoNotificationsForAuthenticatedUserFilter.empty())
                                .toList()),
                call(
                        "Repository.markNotificationsRead()",
                        PUT,
                        REPO + "/notifications",
                        sdk -> repository(sdk).markNotificationsRead()),
                call(
                        "Repository.deployKeys()",
                        GET,
                        REPO + "/keys",
                        sdk -> repository(sdk).deployKeys().toList()),
                call(
                        "Repository.deployKey(id)",
                        GET,
                        REPO + "/keys/6",
                        sdk -> repository(sdk).deployKey(6L)),
                call(
                        "Repository.addDeployKey(title, key)",
                        POST,
                        REPO + "/keys",
                        sdk -> repository(sdk).addDeployKey("ci", "ssh-ed25519 AAAA")),
                call(
                        "Repository.addDeployKey(title, key, isReadOnly)",
                        POST,
                        REPO + "/keys",
                        sdk -> repository(sdk).addDeployKey("ci", "ssh-ed25519 AAAA", false)),
                call(
                        "Repository.deployments()",
                        GET,
                        REPO + "/deployments",
                        sdk -> repository(sdk).deployments().toList()),
                call(
                        "Repository.deployments(filter)",
                        GET,
                        REPO + "/deployments",
                        sdk -> repository(sdk)
                                .deployments(GitHubListDeploymentsFilter.empty())
                                .toList()),
                call(
                        "Repository.deployment(id)",
                        GET,
                        REPO + "/deployments/7",
                        sdk -> repository(sdk).deployment(7L)),
                call(
                        "Repository.createDeployment(ref, environment)",
                        POST,
                        REPO + "/deployments",
                        sdk -> repository(sdk).createDeployment("main", "production")),
                call(
                        "Repository.createDeployment(payload)",
                        POST,
                        REPO + "/deployments",
                        sdk -> repository(sdk)
                                .createDeployment(GitHubCreateDeploymentPayloadBuilder.builder()
                                        .ref("main")
                                        .build())),
                call(
                        "Repository.environments()",
                        GET,
                        REPO + "/environments",
                        sdk -> repository(sdk).environments().toList()),
                call(
                        "Repository.environment(name)",
                        GET,
                        REPO + "/environments/production",
                        sdk -> repository(sdk).environment("production")),
                call(
                        "Repository.saveEnvironment(name)",
                        PUT,
                        REPO + "/environments/production",
                        sdk -> repository(sdk).saveEnvironment("production")),
                call(
                        "Repository.saveEnvironment(name, payload)",
                        PUT,
                        REPO + "/environments/production",
                        sdk -> repository(sdk)
                                .saveEnvironment(
                                        "production",
                                        GitHubCreateOrUpdateEnvironmentPayloadBuilder.builder()
                                                .build())),
                call(
                        "Repository.pages()",
                        GET,
                        REPO + "/pages",
                        sdk -> repository(sdk).pages()),
                call(
                        "Repository.enablePages(branch)",
                        POST,
                        REPO + "/pages",
                        sdk -> repository(sdk).enablePages("main")),
                call(
                        "Repository.enablePages(payload)",
                        POST,
                        REPO + "/pages",
                        sdk -> repository(sdk)
                                .enablePages(GitHubCreatePagesSitePayloadBuilder.builder()
                                        .buildType(GitHubPagesBuildType.WORKFLOW)
                                        .build())),
                call(
                        "Repository.dependabotAlerts()",
                        GET,
                        REPO + "/dependabot/alerts",
                        sdk -> repository(sdk).dependabotAlerts().toList()),
                call(
                        "Repository.dependabotAlerts(filter)",
                        GET,
                        REPO + "/dependabot/alerts",
                        sdk -> repository(sdk)
                                .dependabotAlerts(GitHubListDependabotAlertsForRepoFilter.empty())
                                .toList()),
                call(
                        "Repository.dependabotAlert(number)",
                        GET,
                        REPO + "/dependabot/alerts/7",
                        sdk -> repository(sdk).dependabotAlert(7)),
                call(
                        "Repository.secretScanningAlerts()",
                        GET,
                        REPO + "/secret-scanning/alerts",
                        sdk -> repository(sdk).secretScanningAlerts().toList()),
                call(
                        "Repository.secretScanningAlerts(filter)",
                        GET,
                        REPO + "/secret-scanning/alerts",
                        sdk -> repository(sdk)
                                .secretScanningAlerts(GitHubListSecretScanningAlertsFilter.empty())
                                .toList()),
                call(
                        "Repository.secretScanningAlert(number)",
                        GET,
                        REPO + "/secret-scanning/alerts/5",
                        sdk -> repository(sdk).secretScanningAlert(5)),
                call(
                        "Repository.codeScanningAlerts()",
                        GET,
                        REPO + "/code-scanning/alerts",
                        sdk -> repository(sdk).codeScanningAlerts().toList()),
                call(
                        "Repository.codeScanningAlert(number)",
                        GET,
                        REPO + "/code-scanning/alerts/3",
                        sdk -> repository(sdk).codeScanningAlert(3)),
                call(
                        "Repository.oidcSubjectClaim()",
                        GET,
                        REPO + "/actions/oidc/customization/sub",
                        sdk -> repository(sdk).oidcSubjectClaim()),
                call(
                        "Repository.updateOidcSubjectClaim(isDefaultUsed, includeClaimKeys, isImmutableSubjectUsed)",
                        PUT,
                        REPO + "/actions/oidc/customization/sub",
                        sdk -> repository(sdk).updateOidcSubjectClaim(false, List.of("repo"), null)),
                call(
                        "Repository.communityProfile()",
                        GET,
                        REPO + "/community/profile",
                        sdk -> repository(sdk).communityProfile()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheWire_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        call.reach(HTTP);
    }
}
