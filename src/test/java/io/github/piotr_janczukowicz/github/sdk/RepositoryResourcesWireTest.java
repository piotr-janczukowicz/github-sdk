package io.github.piotr_janczukowicz.github.sdk;

import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.delete;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.get;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.patch;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.post;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.put;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireTarget.REPO;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireTarget.repository;
import static org.assertj.core.api.Assertions.assertThatCode;

import io.github.piotr_janczukowicz.github.api.checks.GitHubUpdateCheckRunConclusion;
import io.github.piotr_janczukowicz.github.api.checks.GitHubUpdateCheckRunPayloadBuilder;
import io.github.piotr_janczukowicz.github.api.codescanning.GitHubCodeScanningAlertDismissedReason;
import io.github.piotr_janczukowicz.github.api.collaborators.GitHubRepositoryInvitationPermission;
import io.github.piotr_janczukowicz.github.api.common.GitHubRepositoryRuleEnforcement;
import io.github.piotr_janczukowicz.github.api.dependabot.GitHubDependabotAlertDismissedReason;
import io.github.piotr_janczukowicz.github.api.deployments.GitHubCreateDeploymentStatusPayloadBuilder;
import io.github.piotr_janczukowicz.github.api.deployments.GitHubDeploymentStatusState;
import io.github.piotr_janczukowicz.github.api.secretscanning.GitHubSecretScanningAlertResolution;
import io.github.piotr_janczukowicz.github.sdk.advisories.Advisory;
import io.github.piotr_janczukowicz.github.sdk.checks.CheckRun;
import io.github.piotr_janczukowicz.github.sdk.checks.CheckSuite;
import io.github.piotr_janczukowicz.github.sdk.collaborators.Collaborator;
import io.github.piotr_janczukowicz.github.sdk.collaborators.Invitation;
import io.github.piotr_janczukowicz.github.sdk.deploykeys.DeployKey;
import io.github.piotr_janczukowicz.github.sdk.deployments.Deployment;
import io.github.piotr_janczukowicz.github.sdk.deployments.Environment;
import io.github.piotr_janczukowicz.github.sdk.git.Comparison;
import io.github.piotr_janczukowicz.github.sdk.git.Ref;
import io.github.piotr_janczukowicz.github.sdk.pages.PagesSite;
import io.github.piotr_janczukowicz.github.sdk.rulesets.Ruleset;
import io.github.piotr_janczukowicz.github.sdk.security.CodeScanningAlert;
import io.github.piotr_janczukowicz.github.sdk.security.DependabotAlert;
import io.github.piotr_janczukowicz.github.sdk.security.SecretScanningAlert;
import io.github.piotr_janczukowicz.github.sdk.webhooks.Webhook;
import io.github.piotr_janczukowicz.github.sdk.wire.WireCall;
import io.github.piotr_janczukowicz.github.sdk.wire.WireSweep;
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
    private static final String ADVISORY = REPO + "/security-advisories/" + SdkFixtures.GHSA;
    private static final String HOOK = REPO + "/hooks/7007";
    private static final String RULESET = REPO + "/rulesets/41";
    private static final String CODE_ALERT = REPO + "/code-scanning/alerts/3";
    private static final String DEPENDABOT_ALERT = REPO + "/dependabot/alerts/7";
    private static final String SECRET_ALERT = REPO + "/secret-scanning/alerts/5";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                get(
                        "CheckRun.annotations()",
                        CHECK_RUN + "/annotations",
                        sdk -> checkRun(sdk).annotations().toList()),
                get("CheckRun.refresh()", CHECK_RUN, sdk -> checkRun(sdk).refresh()),
                patch(
                        "CheckRun.update().send()",
                        CHECK_RUN,
                        sdk -> checkRun(sdk).update().name("renamed").send()),
                patch(
                        "CheckRun.update(payload)",
                        CHECK_RUN,
                        sdk -> checkRun(sdk)
                                .update(GitHubUpdateCheckRunPayloadBuilder.builder()
                                        .name("renamed")
                                        .build())),
                patch(
                        "CheckRun.complete(conclusion)",
                        CHECK_RUN,
                        sdk -> checkRun(sdk).complete(GitHubUpdateCheckRunConclusion.SUCCESS)),
                post(
                        "CheckRun.rerequest()",
                        CHECK_RUN + "/rerequest",
                        sdk -> checkRun(sdk).rerequest()),
                get("CheckSuite.refresh()", CHECK_SUITE, sdk -> checkSuite(sdk).refresh()),
                post(
                        "CheckSuite.rerequest()",
                        CHECK_SUITE + "/rerequest",
                        sdk -> checkSuite(sdk).rerequest()),
                delete(
                        "Collaborator.remove()",
                        REPO + "/collaborators/hubot",
                        sdk -> collaborator(sdk).remove()),
                patch(
                        "Invitation.updatePermission(permission)",
                        INVITATION,
                        sdk -> invitation(sdk).updatePermission(GitHubRepositoryInvitationPermission.WRITE)),
                delete("Invitation.cancel()", INVITATION, sdk -> invitation(sdk).cancel()),
                get("DeployKey.refresh()", DEPLOY_KEY, sdk -> deployKey(sdk).refresh()),
                delete("DeployKey.delete()", DEPLOY_KEY, sdk -> deployKey(sdk).delete()),
                get(
                        "Deployment.statuses()",
                        DEPLOYMENT + "/statuses",
                        sdk -> deployment(sdk).statuses().toList()),
                get(
                        "Deployment.latestStatus()",
                        DEPLOYMENT + "/statuses",
                        sdk -> deployment(sdk).latestStatus()),
                post(
                        "Deployment.createStatus(state)",
                        DEPLOYMENT + "/statuses",
                        sdk -> deployment(sdk).createStatus(GitHubDeploymentStatusState.SUCCESS)),
                post(
                        "Deployment.createStatus(state, description)",
                        DEPLOYMENT + "/statuses",
                        sdk -> deployment(sdk).createStatus(GitHubDeploymentStatusState.SUCCESS, "Done")),
                post(
                        "Deployment.createStatus(payload)",
                        DEPLOYMENT + "/statuses",
                        sdk -> deployment(sdk)
                                .createStatus(GitHubCreateDeploymentStatusPayloadBuilder.builder()
                                        .state(GitHubDeploymentStatusState.ERROR)
                                        .build())),
                get("Deployment.refresh()", DEPLOYMENT, sdk -> deployment(sdk).refresh()),
                delete("Deployment.delete()", DEPLOYMENT, sdk -> deployment(sdk).delete()),
                get(
                        "Environment.refresh()",
                        REPO + "/environments/staging",
                        sdk -> environment(sdk).refresh()),
                delete(
                        "Environment.delete()",
                        REPO + "/environments/staging",
                        sdk -> environment(sdk).delete()),
                get("PagesSite.refresh()", PAGES, sdk -> pages(sdk).refresh()),
                put(
                        "PagesSiteUpdate.send()",
                        PAGES,
                        sdk -> pages(sdk).update().httpsEnforced(true).send()),
                delete("PagesSite.delete()", PAGES, sdk -> pages(sdk).delete()),
                get(
                        "PagesSite.builds()",
                        PAGES + "/builds",
                        sdk -> pages(sdk).builds().toList()),
                get(
                        "PagesSite.latestBuild()",
                        PAGES + "/builds/latest",
                        sdk -> pages(sdk).latestBuild()),
                post(
                        "PagesSite.requestBuild()",
                        PAGES + "/builds",
                        sdk -> pages(sdk).requestBuild()),
                get("Ref.refresh()", REPO + "/git/ref/heads/main", sdk -> ref(sdk).refresh()),
                patch("Ref.update(sha)", REF, sdk -> ref(sdk).update(SHA)),
                patch("Ref.update(sha, isForced)", REF, sdk -> ref(sdk).update(SHA, true)),
                delete("Ref.delete()", REF, sdk -> ref(sdk).delete()),
                get(
                        "Comparison.diff()",
                        REPO + "/compare/main...feature",
                        sdk -> comparison(sdk).diff()),
                get(
                        "Comparison.patch()",
                        REPO + "/compare/main...feature",
                        sdk -> comparison(sdk).patch()),
                get("Advisory.refresh()", ADVISORY, sdk -> advisory(sdk).refresh()),
                patch(
                        "AdvisoryUpdate.send()",
                        ADVISORY,
                        sdk -> advisory(sdk)
                                .update()
                                .summary("Injection in parser")
                                .send()),
                get(
                        "Advisory.comments()",
                        ADVISORY + "/comments",
                        sdk -> advisory(sdk).comments().toList()),
                post(
                        "Advisory.comment(body)",
                        ADVISORY + "/comments",
                        sdk -> advisory(sdk).comment("Looking")),
                post(
                        "Advisory.requestCve()",
                        ADVISORY + "/cve",
                        sdk -> advisory(sdk).requestCve()),
                patch(
                        "Webhook.update().send()",
                        HOOK,
                        sdk -> webhook(sdk).update().active(false).send()),
                get("Webhook.refresh()", HOOK, sdk -> webhook(sdk).refresh()),
                delete("Webhook.delete()", HOOK, sdk -> webhook(sdk).delete()),
                get("Ruleset.refresh()", RULESET, sdk -> ruleset(sdk).refresh()),
                put(
                        "Ruleset.update().send()",
                        RULESET,
                        sdk -> ruleset(sdk)
                                .update()
                                .enforcement(GitHubRepositoryRuleEnforcement.DISABLED)
                                .send()),
                get(
                        "Ruleset.history()",
                        RULESET + "/history",
                        sdk -> ruleset(sdk).history().toList()),
                delete("Ruleset.delete()", RULESET, sdk -> ruleset(sdk).delete()),
                get(
                        "CodeScanningAlert.refresh()",
                        CODE_ALERT,
                        sdk -> codeAlert(sdk).refresh()),
                get(
                        "CodeScanningAlert.instances()",
                        CODE_ALERT + "/instances",
                        sdk -> codeAlert(sdk).instances().toList()),
                patch(
                        "CodeScanningAlert.dismiss(reason)",
                        CODE_ALERT,
                        sdk -> codeAlert(sdk).dismiss(GitHubCodeScanningAlertDismissedReason.FALSE_POSITIVE)),
                patch(
                        "CodeScanningAlert.dismiss(reason, comment)",
                        CODE_ALERT,
                        sdk -> codeAlert(sdk).dismiss(GitHubCodeScanningAlertDismissedReason.WONT_FIX, "Later")),
                patch(
                        "CodeScanningAlert.reopen()",
                        CODE_ALERT,
                        sdk -> codeAlert(sdk).reopen()),
                get(
                        "DependabotAlert.refresh()",
                        DEPENDABOT_ALERT,
                        sdk -> dependabotAlert(sdk).refresh()),
                patch(
                        "DependabotAlert.dismiss(reason)",
                        DEPENDABOT_ALERT,
                        sdk -> dependabotAlert(sdk).dismiss(GitHubDependabotAlertDismissedReason.NOT_USED)),
                patch(
                        "DependabotAlert.dismiss(reason, comment)",
                        DEPENDABOT_ALERT,
                        sdk -> dependabotAlert(sdk).dismiss(GitHubDependabotAlertDismissedReason.INACCURATE, "No")),
                patch(
                        "DependabotAlert.reopen()",
                        DEPENDABOT_ALERT,
                        sdk -> dependabotAlert(sdk).reopen()),
                get(
                        "SecretScanningAlert.refresh()",
                        SECRET_ALERT,
                        sdk -> secretAlert(sdk).refresh()),
                get(
                        "SecretScanningAlert.locations()",
                        SECRET_ALERT + "/locations",
                        sdk -> secretAlert(sdk).locations().toList()),
                patch(
                        "SecretScanningAlert.resolve(resolution)",
                        SECRET_ALERT,
                        sdk -> secretAlert(sdk).resolve(GitHubSecretScanningAlertResolution.REVOKED)),
                patch(
                        "SecretScanningAlert.resolve(resolution, comment)",
                        SECRET_ALERT,
                        sdk -> secretAlert(sdk).resolve(GitHubSecretScanningAlertResolution.WONT_FIX, "Test data")),
                patch(
                        "SecretScanningAlert.reopen()",
                        SECRET_ALERT,
                        sdk -> secretAlert(sdk).reopen()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) {
        assertThatCode(() -> WireSweep.run(HTTP, call)).doesNotThrowAnyException();
    }

    private static CheckRun checkRun(final GitHubSdk sdk) {
        return new CheckRun(repository(sdk), SdkFixtures.checkRun());
    }

    private static CheckSuite checkSuite(final GitHubSdk sdk) {
        return new CheckSuite(repository(sdk), SdkFixtures.checkSuite());
    }

    private static Collaborator collaborator(final GitHubSdk sdk) {
        return new Collaborator(repository(sdk), SdkFixtures.collaborator());
    }

    private static Invitation invitation(final GitHubSdk sdk) {
        return new Invitation(repository(sdk), SdkFixtures.collaboratorsInvitation());
    }

    private static DeployKey deployKey(final GitHubSdk sdk) {
        return new DeployKey(repository(sdk), SdkFixtures.deployKey());
    }

    private static Deployment deployment(final GitHubSdk sdk) {
        return new Deployment(repository(sdk), SdkFixtures.deployment());
    }

    private static Environment environment(final GitHubSdk sdk) {
        return new Environment(repository(sdk), SdkFixtures.environment());
    }

    private static PagesSite pages(final GitHubSdk sdk) {
        return new PagesSite(repository(sdk), SdkFixtures.pagesSite());
    }

    private static Ref ref(final GitHubSdk sdk) {
        return new Ref(repository(sdk), SdkFixtures.ref());
    }

    private static Comparison comparison(final GitHubSdk sdk) {
        return new Comparison(repository(sdk), "main...feature", SdkFixtures.comparison());
    }

    private static Advisory advisory(final GitHubSdk sdk) {
        return new Advisory(repository(sdk), SdkFixtures.advisory());
    }

    private static Webhook webhook(final GitHubSdk sdk) {
        return new Webhook(repository(sdk), SdkFixtures.webhook());
    }

    private static Ruleset ruleset(final GitHubSdk sdk) {
        return new Ruleset(repository(sdk), SdkFixtures.ruleset());
    }

    private static CodeScanningAlert codeAlert(final GitHubSdk sdk) {
        return new CodeScanningAlert(repository(sdk), SdkFixtures.codeAlert());
    }

    private static DependabotAlert dependabotAlert(final GitHubSdk sdk) {
        return new DependabotAlert(repository(sdk), SdkFixtures.dependabotAlert());
    }

    private static SecretScanningAlert secretAlert(final GitHubSdk sdk) {
        return new SecretScanningAlert(repository(sdk), SdkFixtures.secretAlert());
    }
}
