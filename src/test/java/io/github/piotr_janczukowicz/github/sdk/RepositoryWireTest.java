package io.github.piotr_janczukowicz.github.sdk;

import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.delete;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.get;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.patch;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.post;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.put;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireTarget.REPO;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireTarget.repository;
import static org.assertj.core.api.Assertions.assertThatCode;

import io.github.piotr_janczukowicz.github.api.branches.GitHubListBranchesFilter;
import io.github.piotr_janczukowicz.github.api.collaborators.GitHubListCollaboratorsFilter;
import io.github.piotr_janczukowicz.github.api.commits.GitHubListCommitsFilter;
import io.github.piotr_janczukowicz.github.api.issues.GitHubCreateIssuePayloadBuilder;
import io.github.piotr_janczukowicz.github.api.issues.GitHubCreateIssueTitle;
import io.github.piotr_janczukowicz.github.api.issues.GitHubCreateLabelPayloadBuilder;
import io.github.piotr_janczukowicz.github.api.issues.GitHubCreateMilestonePayloadBuilder;
import io.github.piotr_janczukowicz.github.api.issues.GitHubListIssuesForRepoFilter;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubCreatePullRequestPayloadBuilder;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubListPullRequestsFilter;
import io.github.piotr_janczukowicz.github.api.releases.GitHubCreateReleasePayloadBuilder;
import io.github.piotr_janczukowicz.github.api.releases.GitHubGenerateReleaseNotesPayloadBuilder;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubCreateForkPayloadBuilder;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubCreateRepositoryUsingTemplatePayloadBuilder;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubCreateWebhookPayloadBuilder;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubListForksFilter;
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
class RepositoryWireTest {

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                get("Repository.find()", REPO, sdk -> repository(sdk).find()),
                post(
                        "Repository.createIssue(title)",
                        REPO + "/issues",
                        sdk -> repository(sdk).createIssue("Broken")),
                post(
                        "Repository.createIssue(payload)",
                        REPO + "/issues",
                        sdk -> repository(sdk)
                                .createIssue(GitHubCreateIssuePayloadBuilder.builder()
                                        .title(GitHubCreateIssueTitle.of("Broken"))
                                        .build())),
                get(
                        "Repository.issues()",
                        REPO + "/issues",
                        sdk -> repository(sdk).issues().toList()),
                get(
                        "Repository.issues(filter)",
                        REPO + "/issues",
                        sdk -> repository(sdk)
                                .issues(GitHubListIssuesForRepoFilter.empty())
                                .toList()),
                get(
                        "Repository.issue(number)",
                        REPO + "/issues/5",
                        sdk -> repository(sdk).issue(5)),
                get(
                        "Repository.assignees()",
                        REPO + "/assignees",
                        sdk -> repository(sdk).assignees().toList()),
                get(
                        "Repository.canBeAssigned(login)",
                        REPO + "/assignees/hubot",
                        sdk -> repository(sdk).canBeAssigned("hubot")),
                get(
                        "Repository.pullRequest(number)",
                        REPO + "/pulls/7",
                        sdk -> repository(sdk).pullRequest(7)),
                get(
                        "Repository.pullRequests()",
                        REPO + "/pulls",
                        sdk -> repository(sdk).pullRequests().toList()),
                get(
                        "Repository.pullRequests(filter)",
                        REPO + "/pulls",
                        sdk -> repository(sdk)
                                .pullRequests(GitHubListPullRequestsFilter.empty())
                                .toList()),
                post(
                        "Repository.createPullRequest(payload)",
                        REPO + "/pulls",
                        sdk -> repository(sdk)
                                .createPullRequest(GitHubCreatePullRequestPayloadBuilder.builder()
                                        .title("Add")
                                        .head("feature")
                                        .base("main")
                                        .build())),
                get(
                        "Repository.branch(name)",
                        REPO + "/branches/main",
                        sdk -> repository(sdk).branch("main")),
                get(
                        "Repository.branches()",
                        REPO + "/branches",
                        sdk -> repository(sdk).branches().toList()),
                get(
                        "Repository.branches(filter)",
                        REPO + "/branches",
                        sdk -> repository(sdk)
                                .branches(GitHubListBranchesFilter.empty())
                                .toList()),
                get(
                        "Repository.commit(sha)",
                        REPO + "/commits/abc123",
                        sdk -> repository(sdk).commit("abc123")),
                get(
                        "Repository.commits()",
                        REPO + "/commits",
                        sdk -> repository(sdk).commits().toList()),
                get(
                        "Repository.commits(filter)",
                        REPO + "/commits",
                        sdk -> repository(sdk)
                                .commits(GitHubListCommitsFilter.empty())
                                .toList()),
                get(
                        "Repository.file(path)",
                        REPO + "/contents/docs/a.md",
                        sdk -> repository(sdk).file("docs/a.md")),
                get(
                        "Repository.file(path, ref)",
                        REPO + "/contents/docs/a.md",
                        sdk -> repository(sdk).file("docs/a.md", "main")),
                get(
                        "Repository.writeFile(path, content, message)",
                        REPO + "/contents/docs/a.md",
                        sdk -> repository(sdk).writeFile("docs/a.md", new byte[] {1}, "Add")),
                get(
                        "Repository.writeFile(path, content, message, branch)",
                        REPO + "/contents/docs/a.md",
                        sdk -> repository(sdk).writeFile("docs/a.md", new byte[] {1}, "Add", "main")),
                get(
                        "Repository.release(tagName)",
                        REPO + "/releases/tags/v1",
                        sdk -> repository(sdk).release("v1")),
                get(
                        "Repository.latestRelease()",
                        REPO + "/releases/latest",
                        sdk -> repository(sdk).latestRelease()),
                get(
                        "Repository.releases()",
                        REPO + "/releases",
                        sdk -> repository(sdk).releases().toList()),
                post(
                        "Repository.createRelease(tagName)",
                        REPO + "/releases",
                        sdk -> repository(sdk).createRelease("v1")),
                post(
                        "Repository.createRelease(payload)",
                        REPO + "/releases",
                        sdk -> repository(sdk)
                                .createRelease(GitHubCreateReleasePayloadBuilder.builder()
                                        .tagName("v1")
                                        .build())),
                get(
                        "Repository.releaseAsset(assetId)",
                        REPO + "/releases/assets/9",
                        sdk -> repository(sdk).releaseAsset(9L)),
                post(
                        "Repository.generateReleaseNotes(tagName)",
                        REPO + "/releases/generate-notes",
                        sdk -> repository(sdk).generateReleaseNotes("v2")),
                post(
                        "Repository.generateReleaseNotes(payload)",
                        REPO + "/releases/generate-notes",
                        sdk -> repository(sdk)
                                .generateReleaseNotes(GitHubGenerateReleaseNotesPayloadBuilder.builder()
                                        .tagName("v2")
                                        .build())),
                get(
                        "Repository.tags()",
                        REPO + "/tags",
                        sdk -> repository(sdk).tags().toList()),
                get(
                        "Repository.label(name)",
                        REPO + "/labels/bug",
                        sdk -> repository(sdk).label("bug")),
                get(
                        "Repository.labels()",
                        REPO + "/labels",
                        sdk -> repository(sdk).labels().toList()),
                post(
                        "Repository.createLabel(name, color)",
                        REPO + "/labels",
                        sdk -> repository(sdk).createLabel("bug", "ff0000")),
                post(
                        "Repository.createLabel(payload)",
                        REPO + "/labels",
                        sdk -> repository(sdk)
                                .createLabel(GitHubCreateLabelPayloadBuilder.builder()
                                        .name("bug")
                                        .build())),
                get(
                        "Repository.milestone(number)",
                        REPO + "/milestones/3",
                        sdk -> repository(sdk).milestone(3)),
                get(
                        "Repository.milestones()",
                        REPO + "/milestones",
                        sdk -> repository(sdk).milestones().toList()),
                post(
                        "Repository.createMilestone(title)",
                        REPO + "/milestones",
                        sdk -> repository(sdk).createMilestone("v1")),
                post(
                        "Repository.createMilestone(payload)",
                        REPO + "/milestones",
                        sdk -> repository(sdk)
                                .createMilestone(GitHubCreateMilestonePayloadBuilder.builder()
                                        .title("v1")
                                        .build())),
                get(
                        "Repository.webhook(id)",
                        REPO + "/hooks/5",
                        sdk -> repository(sdk).webhook(5L)),
                get(
                        "Repository.webhooks()",
                        REPO + "/hooks",
                        sdk -> repository(sdk).webhooks().toList()),
                post(
                        "Repository.createWebhook(payloadUrl, events)",
                        REPO + "/hooks",
                        sdk -> repository(sdk).createWebhook("https://example.com/hook", List.of("push"))),
                post(
                        "Repository.createWebhook(payload)",
                        REPO + "/hooks",
                        sdk -> repository(sdk)
                                .createWebhook(GitHubCreateWebhookPayloadBuilder.builder()
                                        .name("web")
                                        .events(List.of("push"))
                                        .build())),
                get(
                        "Repository.collaborators()",
                        REPO + "/collaborators",
                        sdk -> repository(sdk).collaborators().toList()),
                get(
                        "Repository.collaborators(filter)",
                        REPO + "/collaborators",
                        sdk -> repository(sdk)
                                .collaborators(GitHubListCollaboratorsFilter.empty())
                                .toList()),
                get(
                        "Repository.isCollaborator(login)",
                        REPO + "/collaborators/hubot",
                        sdk -> repository(sdk).isCollaborator("hubot")),
                get(
                        "Repository.collaboratorPermission(login)",
                        REPO + "/collaborators/hubot/permission",
                        sdk -> repository(sdk).collaboratorPermission("hubot")),
                put(
                        "Repository.addCollaborator(login)",
                        REPO + "/collaborators/hubot",
                        sdk -> repository(sdk).addCollaborator("hubot")),
                put(
                        "Repository.addCollaborator(login, permission)",
                        REPO + "/collaborators/hubot",
                        sdk -> repository(sdk).addCollaborator("hubot", "push")),
                get(
                        "Repository.invitations()",
                        REPO + "/invitations",
                        sdk -> repository(sdk).invitations().toList()),
                put(
                        "Repository.star()",
                        "/user/starred/octocat/hello-world",
                        sdk -> repository(sdk).star()),
                delete(
                        "Repository.unstar()",
                        "/user/starred/octocat/hello-world",
                        sdk -> repository(sdk).unstar()),
                get(
                        "Repository.isStarred()",
                        "/user/starred/octocat/hello-world",
                        sdk -> repository(sdk).isStarred()),
                get(
                        "Repository.stargazers()",
                        REPO + "/stargazers",
                        sdk -> repository(sdk).stargazers().toList()),
                get(
                        "Repository.watchers()",
                        REPO + "/subscribers",
                        sdk -> repository(sdk).watchers().toList()),
                get(
                        "Repository.subscription()",
                        REPO + "/subscription",
                        sdk -> repository(sdk).subscription()),
                put(
                        "Repository.watch()",
                        REPO + "/subscription",
                        sdk -> repository(sdk).watch()),
                put(
                        "Repository.ignore()",
                        REPO + "/subscription",
                        sdk -> repository(sdk).ignore()),
                delete(
                        "Repository.unwatch()",
                        REPO + "/subscription",
                        sdk -> repository(sdk).unwatch()),
                get(
                        "Repository.forks()",
                        REPO + "/forks",
                        sdk -> repository(sdk).forks().toList()),
                get(
                        "Repository.forks(filter)",
                        REPO + "/forks",
                        sdk -> repository(sdk)
                                .forks(GitHubListForksFilter.empty())
                                .toList()),
                post(
                        "Repository.fork()",
                        REPO + "/forks",
                        sdk -> repository(sdk).fork()),
                post(
                        "Repository.fork(payload)",
                        REPO + "/forks",
                        sdk -> repository(sdk)
                                .fork(GitHubCreateForkPayloadBuilder.builder().build())),
                patch(
                        "Repository.update().send()",
                        REPO,
                        sdk -> repository(sdk).update().description("New").send()),
                patch("Repository.archive()", REPO, sdk -> repository(sdk).archive()),
                delete("Repository.delete()", REPO, sdk -> repository(sdk).delete()),
                post(
                        "Repository.transfer(newOwner)",
                        REPO + "/transfer",
                        sdk -> repository(sdk).transfer("acme")),
                post(
                        "Repository.transfer(newOwner, newName)",
                        REPO + "/transfer",
                        sdk -> repository(sdk).transfer("acme", "renamed")),
                get(
                        "Repository.topics()",
                        REPO + "/topics",
                        sdk -> repository(sdk).topics()),
                put(
                        "Repository.replaceTopics(topics)",
                        REPO + "/topics",
                        sdk -> repository(sdk).replaceTopics(List.of("java"))),
                get(
                        "Repository.languages()",
                        REPO + "/languages",
                        sdk -> repository(sdk).languages()),
                get(
                        "Repository.contributors()",
                        REPO + "/contributors",
                        sdk -> repository(sdk).contributors().toList()),
                post(
                        "Repository.dispatchEvent(eventType)",
                        REPO + "/dispatches",
                        sdk -> repository(sdk).dispatchEvent("deploy")),
                post(
                        "Repository.dispatchEvent(eventType, clientPayload)",
                        REPO + "/dispatches",
                        sdk -> repository(sdk).dispatchEvent("deploy", Map.of("key", "value"))),
                post(
                        "Repository.createFromTemplate(newOwner, newName)",
                        REPO + "/generate",
                        sdk -> repository(sdk).createFromTemplate("acme", "from-template")),
                post(
                        "Repository.createFromTemplate(payload)",
                        REPO + "/generate",
                        sdk -> repository(sdk)
                                .createFromTemplate(GitHubCreateRepositoryUsingTemplatePayloadBuilder.builder()
                                        .owner("acme")
                                        .name("from-template")
                                        .build())));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) {
        assertThatCode(() -> WireSweep.run(HTTP, call)).doesNotThrowAnyException();
    }
}
