package io.github.piotr_janczukowicz.github.sdk.actions;

import static io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall.REPO;
import static io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall.call;
import static io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall.repository;
import static io.github.piotr_janczukowicz.http.HttpMethod.DELETE;
import static io.github.piotr_janczukowicz.http.HttpMethod.GET;
import static io.github.piotr_janczukowicz.http.HttpMethod.PATCH;
import static io.github.piotr_janczukowicz.http.HttpMethod.POST;
import static io.github.piotr_janczukowicz.http.HttpMethod.PUT;

import io.github.piotr_janczukowicz.github.api.actions.GitHubActionsCacheBuilder;
import io.github.piotr_janczukowicz.github.api.actions.GitHubListWorkflowRunsFilter;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.fixtures.ActionsFixtures;
import io.github.piotr_janczukowicz.github.sdk.fixtures.RunnerFixtures;
import io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall;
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
                call("Workflow.refresh()", GET, WORKFLOW, sdk -> workflow(sdk).refresh()),
                call(
                        "Workflow.enable()",
                        PUT,
                        WORKFLOW + "/enable",
                        sdk -> workflow(sdk).enable()),
                call(
                        "Workflow.disable()",
                        PUT,
                        WORKFLOW + "/disable",
                        sdk -> workflow(sdk).disable()),
                call(
                        "Workflow.dispatch(ref)",
                        POST,
                        WORKFLOW + "/dispatches",
                        sdk -> workflow(sdk).dispatch("main")),
                call(
                        "Workflow.dispatch(ref, inputs)",
                        POST,
                        WORKFLOW + "/dispatches",
                        sdk -> workflow(sdk).dispatch("main", Map.of("key", "value"))),
                call(
                        "Workflow.runs()",
                        GET,
                        WORKFLOW + "/runs",
                        sdk -> workflow(sdk).runs().toList()),
                call(
                        "Workflow.runs(filter)",
                        GET,
                        WORKFLOW + "/runs",
                        sdk -> workflow(sdk)
                                .runs(GitHubListWorkflowRunsFilter.empty())
                                .toList()),
                call("WorkflowRun.refresh()", GET, RUN, sdk -> run(sdk).refresh()),
                call("WorkflowRun.attempt(attempt)", GET, RUN + "/attempts/2", sdk -> run(sdk).attempt(2L)),
                call("WorkflowRun.cancel()", POST, RUN + "/cancel", sdk -> run(sdk).cancel()),
                call("WorkflowRun.forceCancel()", POST, RUN + "/force-cancel", sdk -> run(sdk).forceCancel()),
                call("WorkflowRun.rerun()", POST, RUN + "/rerun", sdk -> run(sdk).rerun()),
                call("WorkflowRun.rerun(isDebugLoggingEnabled)", POST, RUN + "/rerun", sdk -> run(sdk).rerun(true)),
                call(
                        "WorkflowRun.rerunFailedJobs()",
                        POST,
                        RUN + "/rerun-failed-jobs",
                        sdk -> run(sdk).rerunFailedJobs()),
                call(
                        "WorkflowRun.rerunFailedJobs(isDebugLoggingEnabled)",
                        POST,
                        RUN + "/rerun-failed-jobs",
                        sdk -> run(sdk).rerunFailedJobs(true)),
                call("WorkflowRun.delete()", DELETE, RUN, sdk -> run(sdk).delete()),
                call(
                        "WorkflowRun.jobs()",
                        GET,
                        RUN + "/jobs",
                        sdk -> run(sdk).jobs().toList()),
                call(
                        "WorkflowRun.jobs(attempt)",
                        GET,
                        RUN + "/attempts/2/jobs",
                        sdk -> run(sdk).jobs(2L).toList()),
                call(
                        "WorkflowRun.artifacts()",
                        GET,
                        RUN + "/artifacts",
                        sdk -> run(sdk).artifacts().toList()),
                call("WorkflowRun.logs()", GET, RUN + "/logs", sdk -> run(sdk).requestLogsUrl()),
                call("WorkflowRun.deleteLogs()", DELETE, RUN + "/logs", sdk -> run(sdk).deleteLogs()),
                call("WorkflowJob.refresh()", GET, JOB, sdk -> job(sdk).refresh()),
                call("WorkflowJob.rerun()", POST, JOB + "/rerun", sdk -> job(sdk).rerun()),
                call("WorkflowJob.logs()", GET, JOB + "/logs", sdk -> job(sdk).requestLogsUrl()),
                call("Artifact.refresh()", GET, ARTIFACT, sdk -> artifact(sdk).refresh()),
                call(
                        "Artifact.requestDownloadUrl()",
                        GET,
                        ARTIFACT + "/zip",
                        sdk -> artifact(sdk).requestDownloadUrl()),
                call("Artifact.delete()", DELETE, ARTIFACT, sdk -> artifact(sdk).delete()),
                call("Variable.refresh()", GET, VARIABLE, sdk -> variable(sdk).refresh()),
                call(
                        "Variable.update(value)",
                        PATCH,
                        VARIABLE,
                        sdk -> variable(sdk).update("prod")),
                call("Variable.delete()", DELETE, VARIABLE, sdk -> variable(sdk).delete()),
                call(
                        "RepositoryActionsCache.delete(id) through ActionsCache.delete()",
                        DELETE,
                        REPO + "/actions/caches/55",
                        sdk -> new ActionsCache(
                                        repository(sdk).actionsCache(),
                                        GitHubActionsCacheBuilder.builder()
                                                .id(55L)
                                                .build())
                                .delete()),
                call(
                        "SelfHostedRunners.all() for a repository",
                        GET,
                        REPO_RUNNERS,
                        sdk -> repository(sdk).selfHostedRunners().all().toList()),
                call(
                        "SelfHostedRunners.named(name) for a repository",
                        GET,
                        REPO_RUNNERS,
                        sdk -> repository(sdk)
                                .selfHostedRunners()
                                .named("build-1")
                                .toList()),
                call(
                        "SelfHostedRunners.find(id) for a repository",
                        GET,
                        REPO_RUNNERS + "/101",
                        sdk -> repository(sdk).selfHostedRunners().find(101L)),
                call(
                        "SelfHostedRunners.applications() for a repository",
                        GET,
                        REPO_RUNNERS + "/downloads",
                        sdk -> repository(sdk).selfHostedRunners().applications()),
                call(
                        "SelfHostedRunners.createRegistrationToken() for a repository",
                        POST,
                        REPO_RUNNERS + "/registration-token",
                        sdk -> repository(sdk).selfHostedRunners().createRegistrationToken()),
                call(
                        "SelfHostedRunners.createRemovalToken() for a repository",
                        POST,
                        REPO_RUNNERS + "/remove-token",
                        sdk -> repository(sdk).selfHostedRunners().createRemovalToken()),
                call(
                        "SelfHostedRunner.refresh() for a repository",
                        GET,
                        REPO_RUNNERS + "/101",
                        sdk -> repositoryRunner(sdk).refresh()),
                call(
                        "SelfHostedRunner.addLabels(labels) for a repository",
                        POST,
                        REPO_RUNNERS + "/101/labels",
                        sdk -> repositoryRunner(sdk).addLabels("gpu")),
                call(
                        "SelfHostedRunner.replaceLabels(labels) for a repository",
                        PUT,
                        REPO_RUNNERS + "/101/labels",
                        sdk -> repositoryRunner(sdk).replaceLabels(List.of("gpu"))),
                call(
                        "SelfHostedRunner.removeLabel(label) for a repository",
                        DELETE,
                        REPO_RUNNERS + "/101/labels/gpu",
                        sdk -> repositoryRunner(sdk).removeLabel("gpu")),
                call(
                        "SelfHostedRunner.removeAllLabels() for a repository",
                        DELETE,
                        REPO_RUNNERS + "/101/labels",
                        sdk -> repositoryRunner(sdk).removeAllLabels()),
                call(
                        "SelfHostedRunner.delete() for a repository",
                        DELETE,
                        REPO_RUNNERS + "/101",
                        sdk -> repositoryRunner(sdk).delete()),
                call(
                        "SelfHostedRunners.all() for an organization",
                        GET,
                        ORG_RUNNERS,
                        sdk -> SelfHostedRunners.forOrganization(sdk.organization("acme"))
                                .all()
                                .toList()),
                call(
                        "SelfHostedRunners.named(name) for an organization",
                        GET,
                        ORG_RUNNERS,
                        sdk -> SelfHostedRunners.forOrganization(sdk.organization("acme"))
                                .named("build-1")
                                .toList()),
                call(
                        "SelfHostedRunners.find(id) for an organization",
                        GET,
                        ORG_RUNNERS + "/101",
                        sdk -> SelfHostedRunners.forOrganization(sdk.organization("acme"))
                                .find(101L)),
                call(
                        "SelfHostedRunners.applications() for an organization",
                        GET,
                        ORG_RUNNERS + "/downloads",
                        sdk -> SelfHostedRunners.forOrganization(sdk.organization("acme"))
                                .applications()),
                call(
                        "SelfHostedRunners.createRegistrationToken() for an organization",
                        POST,
                        ORG_RUNNERS + "/registration-token",
                        sdk -> SelfHostedRunners.forOrganization(sdk.organization("acme"))
                                .createRegistrationToken()),
                call(
                        "SelfHostedRunners.createRemovalToken() for an organization",
                        POST,
                        ORG_RUNNERS + "/remove-token",
                        sdk -> SelfHostedRunners.forOrganization(sdk.organization("acme"))
                                .createRemovalToken()),
                call(
                        "SelfHostedRunner.refresh() for an organization",
                        GET,
                        ORG_RUNNERS + "/101",
                        sdk -> organizationRunner(sdk).refresh()),
                call(
                        "SelfHostedRunner.addLabels(labels) for an organization",
                        POST,
                        ORG_RUNNERS + "/101/labels",
                        sdk -> organizationRunner(sdk).addLabels("gpu")),
                call(
                        "SelfHostedRunner.replaceLabels(labels) for an organization",
                        PUT,
                        ORG_RUNNERS + "/101/labels",
                        sdk -> organizationRunner(sdk).replaceLabels(List.of("gpu"))),
                call(
                        "SelfHostedRunner.removeLabel(label) for an organization",
                        DELETE,
                        ORG_RUNNERS + "/101/labels/gpu",
                        sdk -> organizationRunner(sdk).removeLabel("gpu")),
                call(
                        "SelfHostedRunner.removeAllLabels() for an organization",
                        DELETE,
                        ORG_RUNNERS + "/101/labels",
                        sdk -> organizationRunner(sdk).removeAllLabels()),
                call(
                        "SelfHostedRunner.delete() for an organization",
                        DELETE,
                        ORG_RUNNERS + "/101",
                        sdk -> organizationRunner(sdk).delete()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheWire_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        call.reach(HTTP);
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
