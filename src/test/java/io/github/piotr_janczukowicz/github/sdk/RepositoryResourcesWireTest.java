package io.github.piotr_janczukowicz.github.sdk;

import static io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall.REPO;
import static io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall.call;
import static io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall.repository;
import static io.github.piotr_janczukowicz.http.HttpMethod.DELETE;
import static io.github.piotr_janczukowicz.http.HttpMethod.GET;
import static io.github.piotr_janczukowicz.http.HttpMethod.PATCH;
import static io.github.piotr_janczukowicz.http.HttpMethod.POST;
import static io.github.piotr_janczukowicz.http.HttpMethod.PUT;

import io.github.piotr_janczukowicz.github.api.checks.GitHubUpdateCheckRunConclusion;
import io.github.piotr_janczukowicz.github.api.checks.GitHubUpdateCheckRunPayloadBuilder;
import io.github.piotr_janczukowicz.github.api.codescanning.GitHubCodeScanningAlertDismissedReason;
import io.github.piotr_janczukowicz.github.api.collaborators.GitHubRepositoryInvitationPermission;
import io.github.piotr_janczukowicz.github.api.common.GitHubRepositoryRuleEnforcement;
import io.github.piotr_janczukowicz.github.api.dependabot.GitHubDependabotAlertDismissedReason;
import io.github.piotr_janczukowicz.github.api.deployments.GitHubCreateDeploymentStatusPayloadBuilder;
import io.github.piotr_janczukowicz.github.api.deployments.GitHubDeploymentStatusState;
import io.github.piotr_janczukowicz.github.api.pages.GitHubUpdatePagesSitePayloadBuilder;
import io.github.piotr_janczukowicz.github.api.secretscanning.GitHubSecretScanningAlertResolution;
import io.github.piotr_janczukowicz.github.api.securityadvisories.GitHubUpdateRepositoryAdvisoryPayloadBuilder;
import io.github.piotr_janczukowicz.github.sdk.advisories.Advisory;
import io.github.piotr_janczukowicz.github.sdk.checks.CheckRun;
import io.github.piotr_janczukowicz.github.sdk.checks.CheckSuite;
import io.github.piotr_janczukowicz.github.sdk.collaborators.Collaborator;
import io.github.piotr_janczukowicz.github.sdk.collaborators.Invitation;
import io.github.piotr_janczukowicz.github.sdk.deploykeys.DeployKey;
import io.github.piotr_janczukowicz.github.sdk.deployments.Deployment;
import io.github.piotr_janczukowicz.github.sdk.deployments.Environment;
import io.github.piotr_janczukowicz.github.sdk.fixtures.AdvisoryFixtures;
import io.github.piotr_janczukowicz.github.sdk.fixtures.ChecksFixtures;
import io.github.piotr_janczukowicz.github.sdk.fixtures.CollaboratorsFixtures;
import io.github.piotr_janczukowicz.github.sdk.fixtures.DeploymentFixtures;
import io.github.piotr_janczukowicz.github.sdk.fixtures.ExtrasFixtures;
import io.github.piotr_janczukowicz.github.sdk.fixtures.GitFixtures;
import io.github.piotr_janczukowicz.github.sdk.fixtures.NotificationFixtures;
import io.github.piotr_janczukowicz.github.sdk.fixtures.RepositoryContentFixtures;
import io.github.piotr_janczukowicz.github.sdk.fixtures.RulesetFixtures;
import io.github.piotr_janczukowicz.github.sdk.fixtures.SecurityFixtures;
import io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall;
import io.github.piotr_janczukowicz.github.sdk.git.Comparison;
import io.github.piotr_janczukowicz.github.sdk.git.Ref;
import io.github.piotr_janczukowicz.github.sdk.pages.PagesSite;
import io.github.piotr_janczukowicz.github.sdk.rulesets.Ruleset;
import io.github.piotr_janczukowicz.github.sdk.security.CodeScanningAlert;
import io.github.piotr_janczukowicz.github.sdk.security.DependabotAlert;
import io.github.piotr_janczukowicz.github.sdk.security.SecretScanningAlert;
import io.github.piotr_janczukowicz.github.sdk.webhooks.Webhook;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@IntegrationTest
class RepositoryResourcesWireTest {

    private static final String SHA = "a".repeat(40);
    private static final String CHECK_RUN = REPO + "/check-runs/5005";
    private static final String CHECK_SUITE = REPO + "/check-suites/21";
    private static final String INVITATION = REPO + "/invitations/9009";
    private static final String DEPLOY_KEY = REPO + "/keys/6006";
    private static final String DEPLOYMENT = REPO + "/deployments/7007";
    private static final String PAGES = REPO + "/pages";
    private static final String REF = REPO + "/git/refs/heads/main";
    private static final String ADVISORY = REPO + "/security-advisories/" + AdvisoryFixtures.GHSA;
    private static final String HOOK = REPO + "/hooks/7007";
    private static final String RULESET = REPO + "/rulesets/41";
    private static final String CODE_ALERT = REPO + "/code-scanning/alerts/3";
    private static final String DEPENDABOT_ALERT = REPO + "/dependabot/alerts/7";
    private static final String SECRET_ALERT = REPO + "/secret-scanning/alerts/5";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                call(
                        "CheckRun.annotations()",
                        GET,
                        CHECK_RUN + "/annotations",
                        sdk -> checkRun(sdk).annotations().toList()),
                call("CheckRun.refresh()", GET, CHECK_RUN, sdk -> checkRun(sdk).refresh()),
                call(
                        "CheckRun.update().send()",
                        PATCH,
                        CHECK_RUN,
                        sdk -> checkRun(sdk).update().name("renamed").send()),
                call(
                        "CheckRun.update(payload)",
                        PATCH,
                        CHECK_RUN,
                        sdk -> checkRun(sdk)
                                .update(GitHubUpdateCheckRunPayloadBuilder.builder()
                                        .name("renamed")
                                        .build())),
                call(
                        "CheckRun.complete(conclusion)",
                        PATCH,
                        CHECK_RUN,
                        sdk -> checkRun(sdk).complete(GitHubUpdateCheckRunConclusion.SUCCESS)),
                call(
                        "CheckRun.rerequest()",
                        POST,
                        CHECK_RUN + "/rerequest",
                        sdk -> checkRun(sdk).rerequest()),
                call(
                        "CheckSuite.refresh()",
                        GET,
                        CHECK_SUITE,
                        sdk -> checkSuite(sdk).refresh()),
                call(
                        "CheckSuite.rerequest()",
                        POST,
                        CHECK_SUITE + "/rerequest",
                        sdk -> checkSuite(sdk).rerequest()),
                call(
                        "Collaborator.remove()",
                        DELETE,
                        REPO + "/collaborators/hubot",
                        sdk -> collaborator(sdk).remove()),
                call(
                        "Invitation.updatePermission(permission)",
                        PATCH,
                        INVITATION,
                        sdk -> invitation(sdk).updatePermission(GitHubRepositoryInvitationPermission.WRITE)),
                call(
                        "Invitation.cancel()",
                        DELETE,
                        INVITATION,
                        sdk -> invitation(sdk).cancel()),
                call(
                        "DeployKey.refresh()",
                        GET,
                        DEPLOY_KEY,
                        sdk -> deployKey(sdk).refresh()),
                call(
                        "DeployKey.delete()",
                        DELETE,
                        DEPLOY_KEY,
                        sdk -> deployKey(sdk).delete()),
                call(
                        "Deployment.statuses()",
                        GET,
                        DEPLOYMENT + "/statuses",
                        sdk -> deployment(sdk).statuses().toList()),
                call(
                        "Deployment.latestStatus()",
                        GET,
                        DEPLOYMENT + "/statuses",
                        sdk -> deployment(sdk).latestStatus()),
                call(
                        "Deployment.createStatus(state)",
                        POST,
                        DEPLOYMENT + "/statuses",
                        sdk -> deployment(sdk).createStatus(GitHubDeploymentStatusState.SUCCESS)),
                call(
                        "Deployment.createStatus(state, description)",
                        POST,
                        DEPLOYMENT + "/statuses",
                        sdk -> deployment(sdk).createStatus(GitHubDeploymentStatusState.SUCCESS, "Done")),
                call(
                        "Deployment.createStatus(payload)",
                        POST,
                        DEPLOYMENT + "/statuses",
                        sdk -> deployment(sdk)
                                .createStatus(GitHubCreateDeploymentStatusPayloadBuilder.builder()
                                        .state(GitHubDeploymentStatusState.ERROR)
                                        .build())),
                call(
                        "Deployment.refresh()",
                        GET,
                        DEPLOYMENT,
                        sdk -> deployment(sdk).refresh()),
                call(
                        "Deployment.delete()",
                        DELETE,
                        DEPLOYMENT,
                        sdk -> deployment(sdk).delete()),
                call(
                        "Environment.refresh()",
                        GET,
                        REPO + "/environments/staging",
                        sdk -> environment(sdk).refresh()),
                call(
                        "Environment.delete()",
                        DELETE,
                        REPO + "/environments/staging",
                        sdk -> environment(sdk).delete()),
                call("PagesSite.refresh()", GET, PAGES, sdk -> pages(sdk).refresh()),
                call(
                        "PagesSite.update(payload)",
                        PUT,
                        PAGES,
                        sdk -> pages(sdk)
                                .update(GitHubUpdatePagesSitePayloadBuilder.builder()
                                        .httpsEnforced(true)
                                        .build())),
                call("PagesSite.delete()", DELETE, PAGES, sdk -> pages(sdk).delete()),
                call(
                        "PagesSite.builds()",
                        GET,
                        PAGES + "/builds",
                        sdk -> pages(sdk).builds().toList()),
                call(
                        "PagesSite.latestBuild()",
                        GET,
                        PAGES + "/builds/latest",
                        sdk -> pages(sdk).latestBuild()),
                call(
                        "PagesSite.requestBuild()",
                        POST,
                        PAGES + "/builds",
                        sdk -> pages(sdk).requestBuild()),
                call("Ref.refresh()", GET, REPO + "/git/ref/heads/main", sdk -> ref(sdk).refresh()),
                call("Ref.update(sha)", PATCH, REF, sdk -> ref(sdk).update(SHA)),
                call("Ref.update(sha, isForced)", PATCH, REF, sdk -> ref(sdk).update(SHA, true)),
                call("Ref.delete()", DELETE, REF, sdk -> ref(sdk).delete()),
                call(
                        "Comparison.diff()",
                        GET,
                        REPO + "/compare/main...feature",
                        sdk -> comparison(sdk).diff()),
                call(
                        "Comparison.patch()",
                        GET,
                        REPO + "/compare/main...feature",
                        sdk -> comparison(sdk).patch()),
                call("Advisory.refresh()", GET, ADVISORY, sdk -> advisory(sdk).refresh()),
                call(
                        "Advisory.update(payload)",
                        PATCH,
                        ADVISORY,
                        sdk -> advisory(sdk)
                                .update(GitHubUpdateRepositoryAdvisoryPayloadBuilder.builder()
                                        .build())),
                call(
                        "Advisory.comments()",
                        GET,
                        ADVISORY + "/comments",
                        sdk -> advisory(sdk).comments().toList()),
                call(
                        "Advisory.comment(body)",
                        POST,
                        ADVISORY + "/comments",
                        sdk -> advisory(sdk).comment("Looking")),
                call(
                        "Advisory.requestCve()",
                        POST,
                        ADVISORY + "/cve",
                        sdk -> advisory(sdk).requestCve()),
                call(
                        "Webhook.update().send()",
                        PATCH,
                        HOOK,
                        sdk -> webhook(sdk).update().active(false).send()),
                call("Webhook.refresh()", GET, HOOK, sdk -> webhook(sdk).refresh()),
                call("Webhook.delete()", DELETE, HOOK, sdk -> webhook(sdk).delete()),
                call("Ruleset.refresh()", GET, RULESET, sdk -> ruleset(sdk).refresh()),
                call(
                        "Ruleset.update().send()",
                        PUT,
                        RULESET,
                        sdk -> ruleset(sdk)
                                .update()
                                .enforcement(GitHubRepositoryRuleEnforcement.DISABLED)
                                .send()),
                call(
                        "Ruleset.history()",
                        GET,
                        RULESET + "/history",
                        sdk -> ruleset(sdk).history().toList()),
                call("Ruleset.delete()", DELETE, RULESET, sdk -> ruleset(sdk).delete()),
                call(
                        "CodeScanningAlert.refresh()",
                        GET,
                        CODE_ALERT,
                        sdk -> codeAlert(sdk).refresh()),
                call(
                        "CodeScanningAlert.instances()",
                        GET,
                        CODE_ALERT + "/instances",
                        sdk -> codeAlert(sdk).instances().toList()),
                call(
                        "CodeScanningAlert.dismiss(reason)",
                        PATCH,
                        CODE_ALERT,
                        sdk -> codeAlert(sdk).dismiss(GitHubCodeScanningAlertDismissedReason.FALSE_POSITIVE)),
                call(
                        "CodeScanningAlert.dismiss(reason, comment)",
                        PATCH,
                        CODE_ALERT,
                        sdk -> codeAlert(sdk).dismiss(GitHubCodeScanningAlertDismissedReason.WONT_FIX, "Later")),
                call(
                        "CodeScanningAlert.reopen()",
                        PATCH,
                        CODE_ALERT,
                        sdk -> codeAlert(sdk).reopen()),
                call(
                        "DependabotAlert.refresh()",
                        GET,
                        DEPENDABOT_ALERT,
                        sdk -> dependabotAlert(sdk).refresh()),
                call(
                        "DependabotAlert.dismiss(reason)",
                        PATCH,
                        DEPENDABOT_ALERT,
                        sdk -> dependabotAlert(sdk).dismiss(GitHubDependabotAlertDismissedReason.NOT_USED)),
                call(
                        "DependabotAlert.dismiss(reason, comment)",
                        PATCH,
                        DEPENDABOT_ALERT,
                        sdk -> dependabotAlert(sdk).dismiss(GitHubDependabotAlertDismissedReason.INACCURATE, "No")),
                call(
                        "DependabotAlert.reopen()",
                        PATCH,
                        DEPENDABOT_ALERT,
                        sdk -> dependabotAlert(sdk).reopen()),
                call(
                        "SecretScanningAlert.refresh()",
                        GET,
                        SECRET_ALERT,
                        sdk -> secretAlert(sdk).refresh()),
                call(
                        "SecretScanningAlert.locations()",
                        GET,
                        SECRET_ALERT + "/locations",
                        sdk -> secretAlert(sdk).locations().toList()),
                call(
                        "SecretScanningAlert.resolve(resolution)",
                        PATCH,
                        SECRET_ALERT,
                        sdk -> secretAlert(sdk).resolve(GitHubSecretScanningAlertResolution.REVOKED)),
                call(
                        "SecretScanningAlert.resolve(resolution, comment)",
                        PATCH,
                        SECRET_ALERT,
                        sdk -> secretAlert(sdk).resolve(GitHubSecretScanningAlertResolution.WONT_FIX, "Test data")),
                call(
                        "SecretScanningAlert.reopen()",
                        PATCH,
                        SECRET_ALERT,
                        sdk -> secretAlert(sdk).reopen()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheWire_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        call.reach(HTTP);
    }

    private static CheckRun checkRun(final GitHubSdk sdk) {
        return new CheckRun(repository(sdk), ChecksFixtures.checkRun());
    }

    private static CheckSuite checkSuite(final GitHubSdk sdk) {
        return new CheckSuite(repository(sdk), ExtrasFixtures.checkSuite());
    }

    private static Collaborator collaborator(final GitHubSdk sdk) {
        return new Collaborator(repository(sdk), CollaboratorsFixtures.collaborator());
    }

    private static Invitation invitation(final GitHubSdk sdk) {
        return new Invitation(repository(sdk), CollaboratorsFixtures.invitation());
    }

    private static DeployKey deployKey(final GitHubSdk sdk) {
        return new DeployKey(repository(sdk), NotificationFixtures.deployKey());
    }

    private static Deployment deployment(final GitHubSdk sdk) {
        return new Deployment(repository(sdk), DeploymentFixtures.deployment());
    }

    private static Environment environment(final GitHubSdk sdk) {
        return new Environment(repository(sdk), DeploymentFixtures.environment());
    }

    private static PagesSite pages(final GitHubSdk sdk) {
        return new PagesSite(repository(sdk), DeploymentFixtures.pagesSite());
    }

    private static Ref ref(final GitHubSdk sdk) {
        return new Ref(repository(sdk), GitFixtures.ref());
    }

    private static Comparison comparison(final GitHubSdk sdk) {
        return new Comparison(repository(sdk), "main...feature", GitFixtures.comparison());
    }

    private static Advisory advisory(final GitHubSdk sdk) {
        return new Advisory(repository(sdk), AdvisoryFixtures.advisory());
    }

    private static Webhook webhook(final GitHubSdk sdk) {
        return new Webhook(repository(sdk), RepositoryContentFixtures.webhook());
    }

    private static Ruleset ruleset(final GitHubSdk sdk) {
        return new Ruleset(repository(sdk), RulesetFixtures.ruleset());
    }

    private static CodeScanningAlert codeAlert(final GitHubSdk sdk) {
        return new CodeScanningAlert(repository(sdk), SecurityFixtures.codeAlert());
    }

    private static DependabotAlert dependabotAlert(final GitHubSdk sdk) {
        return new DependabotAlert(repository(sdk), SecurityFixtures.dependabotAlert());
    }

    private static SecretScanningAlert secretAlert(final GitHubSdk sdk) {
        return new SecretScanningAlert(repository(sdk), SecurityFixtures.secretAlert());
    }
}
