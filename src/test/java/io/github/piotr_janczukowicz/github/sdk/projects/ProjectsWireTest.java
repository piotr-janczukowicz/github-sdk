package io.github.piotr_janczukowicz.github.sdk.projects;

import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.delete;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.get;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.patch;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.post;
import static org.assertj.core.api.Assertions.assertThatCode;

import io.github.piotr_janczukowicz.github.api.projects.GitHubProjectViewLayout;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.issues.Issue;
import io.github.piotr_janczukowicz.github.sdk.pulls.PullRequest;
import io.github.piotr_janczukowicz.github.sdk.wire.WireCall;
import io.github.piotr_janczukowicz.github.sdk.wire.WireSweep;
import io.github.piotr_janczukowicz.github.sdk.wire.WireTarget;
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
                                sdk -> Projects.forOrganization(sdk.organization("acme"))),
                        rows("user", "/users/octocat/projectsV2", sdk -> Projects.forUser(sdk, "octocat")))
                .flatMap(rows -> rows);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) {
        assertThatCode(() -> WireSweep.run(HTTP, call)).doesNotThrowAnyException();
    }

    private static Stream<WireCall> rows(
            final String scope, final String base, final Function<GitHubSdk, Projects> projects) {
        final String project = base + "/7";
        final Function<GitHubSdk, Project> loaded = sdk -> new Project(projects.apply(sdk), ProjectFixtures.project());
        final Function<GitHubSdk, ProjectItem> item = sdk -> new ProjectItem(loaded.apply(sdk), ProjectFixtures.item());
        return Stream.of(
                get(
                        "Projects.all() for " + scope,
                        base,
                        sdk -> projects.apply(sdk).all().toList()),
                get(
                        "Projects.find(number) for " + scope,
                        project,
                        sdk -> projects.apply(sdk).find(7L)),
                get(
                        "Project.refresh() for " + scope,
                        project,
                        sdk -> loaded.apply(sdk).refresh()),
                get(
                        "Project.items() for " + scope,
                        project + "/items",
                        sdk -> loaded.apply(sdk).items().toList()),
                get(
                        "Project.items(query) for " + scope,
                        project + "/items",
                        sdk -> loaded.apply(sdk).items("is:open").toList()),
                get(
                        "Project.item(id) for " + scope,
                        project + "/items/51",
                        sdk -> loaded.apply(sdk).item(51L)),
                post(
                        "Project.addIssue(issue) for " + scope,
                        project + "/items",
                        sdk -> loaded.apply(sdk)
                                .addIssue(new Issue(WireTarget.repository(sdk), ProjectFixtures.issue()))),
                post(
                        "Project.addPullRequest(pullRequest) for " + scope,
                        project + "/items",
                        sdk -> loaded.apply(sdk)
                                .addPullRequest(
                                        new PullRequest(WireTarget.repository(sdk), ProjectFixtures.pullRequest()))),
                post(
                        "Project.addDraft(title, body) for " + scope,
                        "user".equals(scope) ? "/user/583231/projectsV2/7/drafts" : project + "/drafts",
                        sdk -> loaded.apply(sdk).addDraft("Idea", null)),
                get(
                        "Project.fields() for " + scope,
                        project + "/fields",
                        sdk -> loaded.apply(sdk).fields().toList()),
                get(
                        "Project.field(id) for " + scope,
                        project + "/fields/61",
                        sdk -> loaded.apply(sdk).field(61L)),
                post(
                        "Project.addTextField(name) for " + scope,
                        project + "/fields",
                        sdk -> loaded.apply(sdk).addTextField("Notes")),
                post(
                        "Project.addNumberField(name) for " + scope,
                        project + "/fields",
                        sdk -> loaded.apply(sdk).addNumberField("Points")),
                post(
                        "Project.addDateField(name) for " + scope,
                        project + "/fields",
                        sdk -> loaded.apply(sdk).addDateField("Due")),
                post(
                        "Project.addSingleSelectField(name, options) for " + scope,
                        project + "/fields",
                        sdk -> loaded.apply(sdk).addSingleSelectField("Stage", List.of("Todo", "Done"))),
                post(
                        "Project.createView(name, layout) for " + scope,
                        project + "/views",
                        sdk -> loaded.apply(sdk).createView("Board", GitHubProjectViewLayout.BOARD)),
                patch(
                        "ProjectItem.updateField(fieldId, value) for " + scope,
                        project + "/items/51",
                        sdk -> item.apply(sdk).updateField(61L, "Done")),
                patch(
                        "ProjectItem.clearField(fieldId) for " + scope,
                        project + "/items/51",
                        sdk -> item.apply(sdk).clearField(61L)),
                get(
                        "ProjectItem.refresh() for " + scope,
                        project + "/items/51",
                        sdk -> item.apply(sdk).refresh()),
                delete(
                        "ProjectItem.delete() for " + scope,
                        project + "/items/51",
                        sdk -> item.apply(sdk).delete()),
                get(
                        "ProjectField.refresh() for " + scope,
                        project + "/fields/61",
                        sdk -> new ProjectField(loaded.apply(sdk), ProjectFixtures.field()).refresh()),
                get(
                        "ProjectView.items() for " + scope,
                        project + "/views/3/items",
                        sdk -> new ProjectView(loaded.apply(sdk), ProjectFixtures.view())
                                .items()
                                .toList()));
    }
}
