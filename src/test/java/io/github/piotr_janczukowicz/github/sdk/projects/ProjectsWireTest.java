package io.github.piotr_janczukowicz.github.sdk.projects;

import static io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall.call;
import static io.github.piotr_janczukowicz.http.HttpMethod.DELETE;
import static io.github.piotr_janczukowicz.http.HttpMethod.GET;
import static io.github.piotr_janczukowicz.http.HttpMethod.PATCH;
import static io.github.piotr_janczukowicz.http.HttpMethod.POST;

import io.github.piotr_janczukowicz.github.api.projects.GitHubProjectViewLayout;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.fixtures.IssuesFixtures;
import io.github.piotr_janczukowicz.github.sdk.fixtures.ProjectFixtures;
import io.github.piotr_janczukowicz.github.sdk.fixtures.PullRequestsFixtures;
import io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall;
import io.github.piotr_janczukowicz.github.sdk.internal.Internals;
import io.github.piotr_janczukowicz.github.sdk.issues.Issue;
import io.github.piotr_janczukowicz.github.sdk.pulls.PullRequest;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@IntegrationTest
class ProjectsWireTest {

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                        rows(
                                "organization",
                                "/orgs/acme/projectsV2",
                                sdk -> Projects.forOrganization(sdk.organization("acme")),
                                sdk -> new OrganizationProjectGateway(Internals.github(sdk), "acme")),
                        rows(
                                "user",
                                "/users/octocat/projectsV2",
                                sdk -> Projects.forUser(sdk, "octocat"),
                                sdk -> new UserProjectGateway(Internals.github(sdk), "octocat")))
                .flatMap(rows -> rows);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheWire_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        call.reach(HTTP);
    }

    private static Stream<WireCall> rows(
            final String scope,
            final String base,
            final Function<GitHubSdk, Projects> projects,
            final Function<GitHubSdk, ProjectGateway> gateway) {
        final String project = base + "/7";
        final Function<GitHubSdk, Project> loaded = sdk -> new Project(gateway.apply(sdk), ProjectFixtures.project());
        final Function<GitHubSdk, ProjectItem> item = sdk -> new ProjectItem(loaded.apply(sdk), ProjectFixtures.item());
        return Stream.of(
                call(
                        "Projects.all() for " + scope,
                        GET,
                        base,
                        sdk -> projects.apply(sdk).all().toList()),
                call(
                        "Projects.find(number) for " + scope,
                        GET,
                        project,
                        sdk -> projects.apply(sdk).find(7L)),
                call(
                        "Project.refresh() for " + scope,
                        GET,
                        project,
                        sdk -> loaded.apply(sdk).refresh()),
                call(
                        "Project.items() for " + scope,
                        GET,
                        project + "/items",
                        sdk -> loaded.apply(sdk).items().toList()),
                call(
                        "Project.items(query) for " + scope,
                        GET,
                        project + "/items",
                        sdk -> loaded.apply(sdk).items("is:open").toList()),
                call(
                        "Project.item(id) for " + scope,
                        GET,
                        project + "/items/51",
                        sdk -> loaded.apply(sdk).item(51L)),
                call(
                        "Project.addIssue(issue) for " + scope,
                        POST,
                        project + "/items",
                        sdk -> loaded.apply(sdk).addIssue(new Issue(WireCall.repository(sdk), IssuesFixtures.issue()))),
                call(
                        "Project.addPullRequest(pullRequest) for " + scope,
                        POST,
                        project + "/items",
                        sdk -> loaded.apply(sdk)
                                .addPullRequest(
                                        new PullRequest(WireCall.repository(sdk), PullRequestsFixtures.pullRequest()))),
                call(
                        "Project.addDraft(title, body) for " + scope,
                        POST,
                        "user".equals(scope) ? "/user/583231/projectsV2/7/drafts" : project + "/drafts",
                        sdk -> loaded.apply(sdk).addDraft("Idea", null)),
                call(
                        "Project.fields() for " + scope,
                        GET,
                        project + "/fields",
                        sdk -> loaded.apply(sdk).fields().toList()),
                call(
                        "Project.field(id) for " + scope,
                        GET,
                        project + "/fields/61",
                        sdk -> loaded.apply(sdk).field(61L)),
                call(
                        "Project.addTextField(name) for " + scope,
                        POST,
                        project + "/fields",
                        sdk -> loaded.apply(sdk).addTextField("Notes")),
                call(
                        "Project.addNumberField(name) for " + scope,
                        POST,
                        project + "/fields",
                        sdk -> loaded.apply(sdk).addNumberField("Points")),
                call(
                        "Project.addDateField(name) for " + scope,
                        POST,
                        project + "/fields",
                        sdk -> loaded.apply(sdk).addDateField("Due")),
                call(
                        "Project.addSingleSelectField(name, options) for " + scope,
                        POST,
                        project + "/fields",
                        sdk -> loaded.apply(sdk).addSingleSelectField("Stage", List.of("Todo", "Done"))),
                call(
                        "Project.createView(name, layout) for " + scope,
                        POST,
                        project + "/views",
                        sdk -> loaded.apply(sdk).createView("Board", GitHubProjectViewLayout.BOARD)),
                call(
                        "ProjectItem.updateField(fieldId, value) for " + scope,
                        PATCH,
                        project + "/items/51",
                        sdk -> item.apply(sdk).updateField(61L, "Done")),
                call(
                        "ProjectItem.clearField(fieldId) for " + scope,
                        PATCH,
                        project + "/items/51",
                        sdk -> item.apply(sdk).clearField(61L)),
                call(
                        "ProjectItem.refresh() for " + scope,
                        GET,
                        project + "/items/51",
                        sdk -> item.apply(sdk).refresh()),
                call(
                        "ProjectItem.delete() for " + scope,
                        DELETE,
                        project + "/items/51",
                        sdk -> item.apply(sdk).delete()),
                call(
                        "ProjectField.refresh() for " + scope,
                        GET,
                        project + "/fields/61",
                        sdk -> new ProjectField(loaded.apply(sdk), ProjectFixtures.field()).refresh()),
                call(
                        "ProjectView.items() for " + scope,
                        GET,
                        project + "/views/3/items",
                        sdk -> new ProjectView(loaded.apply(sdk), ProjectFixtures.view())
                                .items()
                                .toList()));
    }
}
