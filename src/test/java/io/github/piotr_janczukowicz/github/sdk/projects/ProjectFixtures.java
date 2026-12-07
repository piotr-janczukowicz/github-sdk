package io.github.piotr_janczukowicz.github.sdk.projects;

import static org.mockito.Mockito.RETURNS_DEFAULTS;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;

import io.github.piotr_janczukowicz.github.api.common.GitHubAuthorAssociation;
import io.github.piotr_janczukowicz.github.api.common.GitHubIssue;
import io.github.piotr_janczukowicz.github.api.common.GitHubIssueBuilder;
import io.github.piotr_janczukowicz.github.api.common.GitHubIssueState;
import io.github.piotr_janczukowicz.github.api.common.GitHubPullRequestBranchRef;
import io.github.piotr_janczukowicz.github.api.common.GitHubPullRequestSimpleLinks;
import io.github.piotr_janczukowicz.github.api.common.GitHubPullRequestUpdateState;
import io.github.piotr_janczukowicz.github.api.common.GitHubSimpleUser;
import io.github.piotr_janczukowicz.github.api.projects.GitHubProject;
import io.github.piotr_janczukowicz.github.api.projects.GitHubProjectField;
import io.github.piotr_janczukowicz.github.api.projects.GitHubProjectFieldDataType;
import io.github.piotr_janczukowicz.github.api.projects.GitHubProjectItem;
import io.github.piotr_janczukowicz.github.api.projects.GitHubProjectItemContentType;
import io.github.piotr_janczukowicz.github.api.projects.GitHubProjectItemSimple;
import io.github.piotr_janczukowicz.github.api.projects.GitHubProjectState;
import io.github.piotr_janczukowicz.github.api.projects.GitHubProjectView;
import io.github.piotr_janczukowicz.github.api.projects.GitHubProjectViewLayout;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubPullRequest;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubPullRequestBuilder;
import java.time.Instant;
import java.util.List;
import java.util.Map;

final class ProjectFixtures {

    private ProjectFixtures() {
        throw new UnsupportedOperationException("Utility class");
    }

    static final String OWNER = "octocat";

    static final long OWNER_ID = 583_231L;

    static final long NUMBER = 7L;

    static final long ITEM_ID = 51L;

    static final long FIELD_ID = 61L;

    static final int VIEW_NUMBER = 3;

    static GitHubProject project() {
        final GitHubSimpleUser owner = mock(GitHubSimpleUser.class);
        lenient().when(owner.login()).thenReturn(OWNER);
        lenient().when(owner.id()).thenReturn(OWNER_ID);
        final GitHubProject project = mock(GitHubProject.class);
        lenient().when(project.number()).thenReturn((int) NUMBER);
        lenient().when(project.nodeId()).thenReturn("PVT_1");
        lenient().when(project.title()).thenReturn("Roadmap");
        lenient().when(project.state()).thenReturn(GitHubProjectState.OPEN);
        lenient().when(project.isPublic()).thenReturn(true);
        lenient().when(project.owner()).thenReturn(owner);
        return project;
    }

    static GitHubProjectItem item() {
        final GitHubProjectItem item = mock(GitHubProjectItem.class);
        lenient().when(item.id()).thenReturn(ITEM_ID);
        lenient().when(item.nodeId()).thenReturn("PVTI_1");
        lenient().when(item.contentType()).thenReturn(GitHubProjectItemContentType.ISSUE);
        lenient().when(item.content()).thenReturn(Map.of("title", "Fix it"));
        return item;
    }

    static GitHubProjectItemSimple itemSimple() {
        final GitHubProjectItemSimple item = mock(GitHubProjectItemSimple.class);
        lenient().when(item.id()).thenReturn(ITEM_ID);
        return item;
    }

    static GitHubProjectField field() {
        final GitHubProjectField field = mock(GitHubProjectField.class);
        lenient().when(field.id()).thenReturn(FIELD_ID);
        lenient().when(field.nodeId()).thenReturn("PVTF_1");
        lenient().when(field.name()).thenReturn("Status");
        lenient().when(field.dataType()).thenReturn(GitHubProjectFieldDataType.SINGLE_SELECT);
        return field;
    }

    static GitHubProjectView view() {
        final GitHubProjectView view = mock(GitHubProjectView.class);
        lenient().when(view.number()).thenReturn(VIEW_NUMBER);
        lenient().when(view.nodeId()).thenReturn("PVTV_1");
        lenient().when(view.name()).thenReturn("Board");
        lenient().when(view.layout()).thenReturn(GitHubProjectViewLayout.BOARD);
        return view;
    }

    static GitHubPullRequest pullRequest() {
        return GitHubPullRequestBuilder.builder()
                .url(API)
                .id(3003L)
                .nodeId("PR_kwDOA")
                .htmlUrl("https://github.com/octocat/hello-world/pull/7")
                .diffUrl("https://github.com/octocat/hello-world/pull/7.diff")
                .patchUrl("https://github.com/octocat/hello-world/pull/7.patch")
                .issueUrl("https://api.github.com/repos/octocat/hello-world/issues/7")
                .commitsUrl(API + "/commits")
                .reviewCommentsUrl(API + "/comments")
                .reviewCommentUrl(API + "/comments{/number}")
                .commentsUrl("https://api.github.com/repos/octocat/hello-world/issues/7/comments")
                .statusesUrl("https://api.github.com/repos/octocat/hello-world/statuses/abc123")
                .number(7)
                .state(GitHubPullRequestUpdateState.OPEN)
                .locked(false)
                .title("Add feature")
                .user(simpleUser())
                .labels(List.of())
                .createdAt(CREATED_AT)
                .updatedAt(CREATED_AT)
                .head(mock(GitHubPullRequestBranchRef.class))
                .base(mock(GitHubPullRequestBranchRef.class))
                .links(mock(GitHubPullRequestSimpleLinks.class))
                .authorAssociation(GitHubAuthorAssociation.COLLABORATOR)
                .merged(false)
                .mergeableState("clean")
                .comments(0)
                .reviewComments(0)
                .maintainerCanModify(true)
                .commits(1)
                .additions(1)
                .deletions(0)
                .changedFiles(1)
                .build();
    }

    static GitHubIssue issue() {
        return GitHubIssueBuilder.builder()
                .url(ISSUES_API)
                .repositoryUrl("https://api.github.com/repos/octocat/hello-world")
                .labelsUrl(ISSUES_API + "/labels{/name}")
                .commentsUrl(ISSUES_API + "/comments")
                .eventsUrl(ISSUES_API + "/events")
                .htmlUrl("https://github.com/octocat/hello-world/issues/42")
                .id(1001L)
                .nodeId("I_kwDOA")
                .number(42)
                .title("Found a bug")
                .locked(false)
                .labels(List.of())
                .state(GitHubIssueState.OPEN)
                .comments(0)
                .createdAt(ISSUES_CREATED_AT)
                .updatedAt(ISSUES_CREATED_AT)
                .build();
    }

    private static final String API = "https://api.github.com/repos/octocat/hello-world/pulls/7";

    private static final Instant CREATED_AT = Instant.parse("2026-02-03T04:05:06Z");

    private static final String ISSUES_API = "https://api.github.com/repos/octocat/hello-world/issues/42";

    private static final Instant ISSUES_CREATED_AT = Instant.parse("2026-01-02T03:04:05Z");

    private static GitHubSimpleUser simpleUser() {
        return mock(
                GitHubSimpleUser.class,
                invocation -> "login".equals(invocation.getMethod().getName())
                        ? "octocat"
                        : RETURNS_DEFAULTS.answer(invocation));
    }
}
