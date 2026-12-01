package io.github.piotr_janczukowicz.github.sdk.issues;

import static io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall.REPO;
import static io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall.call;
import static io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall.repository;
import static io.github.piotr_janczukowicz.http.HttpMethod.DELETE;
import static io.github.piotr_janczukowicz.http.HttpMethod.GET;
import static io.github.piotr_janczukowicz.http.HttpMethod.PATCH;
import static io.github.piotr_janczukowicz.http.HttpMethod.POST;
import static io.github.piotr_janczukowicz.http.HttpMethod.PUT;

import io.github.piotr_janczukowicz.github.api.reactions.GitHubReactionContent;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.fixtures.IssuesFixtures;
import io.github.piotr_janczukowicz.github.sdk.fixtures.RepositoryContentFixtures;
import io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@IntegrationTest
class IssueWireTest {

    private static final String ISSUE = REPO + "/issues/42";
    private static final String COMMENT = REPO + "/issues/comments/2002";
    private static final String LABEL = REPO + "/labels/bug";
    private static final String MILESTONE = REPO + "/milestones/3";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                call(
                        "Issue.addLabels(names)",
                        POST,
                        ISSUE + "/labels",
                        sdk -> issue(sdk).addLabels("bug")),
                call(
                        "Issue.replaceLabels(names)",
                        PUT,
                        ISSUE + "/labels",
                        sdk -> issue(sdk).replaceLabels(List.of("bug"))),
                call(
                        "Issue.removeLabel(name)",
                        DELETE,
                        ISSUE + "/labels/bug",
                        sdk -> issue(sdk).removeLabel("bug")),
                call(
                        "Issue.assign(logins)",
                        POST,
                        ISSUE + "/assignees",
                        sdk -> issue(sdk).assign("hubot")),
                call(
                        "Issue.unassign(logins)",
                        DELETE,
                        ISSUE + "/assignees",
                        sdk -> issue(sdk).unassign("hubot")),
                call("Issue.lock()", PUT, ISSUE + "/lock", sdk -> issue(sdk).lock()),
                call(
                        "Issue.unlock()",
                        DELETE,
                        ISSUE + "/lock",
                        sdk -> issue(sdk).unlock()),
                call("Issue.close()", PATCH, ISSUE, sdk -> issue(sdk).close()),
                call("Issue.reopen()", PATCH, ISSUE, sdk -> issue(sdk).reopen()),
                call(
                        "Issue.comment(body)",
                        POST,
                        ISSUE + "/comments",
                        sdk -> issue(sdk).comment("Hi")),
                call(
                        "Issue.comments()",
                        GET,
                        ISSUE + "/comments",
                        sdk -> issue(sdk).comments().toList()),
                call(
                        "Issue.update().send()",
                        PATCH,
                        ISSUE,
                        sdk -> issue(sdk).update().title("New").send()),
                call(
                        "Issue.update().clearMilestone().send()",
                        PATCH,
                        ISSUE,
                        sdk -> issue(sdk).update().clearMilestone().send()),
                call(
                        "Issue.update().milestone(number).send()",
                        PATCH,
                        ISSUE,
                        sdk -> issue(sdk).update().milestone(3).send()),
                call(
                        "Issue.update().labels(names).assignees(logins).send()",
                        PATCH,
                        ISSUE,
                        sdk -> issue(sdk)
                                .update()
                                .labels(List.of("bug"))
                                .assignees(List.of("hubot"))
                                .send()),
                call("Issue.refresh()", GET, ISSUE, sdk -> issue(sdk).refresh()),
                call(
                        "Issue.react(content)",
                        POST,
                        ISSUE + "/reactions",
                        sdk -> issue(sdk).react(GitHubReactionContent.HEART)),
                call(
                        "Issue.reactions()",
                        GET,
                        ISSUE + "/reactions",
                        sdk -> issue(sdk).reactions().toList()),
                call(
                        "Issue.events()",
                        GET,
                        ISSUE + "/events",
                        sdk -> issue(sdk).events().toList()),
                call(
                        "Issue.timeline()",
                        GET,
                        ISSUE + "/timeline",
                        sdk -> issue(sdk).timeline().toList()),
                call("Issue.parent()", GET, ISSUE + "/parent", sdk -> issue(sdk).parent()),
                call(
                        "Issue.subIssues()",
                        GET,
                        ISSUE + "/sub_issues",
                        sdk -> issue(sdk).subIssues().toList()),
                call(
                        "Issue.addSubIssue(child)",
                        POST,
                        ISSUE + "/sub_issues",
                        sdk -> issue(sdk).addSubIssue(issue(sdk))),
                call(
                        "Issue.addSubIssue(child, replaceParent)",
                        POST,
                        ISSUE + "/sub_issues",
                        sdk -> issue(sdk).addSubIssue(issue(sdk), true)),
                call(
                        "Issue.removeSubIssue(child)",
                        DELETE,
                        ISSUE + "/sub_issue",
                        sdk -> issue(sdk).removeSubIssue(issue(sdk))),
                call(
                        "Issue.moveSubIssueAfter(child, other)",
                        PATCH,
                        ISSUE + "/sub_issues/priority",
                        sdk -> issue(sdk).moveSubIssueAfter(issue(sdk), issue(sdk))),
                call(
                        "Issue.moveSubIssueBefore(child, other)",
                        PATCH,
                        ISSUE + "/sub_issues/priority",
                        sdk -> issue(sdk).moveSubIssueBefore(issue(sdk), issue(sdk))),
                call(
                        "Issue.blockedBy()",
                        GET,
                        ISSUE + "/dependencies/blocked_by",
                        sdk -> issue(sdk).blockedBy().toList()),
                call(
                        "Issue.blocking()",
                        GET,
                        ISSUE + "/dependencies/blocking",
                        sdk -> issue(sdk).blocking().toList()),
                call(
                        "Issue.addBlockedBy(blocker)",
                        POST,
                        ISSUE + "/dependencies/blocked_by",
                        sdk -> issue(sdk).addBlockedBy(issue(sdk))),
                call(
                        "Issue.removeBlockedBy(blocker)",
                        DELETE,
                        ISSUE + "/dependencies/blocked_by/1001",
                        sdk -> issue(sdk).removeBlockedBy(issue(sdk))),
                call(
                        "IssueComment.update(body)",
                        PATCH,
                        COMMENT,
                        sdk -> comment(sdk).update("Edited")),
                call(
                        "IssueComment.delete()",
                        DELETE,
                        COMMENT,
                        sdk -> comment(sdk).delete()),
                call("IssueComment.refresh()", GET, COMMENT, sdk -> comment(sdk).refresh()),
                call(
                        "IssueComment.react(content)",
                        POST,
                        COMMENT + "/reactions",
                        sdk -> comment(sdk).react(GitHubReactionContent.HEART)),
                call(
                        "IssueComment.reactions()",
                        GET,
                        COMMENT + "/reactions",
                        sdk -> comment(sdk).reactions().toList()),
                call(
                        "IssueComment.pin()",
                        PUT,
                        COMMENT + "/pin",
                        sdk -> comment(sdk).pin()),
                call(
                        "IssueComment.unpin()",
                        DELETE,
                        COMMENT + "/pin",
                        sdk -> comment(sdk).unpin()),
                call("Label.delete()", DELETE, LABEL, sdk -> label(sdk).delete()),
                call(
                        "Label.update().send()",
                        PATCH,
                        LABEL,
                        sdk -> label(sdk).update().color("00ff00").send()),
                call("Label.refresh()", GET, LABEL, sdk -> label(sdk).refresh()),
                call(
                        "Milestone.delete()",
                        DELETE,
                        MILESTONE,
                        sdk -> milestone(sdk).delete()),
                call(
                        "Milestone.update().send()",
                        PATCH,
                        MILESTONE,
                        sdk -> milestone(sdk).update().title("v2").send()),
                call(
                        "Milestone.close()",
                        PATCH,
                        MILESTONE,
                        sdk -> milestone(sdk).close()),
                call(
                        "Milestone.reopen()",
                        PATCH,
                        MILESTONE,
                        sdk -> milestone(sdk).reopen()),
                call(
                        "Milestone.refresh()",
                        GET,
                        MILESTONE,
                        sdk -> milestone(sdk).refresh()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheWire_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        call.reach(HTTP);
    }

    private static Issue issue(final GitHubSdk sdk) {
        return new Issue(repository(sdk), IssuesFixtures.issue());
    }

    private static IssueComment comment(final GitHubSdk sdk) {
        return new IssueComment(issue(sdk), IssuesFixtures.issueComment());
    }

    private static Label label(final GitHubSdk sdk) {
        return new Label(repository(sdk), RepositoryContentFixtures.label());
    }

    private static Milestone milestone(final GitHubSdk sdk) {
        return new Milestone(repository(sdk), RepositoryContentFixtures.milestone());
    }
}
