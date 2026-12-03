package io.github.piotr_janczukowicz.github.sdk;

import static io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall.REPO;
import static io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall.call;
import static io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall.repository;
import static io.github.piotr_janczukowicz.http.HttpMethod.DELETE;
import static io.github.piotr_janczukowicz.http.HttpMethod.GET;
import static io.github.piotr_janczukowicz.http.HttpMethod.PATCH;
import static io.github.piotr_janczukowicz.http.HttpMethod.POST;
import static io.github.piotr_janczukowicz.http.HttpMethod.PUT;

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
import io.github.piotr_janczukowicz.github.sdk.collaborators.RepositoryPermission;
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
class RepositoryWireTest {

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                call("Repository.find()", GET, REPO, sdk -> repository(sdk).find()),
                call(
                        "Repository.createIssue(title)",
                        POST,
                        REPO + "/issues",
                        sdk -> repository(sdk).createIssue("Broken")),
                call(
                        "Repository.createIssue(payload)",
                        POST,
                        REPO + "/issues",
                        sdk -> repository(sdk)
                                .createIssue(GitHubCreateIssuePayloadBuilder.builder()
                                        .title(GitHubCreateIssueTitle.of("Broken"))
                                        .build())),
                call(
                        "Repository.issues()",
                        GET,
                        REPO + "/issues",
                        sdk -> repository(sdk).issues().toList()),
                call(
                        "Repository.issues(filter)",
                        GET,
                        REPO + "/issues",
                        sdk -> repository(sdk)
                                .issues(GitHubListIssuesForRepoFilter.empty())
                                .toList()),
                call(
                        "Repository.issue(number)",
                        GET,
                        REPO + "/issues/5",
                        sdk -> repository(sdk).issue(5)),
                call(
                        "Repository.assignees()",
                        GET,
                        REPO + "/assignees",
                        sdk -> repository(sdk).assignees().toList()),
                call(
                        "Repository.canBeAssigned(login)",
                        GET,
                        REPO + "/assignees/hubot",
                        sdk -> repository(sdk).canBeAssigned("hubot")),
                call(
                        "Repository.pullRequest(number)",
                        GET,
                        REPO + "/pulls/7",
                        sdk -> repository(sdk).pullRequest(7)),
                call(
                        "Repository.pullRequests()",
                        GET,
                        REPO + "/pulls",
                        sdk -> repository(sdk).pullRequests().toList()),
                call(
                        "Repository.pullRequests(filter)",
                        GET,
                        REPO + "/pulls",
                        sdk -> repository(sdk)
                                .pullRequests(GitHubListPullRequestsFilter.empty())
                                .toList()),
                call(
                        "Repository.createPullRequest(payload)",
                        POST,
                        REPO + "/pulls",
                        sdk -> repository(sdk)
                                .createPullRequest(GitHubCreatePullRequestPayloadBuilder.builder()
                                        .title("Add")
                                        .head("feature")
                                        .base("main")
                                        .build())),
                call(
                        "Repository.branch(name)",
                        GET,
                        REPO + "/branches/main",
                        sdk -> repository(sdk).branch("main")),
                call(
                        "Repository.branches()",
                        GET,
                        REPO + "/branches",
                        sdk -> repository(sdk).branches().toList()),
                call(
                        "Repository.branches(filter)",
                        GET,
                        REPO + "/branches",
                        sdk -> repository(sdk)
                                .branches(GitHubListBranchesFilter.empty())
                                .toList()),
                call(
                        "Repository.commit(sha)",
                        GET,
                        REPO + "/commits/abc123",
                        sdk -> repository(sdk).commit("abc123")),
                call(
                        "Repository.commits()",
                        GET,
                        REPO + "/commits",
                        sdk -> repository(sdk).commits().toList()),
                call(
                        "Repository.commits(filter)",
                        GET,
                        REPO + "/commits",
                        sdk -> repository(sdk)
                                .commits(GitHubListCommitsFilter.empty())
                                .toList()),
                call(
                        "Repository.file(path)",
                        GET,
                        REPO + "/contents/docs/a.md",
                        sdk -> repository(sdk).file("docs/a.md")),
                call(
                        "Repository.file(path, ref)",
                        GET,
                        REPO + "/contents/docs/a.md",
                        sdk -> repository(sdk).file("docs/a.md", "main")),
                call(
                        "Repository.writeFile(path, content, message)",
                        GET,
                        REPO + "/contents/docs/a.md",
                        sdk -> repository(sdk).writeFile("docs/a.md", new byte[] {1}, "Add")),
                call(
                        "Repository.writeFile(path, content, message, branch)",
                        GET,
                        REPO + "/contents/docs/a.md",
                        sdk -> repository(sdk).writeFile("docs/a.md", new byte[] {1}, "Add", "main")),
                call(
                        "Repository.release(tagName)",
                        GET,
                        REPO + "/releases/tags/v1",
                        sdk -> repository(sdk).release("v1")),
                call(
                        "Repository.latestRelease()",
                        GET,
                        REPO + "/releases/latest",
                        sdk -> repository(sdk).latestRelease()),
                call(
                        "Repository.releases()",
                        GET,
                        REPO + "/releases",
                        sdk -> repository(sdk).releases().toList()),
                call(
                        "Repository.createRelease(tagName)",
                        POST,
                        REPO + "/releases",
                        sdk -> repository(sdk).createRelease("v1")),
                call(
                        "Repository.createRelease(payload)",
                        POST,
                        REPO + "/releases",
                        sdk -> repository(sdk)
                                .createRelease(GitHubCreateReleasePayloadBuilder.builder()
                                        .tagName("v1")
                                        .build())),
                call(
                        "Repository.releaseAsset(assetId)",
                        GET,
                        REPO + "/releases/assets/9",
                        sdk -> repository(sdk).releaseAsset(9L)),
                call(
                        "Repository.generateReleaseNotes(tagName)",
                        POST,
                        REPO + "/releases/generate-notes",
                        sdk -> repository(sdk).generateReleaseNotes("v2")),
                call(
                        "Repository.generateReleaseNotes(payload)",
                        POST,
                        REPO + "/releases/generate-notes",
                        sdk -> repository(sdk)
                                .generateReleaseNotes(GitHubGenerateReleaseNotesPayloadBuilder.builder()
                                        .tagName("v2")
                                        .build())),
                call(
                        "Repository.tags()",
                        GET,
                        REPO + "/tags",
                        sdk -> repository(sdk).tags().toList()),
                call(
                        "Repository.label(name)",
                        GET,
                        REPO + "/labels/bug",
                        sdk -> repository(sdk).label("bug")),
                call(
                        "Repository.labels()",
                        GET,
                        REPO + "/labels",
                        sdk -> repository(sdk).labels().toList()),
                call(
                        "Repository.createLabel(name, color)",
                        POST,
                        REPO + "/labels",
                        sdk -> repository(sdk).createLabel("bug", "ff0000")),
                call(
                        "Repository.createLabel(payload)",
                        POST,
                        REPO + "/labels",
                        sdk -> repository(sdk)
                                .createLabel(GitHubCreateLabelPayloadBuilder.builder()
                                        .name("bug")
                                        .build())),
                call(
                        "Repository.milestone(number)",
                        GET,
                        REPO + "/milestones/3",
                        sdk -> repository(sdk).milestone(3)),
                call(
                        "Repository.milestones()",
                        GET,
                        REPO + "/milestones",
                        sdk -> repository(sdk).milestones().toList()),
                call(
                        "Repository.createMilestone(title)",
                        POST,
                        REPO + "/milestones",
                        sdk -> repository(sdk).createMilestone("v1")),
                call(
                        "Repository.createMilestone(payload)",
                        POST,
                        REPO + "/milestones",
                        sdk -> repository(sdk)
                                .createMilestone(GitHubCreateMilestonePayloadBuilder.builder()
                                        .title("v1")
                                        .build())),
                call(
                        "Repository.webhook(id)",
                        GET,
                        REPO + "/hooks/5",
                        sdk -> repository(sdk).webhook(5L)),
                call(
                        "Repository.webhooks()",
                        GET,
                        REPO + "/hooks",
                        sdk -> repository(sdk).webhooks().toList()),
                call(
                        "Repository.createWebhook(payloadUrl, events)",
                        POST,
                        REPO + "/hooks",
                        sdk -> repository(sdk).createWebhook("https://example.com/hook", List.of("push"))),
                call(
                        "Repository.createWebhook(payload)",
                        POST,
                        REPO + "/hooks",
                        sdk -> repository(sdk)
                                .createWebhook(GitHubCreateWebhookPayloadBuilder.builder()
                                        .name("web")
                                        .events(List.of("push"))
                                        .build())),
                call(
                        "Repository.collaborators()",
                        GET,
                        REPO + "/collaborators",
                        sdk -> repository(sdk).collaborators().toList()),
                call(
                        "Repository.collaborators(filter)",
                        GET,
                        REPO + "/collaborators",
                        sdk -> repository(sdk)
                                .collaborators(GitHubListCollaboratorsFilter.empty())
                                .toList()),
                call(
                        "Repository.isCollaborator(login)",
                        GET,
                        REPO + "/collaborators/hubot",
                        sdk -> repository(sdk).isCollaborator("hubot")),
                call(
                        "Repository.collaboratorPermission(login)",
                        GET,
                        REPO + "/collaborators/hubot/permission",
                        sdk -> repository(sdk).collaboratorPermission("hubot")),
                call(
                        "Repository.addCollaborator(login)",
                        PUT,
                        REPO + "/collaborators/hubot",
                        sdk -> repository(sdk).addCollaborator("hubot")),
                call(
                        "Repository.addCollaborator(login, permission)",
                        PUT,
                        REPO + "/collaborators/hubot",
                        sdk -> repository(sdk).addCollaborator("hubot", RepositoryPermission.PUSH)),
                call(
                        "Repository.invitations()",
                        GET,
                        REPO + "/invitations",
                        sdk -> repository(sdk).invitations().toList()),
                call(
                        "Repository.star()",
                        PUT,
                        "/user/starred/octocat/hello-world",
                        sdk -> repository(sdk).star()),
                call(
                        "Repository.unstar()",
                        DELETE,
                        "/user/starred/octocat/hello-world",
                        sdk -> repository(sdk).unstar()),
                call(
                        "Repository.isStarred()",
                        GET,
                        "/user/starred/octocat/hello-world",
                        sdk -> repository(sdk).isStarred()),
                call(
                        "Repository.stargazers()",
                        GET,
                        REPO + "/stargazers",
                        sdk -> repository(sdk).stargazers().toList()),
                call(
                        "Repository.watchers()",
                        GET,
                        REPO + "/subscribers",
                        sdk -> repository(sdk).watchers().toList()),
                call(
                        "Repository.subscription()",
                        GET,
                        REPO + "/subscription",
                        sdk -> repository(sdk).subscription()),
                call(
                        "Repository.watch()",
                        PUT,
                        REPO + "/subscription",
                        sdk -> repository(sdk).watch()),
                call(
                        "Repository.ignore()",
                        PUT,
                        REPO + "/subscription",
                        sdk -> repository(sdk).ignore()),
                call(
                        "Repository.unwatch()",
                        DELETE,
                        REPO + "/subscription",
                        sdk -> repository(sdk).unwatch()),
                call(
                        "Repository.forks()",
                        GET,
                        REPO + "/forks",
                        sdk -> repository(sdk).forks().toList()),
                call(
                        "Repository.forks(filter)",
                        GET,
                        REPO + "/forks",
                        sdk -> repository(sdk)
                                .forks(GitHubListForksFilter.empty())
                                .toList()),
                call(
                        "Repository.fork()",
                        POST,
                        REPO + "/forks",
                        sdk -> repository(sdk).fork()),
                call(
                        "Repository.fork(payload)",
                        POST,
                        REPO + "/forks",
                        sdk -> repository(sdk)
                                .fork(GitHubCreateForkPayloadBuilder.builder().build())),
                call(
                        "Repository.update().send()",
                        PATCH,
                        REPO,
                        sdk -> repository(sdk).update().description("New").send()),
                call("Repository.archive()", PATCH, REPO, sdk -> repository(sdk).archive()),
                call("Repository.delete()", DELETE, REPO, sdk -> repository(sdk).delete()),
                call(
                        "Repository.transfer(newOwner)",
                        POST,
                        REPO + "/transfer",
                        sdk -> repository(sdk).transfer("acme")),
                call(
                        "Repository.transfer(newOwner, newName)",
                        POST,
                        REPO + "/transfer",
                        sdk -> repository(sdk).transfer("acme", "renamed")),
                call(
                        "Repository.topics()",
                        GET,
                        REPO + "/topics",
                        sdk -> repository(sdk).topics()),
                call(
                        "Repository.replaceTopics(topics)",
                        PUT,
                        REPO + "/topics",
                        sdk -> repository(sdk).replaceTopics(List.of("java"))),
                call(
                        "Repository.languages()",
                        GET,
                        REPO + "/languages",
                        sdk -> repository(sdk).languages()),
                call(
                        "Repository.contributors()",
                        GET,
                        REPO + "/contributors",
                        sdk -> repository(sdk).contributors().toList()),
                call(
                        "Repository.dispatchEvent(eventType)",
                        POST,
                        REPO + "/dispatches",
                        sdk -> repository(sdk).dispatchEvent("deploy")),
                call(
                        "Repository.dispatchEvent(eventType, clientPayload)",
                        POST,
                        REPO + "/dispatches",
                        sdk -> repository(sdk).dispatchEvent("deploy", Map.of("key", "value"))),
                call(
                        "Repository.createFromTemplate(newOwner, newName)",
                        POST,
                        REPO + "/generate",
                        sdk -> repository(sdk).createFromTemplate("acme", "from-template")),
                call(
                        "Repository.createFromTemplate(payload)",
                        POST,
                        REPO + "/generate",
                        sdk -> repository(sdk)
                                .createFromTemplate(GitHubCreateRepositoryUsingTemplatePayloadBuilder.builder()
                                        .owner("acme")
                                        .name("from-template")
                                        .build())));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheWire_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        call.reach(HTTP);
    }
}
