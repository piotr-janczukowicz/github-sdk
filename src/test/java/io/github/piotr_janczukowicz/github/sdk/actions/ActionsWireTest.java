package io.github.piotr_janczukowicz.github.sdk.actions;

import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.delete;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.get;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.patch;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.post;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.put;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireTarget.REPO;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireTarget.repository;
import static org.assertj.core.api.Assertions.assertThatCode;

import io.github.piotr_janczukowicz.github.api.actions.GitHubActionsCacheBuilder;
import io.github.piotr_janczukowicz.github.api.actions.GitHubListWorkflowRunsFilter;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.wire.WireCall;
import io.github.piotr_janczukowicz.github.sdk.wire.WireSweep;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@IntegrationTest
class ActionsWireTest {

    private static final String WORKFLOW = REPO + "/actions/workflows/7007";
    private static final String RUN = REPO + "/actions/runs/8008";
    private static final String JOB = REPO + "/actions/jobs/9009";
    private static final String ARTIFACT = REPO + "/actions/artifacts/1010";
    private static final String VARIABLE = REPO + "/actions/variables/DEPLOY_ENV";
    private static final String REPO_RUNNERS = REPO + "/actions/runners";
    private static final String ORG_RUNNERS = "/orgs/acme/actions/runners";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                get("Workflow.refresh()", WORKFLOW, sdk -> workflow(sdk).refresh()),
                put(
                        "Workflow.enable()",
                        WORKFLOW + "/enable",
                        sdk -> workflow(sdk).enable()),
                put(
                        "Workflow.disable()",
                        WORKFLOW + "/disable",
                        sdk -> workflow(sdk).disable()),
                post(
                        "Workflow.dispatch(ref)",
                        WORKFLOW + "/dispatches",
                        sdk -> workflow(sdk).dispatch("main")),
                post(
                        "Workflow.dispatch(ref, inputs)",
                        WORKFLOW + "/dispatches",
                        sdk -> workflow(sdk).dispatch("main", Map.of("key", "value"))),
                get(
                        "Workflow.runs()",
                        WORKFLOW + "/runs",
                        sdk -> workflow(sdk).runs().toList()),
                get(
                        "Workflow.runs(filter)",
                        WORKFLOW + "/runs",
                        sdk -> workflow(sdk)
                                .runs(GitHubListWorkflowRunsFilter.empty())
                                .toList()),
                get("WorkflowRun.refresh()", RUN, sdk -> run(sdk).refresh()),
                get("WorkflowRun.attempt(attempt)", RUN + "/attempts/2", sdk -> run(sdk).attempt(2L)),
                post("WorkflowRun.cancel()", RUN + "/cancel", sdk -> run(sdk).cancel()),
                post("WorkflowRun.forceCancel()", RUN + "/force-cancel", sdk -> run(sdk).forceCancel()),
                post("WorkflowRun.rerun()", RUN + "/rerun", sdk -> run(sdk).rerun()),
                post("WorkflowRun.rerun(isDebugLoggingEnabled)", RUN + "/rerun", sdk -> run(sdk).rerun(true)),
                post("WorkflowRun.rerunFailedJobs()", RUN + "/rerun-failed-jobs", sdk -> run(sdk).rerunFailedJobs()),
                post(
                        "WorkflowRun.rerunFailedJobs(isDebugLoggingEnabled)",
                        RUN + "/rerun-failed-jobs",
                        sdk -> run(sdk).rerunFailedJobs(true)),
                delete("WorkflowRun.delete()", RUN, sdk -> run(sdk).delete()),
                get("WorkflowRun.jobs()", RUN + "/jobs", sdk -> run(sdk).jobs().toList()),
                get(
                        "WorkflowRun.jobs(attempt)",
                        RUN + "/attempts/2/jobs",
                        sdk -> run(sdk).jobs(2L).toList()),
                get(
                        "WorkflowRun.artifacts()",
                        RUN + "/artifacts",
                        sdk -> run(sdk).artifacts().toList()),
                get("WorkflowRun.logs()", RUN + "/logs", sdk -> run(sdk).requestLogsUrl()),
                delete("WorkflowRun.deleteLogs()", RUN + "/logs", sdk -> run(sdk).deleteLogs()),
                get("WorkflowJob.refresh()", JOB, sdk -> job(sdk).refresh()),
                post("WorkflowJob.rerun()", JOB + "/rerun", sdk -> job(sdk).rerun()),
                get("WorkflowJob.logs()", JOB + "/logs", sdk -> job(sdk).requestLogsUrl()),
                get("Artifact.refresh()", ARTIFACT, sdk -> artifact(sdk).refresh()),
                get(
                        "Artifact.requestDownloadUrl()",
                        ARTIFACT + "/zip",
                        sdk -> artifact(sdk).requestDownloadUrl()),
                delete("Artifact.delete()", ARTIFACT, sdk -> artifact(sdk).delete()),
                get("Variable.refresh()", VARIABLE, sdk -> variable(sdk).refresh()),
                patch("Variable.update(value)", VARIABLE, sdk -> variable(sdk).update("prod")),
                delete("Variable.delete()", VARIABLE, sdk -> variable(sdk).delete()),
                delete(
                        "RepositoryActionsCache.delete(id) through ActionsCache.delete()",
                        REPO + "/actions/caches/55",
                        sdk -> new ActionsCache(
                                        repository(sdk).actionsCache(),
                                        GitHubActionsCacheBuilder.builder()
                                                .id(55L)
                                                .build())
                                .delete()),
                get(
                        "SelfHostedRunners.all() for a repository",
                        REPO_RUNNERS,
                        sdk -> repository(sdk).selfHostedRunners().all().toList()),
                get(
                        "SelfHostedRunners.named(name) for a repository",
                        REPO_RUNNERS,
                        sdk -> repository(sdk)
                                .selfHostedRunners()
                                .named("build-1")
                                .toList()),
                get(
                        "SelfHostedRunners.find(id) for a repository",
                        REPO_RUNNERS + "/101",
                        sdk -> repository(sdk).selfHostedRunners().find(101L)),
                get(
                        "SelfHostedRunners.applications() for a repository",
                        REPO_RUNNERS + "/downloads",
                        sdk -> repository(sdk).selfHostedRunners().applications()),
                post(
                        "SelfHostedRunners.createRegistrationToken() for a repository",
                        REPO_RUNNERS + "/registration-token",
                        sdk -> repository(sdk).selfHostedRunners().createRegistrationToken()),
                post(
                        "SelfHostedRunners.createRemovalToken() for a repository",
                        REPO_RUNNERS + "/remove-token",
                        sdk -> repository(sdk).selfHostedRunners().createRemovalToken()),
                get(
                        "SelfHostedRunner.refresh() for a repository",
                        REPO_RUNNERS + "/101",
                        sdk -> repositoryRunner(sdk).refresh()),
                post(
                        "SelfHostedRunner.addLabels(labels) for a repository",
                        REPO_RUNNERS + "/101/labels",
                        sdk -> repositoryRunner(sdk).addLabels("gpu")),
                put(
                        "SelfHostedRunner.replaceLabels(labels) for a repository",
                        REPO_RUNNERS + "/101/labels",
                        sdk -> repositoryRunner(sdk).replaceLabels(List.of("gpu"))),
                delete(
                        "SelfHostedRunner.removeLabel(label) for a repository",
                        REPO_RUNNERS + "/101/labels/gpu",
                        sdk -> repositoryRunner(sdk).removeLabel("gpu")),
                delete(
                        "SelfHostedRunner.removeAllLabels() for a repository",
                        REPO_RUNNERS + "/101/labels",
                        sdk -> repositoryRunner(sdk).removeAllLabels()),
                delete(
                        "SelfHostedRunner.delete() for a repository",
                        REPO_RUNNERS + "/101",
                        sdk -> repositoryRunner(sdk).delete()),
                get(
                        "SelfHostedRunners.all() for an organization",
                        ORG_RUNNERS,
                        sdk -> SelfHostedRunners.forOrganization(sdk.organization("acme"))
                                .all()
                                .toList()),
                get(
                        "SelfHostedRunners.named(name) for an organization",
                        ORG_RUNNERS,
                        sdk -> SelfHostedRunners.forOrganization(sdk.organization("acme"))
                                .named("build-1")
                                .toList()),
                get(
                        "SelfHostedRunners.find(id) for an organization",
                        ORG_RUNNERS + "/101",
                        sdk -> SelfHostedRunners.forOrganization(sdk.organization("acme"))
                                .find(101L)),
                get(
                        "SelfHostedRunners.applications() for an organization",
                        ORG_RUNNERS + "/downloads",
                        sdk -> SelfHostedRunners.forOrganization(sdk.organization("acme"))
                                .applications()),
                post(
                        "SelfHostedRunners.createRegistrationToken() for an organization",
                        ORG_RUNNERS + "/registration-token",
                        sdk -> SelfHostedRunners.forOrganization(sdk.organization("acme"))
                                .createRegistrationToken()),
                post(
                        "SelfHostedRunners.createRemovalToken() for an organization",
                        ORG_RUNNERS + "/remove-token",
                        sdk -> SelfHostedRunners.forOrganization(sdk.organization("acme"))
                                .createRemovalToken()),
                get(
                        "SelfHostedRunner.refresh() for an organization",
                        ORG_RUNNERS + "/101",
                        sdk -> organizationRunner(sdk).refresh()),
                post(
                        "SelfHostedRunner.addLabels(labels) for an organization",
                        ORG_RUNNERS + "/101/labels",
                        sdk -> organizationRunner(sdk).addLabels("gpu")),
                put(
                        "SelfHostedRunner.replaceLabels(labels) for an organization",
                        ORG_RUNNERS + "/101/labels",
                        sdk -> organizationRunner(sdk).replaceLabels(List.of("gpu"))),
                delete(
                        "SelfHostedRunner.removeLabel(label) for an organization",
                        ORG_RUNNERS + "/101/labels/gpu",
                        sdk -> organizationRunner(sdk).removeLabel("gpu")),
                delete(
                        "SelfHostedRunner.removeAllLabels() for an organization",
                        ORG_RUNNERS + "/101/labels",
                        sdk -> organizationRunner(sdk).removeAllLabels()),
                delete(
                        "SelfHostedRunner.delete() for an organization",
                        ORG_RUNNERS + "/101",
                        sdk -> organizationRunner(sdk).delete()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) {
        assertThatCode(() -> WireSweep.run(HTTP, call)).doesNotThrowAnyException();
    }

    private static Workflow workflow(final GitHubSdk sdk) {
        return new Workflow(repository(sdk), ActionsFixtures.workflow());
    }

    private static WorkflowRun run(final GitHubSdk sdk) {
        return new WorkflowRun(repository(sdk), ActionsFixtures.workflowRun());
    }

    private static WorkflowJob job(final GitHubSdk sdk) {
        return new WorkflowJob(repository(sdk), ActionsFixtures.job());
    }

    private static Artifact artifact(final GitHubSdk sdk) {
        return new Artifact(repository(sdk), ActionsFixtures.artifact());
    }

    private static Variable variable(final GitHubSdk sdk) {
        return new Variable(repository(sdk), ActionsFixtures.variable());
    }

    private static SelfHostedRunner repositoryRunner(final GitHubSdk sdk) {
        return new SelfHostedRunner(SelfHostedRunners.forRepository(repository(sdk)), RunnerFixtures.runner());
    }

    private static SelfHostedRunner organizationRunner(final GitHubSdk sdk) {
        return new SelfHostedRunner(
                SelfHostedRunners.forOrganization(sdk.organization("acme")), RunnerFixtures.runner());
    }
}
