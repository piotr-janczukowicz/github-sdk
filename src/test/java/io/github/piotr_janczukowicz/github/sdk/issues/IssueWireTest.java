package io.github.piotr_janczukowicz.github.sdk.issues;

import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.delete;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.get;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.patch;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.post;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.put;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireTarget.REPO;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireTarget.repository;
import static org.assertj.core.api.Assertions.assertThatCode;

import io.github.piotr_janczukowicz.github.api.reactions.GitHubReactionContent;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.wire.WireCall;
import io.github.piotr_janczukowicz.github.sdk.wire.WireSweep;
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
                post(
                        "Issue.addLabels(names)",
                        ISSUE + "/labels",
                        sdk -> issue(sdk).addLabels("bug")),
                put(
                        "Issue.replaceLabels(names)",
                        ISSUE + "/labels",
                        sdk -> issue(sdk).replaceLabels(List.of("bug"))),
                delete(
                        "Issue.removeLabel(name)",
                        ISSUE + "/labels/bug",
                        sdk -> issue(sdk).removeLabel("bug")),
                post(
                        "Issue.assign(logins)",
                        ISSUE + "/assignees",
                        sdk -> issue(sdk).assign("hubot")),
                delete(
                        "Issue.unassign(logins)",
                        ISSUE + "/assignees",
                        sdk -> issue(sdk).unassign("hubot")),
                put("Issue.lock()", ISSUE + "/lock", sdk -> issue(sdk).lock()),
                delete("Issue.unlock()", ISSUE + "/lock", sdk -> issue(sdk).unlock()),
                patch("Issue.close()", ISSUE, sdk -> issue(sdk).close()),
                patch("Issue.reopen()", ISSUE, sdk -> issue(sdk).reopen()),
                post(
                        "Issue.comment(body)",
                        ISSUE + "/comments",
                        sdk -> issue(sdk).comment("Hi")),
                get(
                        "Issue.comments()",
                        ISSUE + "/comments",
                        sdk -> issue(sdk).comments().toList()),
                patch(
                        "Issue.update().send()",
                        ISSUE,
                        sdk -> issue(sdk).update().title("New").send()),
                patch(
                        "Issue.update().clearMilestone().send()",
                        ISSUE,
                        sdk -> issue(sdk).update().clearMilestone().send()),
                patch(
                        "Issue.update().milestone(number).send()",
                        ISSUE,
                        sdk -> issue(sdk).update().milestone(3).send()),
                patch(
                        "Issue.update().labels(names).assignees(logins).send()",
                        ISSUE,
                        sdk -> issue(sdk)
                                .update()
                                .labels(List.of("bug"))
                                .assignees(List.of("hubot"))
                                .send()),
                get("Issue.refresh()", ISSUE, sdk -> issue(sdk).refresh()),
                post(
                        "Issue.react(content)",
                        ISSUE + "/reactions",
                        sdk -> issue(sdk).react(GitHubReactionContent.HEART)),
                get(
                        "Issue.reactions()",
                        ISSUE + "/reactions",
                        sdk -> issue(sdk).reactions().toList()),
                get(
                        "Issue.events()",
                        ISSUE + "/events",
                        sdk -> issue(sdk).events().toList()),
                get(
                        "Issue.timeline()",
                        ISSUE + "/timeline",
                        sdk -> issue(sdk).timeline().toList()),
                get("Issue.parent()", ISSUE + "/parent", sdk -> issue(sdk).parent()),
                get(
                        "Issue.subIssues()",
                        ISSUE + "/sub_issues",
                        sdk -> issue(sdk).subIssues().toList()),
                post(
                        "Issue.addSubIssue(child)",
                        ISSUE + "/sub_issues",
                        sdk -> issue(sdk).addSubIssue(issue(sdk))),
                post(
                        "Issue.addSubIssue(child, replaceParent)",
                        ISSUE + "/sub_issues",
                        sdk -> issue(sdk).addSubIssue(issue(sdk), true)),
                delete(
                        "Issue.removeSubIssue(child)",
                        ISSUE + "/sub_issue",
                        sdk -> issue(sdk).removeSubIssue(issue(sdk))),
                patch(
                        "Issue.moveSubIssueAfter(child, other)",
                        ISSUE + "/sub_issues/priority",
                        sdk -> issue(sdk).moveSubIssueAfter(issue(sdk), issue(sdk))),
                patch(
                        "Issue.moveSubIssueBefore(child, other)",
                        ISSUE + "/sub_issues/priority",
                        sdk -> issue(sdk).moveSubIssueBefore(issue(sdk), issue(sdk))),
                get(
                        "Issue.blockedBy()",
                        ISSUE + "/dependencies/blocked_by",
                        sdk -> issue(sdk).blockedBy().toList()),
                get(
                        "Issue.blocking()",
                        ISSUE + "/dependencies/blocking",
                        sdk -> issue(sdk).blocking().toList()),
                post(
                        "Issue.addBlockedBy(blocker)",
                        ISSUE + "/dependencies/blocked_by",
                        sdk -> issue(sdk).addBlockedBy(issue(sdk))),
                delete(
                        "Issue.removeBlockedBy(blocker)",
                        ISSUE + "/dependencies/blocked_by/1001",
                        sdk -> issue(sdk).removeBlockedBy(issue(sdk))),
                patch("IssueComment.update(body)", COMMENT, sdk -> comment(sdk).update("Edited")),
                delete("IssueComment.delete()", COMMENT, sdk -> comment(sdk).delete()),
                get("IssueComment.refresh()", COMMENT, sdk -> comment(sdk).refresh()),
                post(
                        "IssueComment.react(content)",
                        COMMENT + "/reactions",
                        sdk -> comment(sdk).react(GitHubReactionContent.HEART)),
                get(
                        "IssueComment.reactions()",
                        COMMENT + "/reactions",
                        sdk -> comment(sdk).reactions().toList()),
                put("IssueComment.pin()", COMMENT + "/pin", sdk -> comment(sdk).pin()),
                delete(
                        "IssueComment.unpin()",
                        COMMENT + "/pin",
                        sdk -> comment(sdk).unpin()),
                delete("Label.delete()", LABEL, sdk -> label(sdk).delete()),
                patch(
                        "Label.update().send()",
                        LABEL,
                        sdk -> label(sdk).update().color("00ff00").send()),
                get("Label.refresh()", LABEL, sdk -> label(sdk).refresh()),
                delete("Milestone.delete()", MILESTONE, sdk -> milestone(sdk).delete()),
                patch(
                        "Milestone.update().send()",
                        MILESTONE,
                        sdk -> milestone(sdk).update().title("v2").send()),
                patch("Milestone.close()", MILESTONE, sdk -> milestone(sdk).close()),
                patch("Milestone.reopen()", MILESTONE, sdk -> milestone(sdk).reopen()),
                get("Milestone.refresh()", MILESTONE, sdk -> milestone(sdk).refresh()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) {
        assertThatCode(() -> WireSweep.run(HTTP, call)).doesNotThrowAnyException();
    }

    private static Issue issue(final GitHubSdk sdk) {
        return new Issue(repository(sdk), IssuesFixtures.issue());
    }

    private static IssueComment comment(final GitHubSdk sdk) {
        return new IssueComment(issue(sdk), IssuesFixtures.issueComment());
    }

    private static Label label(final GitHubSdk sdk) {
        return new Label(repository(sdk), IssuesFixtures.label());
    }

    private static Milestone milestone(final GitHubSdk sdk) {
        return new Milestone(repository(sdk), IssuesFixtures.milestone());
    }
}
