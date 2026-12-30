package io.github.piotr_janczukowicz.github.sdk;

import static org.mockito.Mockito.RETURNS_DEFAULTS;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;

import io.github.piotr_janczukowicz.github.api.actions.GitHubArtifact;
import io.github.piotr_janczukowicz.github.api.actions.GitHubArtifactBuilder;
import io.github.piotr_janczukowicz.github.api.actions.GitHubRunner;
import io.github.piotr_janczukowicz.github.api.actions.GitHubRunnerLabel;
import io.github.piotr_janczukowicz.github.api.actions.GitHubWorkflow;
import io.github.piotr_janczukowicz.github.api.actions.GitHubWorkflowBuilder;
import io.github.piotr_janczukowicz.github.api.actions.GitHubWorkflowRun;
import io.github.piotr_janczukowicz.github.api.actions.GitHubWorkflowRunBuilder;
import io.github.piotr_janczukowicz.github.api.actions.GitHubWorkflowState;
import io.github.piotr_janczukowicz.github.api.activity.GitHubThread;
import io.github.piotr_janczukowicz.github.api.activity.GitHubThreadBuilder;
import io.github.piotr_janczukowicz.github.api.activity.GitHubThreadSubject;
import io.github.piotr_janczukowicz.github.api.activity.GitHubThreadSubjectBuilder;
import io.github.piotr_janczukowicz.github.api.activity.GitHubThreadSubscription;
import io.github.piotr_janczukowicz.github.api.activity.GitHubThreadSubscriptionBuilder;
import io.github.piotr_janczukowicz.github.api.branches.GitHubBranchProtection;
import io.github.piotr_janczukowicz.github.api.branches.GitHubBranchWithProtection;
import io.github.piotr_janczukowicz.github.api.branches.GitHubBranchWithProtectionBuilder;
import io.github.piotr_janczukowicz.github.api.branches.GitHubBranchWithProtectionLinks;
import io.github.piotr_janczukowicz.github.api.checks.GitHubCheckRun;
import io.github.piotr_janczukowicz.github.api.checks.GitHubCheckRunBuilder;
import io.github.piotr_janczukowicz.github.api.checks.GitHubCheckRunConclusion;
import io.github.piotr_janczukowicz.github.api.checks.GitHubCheckRunOutput;
import io.github.piotr_janczukowicz.github.api.checks.GitHubCheckRunStatus;
import io.github.piotr_janczukowicz.github.api.checks.GitHubCheckSuite;
import io.github.piotr_janczukowicz.github.api.codescanning.GitHubCodeScanningAlert;
import io.github.piotr_janczukowicz.github.api.codescanning.GitHubCodeScanningAlertRule;
import io.github.piotr_janczukowicz.github.api.codescanning.GitHubCodeScanningAlertState;
import io.github.piotr_janczukowicz.github.api.collaborators.GitHubCollaborator;
import io.github.piotr_janczukowicz.github.api.collaborators.GitHubCollaboratorBuilder;
import io.github.piotr_janczukowicz.github.api.collaborators.GitHubRepositoryInvitation;
import io.github.piotr_janczukowicz.github.api.collaborators.GitHubRepositoryInvitationBuilder;
import io.github.piotr_janczukowicz.github.api.collaborators.GitHubRepositoryInvitationPermission;
import io.github.piotr_janczukowicz.github.api.commits.GitHubCommitComparison;
import io.github.piotr_janczukowicz.github.api.commits.GitHubCommitComparisonStatus;
import io.github.piotr_janczukowicz.github.api.common.GitHubActionsVariable;
import io.github.piotr_janczukowicz.github.api.common.GitHubActionsVariableBuilder;
import io.github.piotr_janczukowicz.github.api.common.GitHubAuthorAssociation;
import io.github.piotr_janczukowicz.github.api.common.GitHubBaseGist;
import io.github.piotr_janczukowicz.github.api.common.GitHubBaseGistBuilder;
import io.github.piotr_janczukowicz.github.api.common.GitHubCheckSuiteConclusion;
import io.github.piotr_janczukowicz.github.api.common.GitHubCheckSuiteStatus;
import io.github.piotr_janczukowicz.github.api.common.GitHubCommit;
import io.github.piotr_janczukowicz.github.api.common.GitHubCommitBuilder;
import io.github.piotr_janczukowicz.github.api.common.GitHubCommitComment;
import io.github.piotr_janczukowicz.github.api.common.GitHubCommitDetail;
import io.github.piotr_janczukowicz.github.api.common.GitHubDeployment;
import io.github.piotr_janczukowicz.github.api.common.GitHubDeploymentBuilder;
import io.github.piotr_janczukowicz.github.api.common.GitHubDeploymentPayloadValue;
import io.github.piotr_janczukowicz.github.api.common.GitHubDiffEntry;
import io.github.piotr_janczukowicz.github.api.common.GitHubInstallation;
import io.github.piotr_janczukowicz.github.api.common.GitHubIntegration;
import io.github.piotr_janczukowicz.github.api.common.GitHubIssue;
import io.github.piotr_janczukowicz.github.api.common.GitHubIssueBuilder;
import io.github.piotr_janczukowicz.github.api.common.GitHubIssueComment;
import io.github.piotr_janczukowicz.github.api.common.GitHubIssueCommentBuilder;
import io.github.piotr_janczukowicz.github.api.common.GitHubIssueState;
import io.github.piotr_janczukowicz.github.api.common.GitHubLabel;
import io.github.piotr_janczukowicz.github.api.common.GitHubLabelBuilder;
import io.github.piotr_janczukowicz.github.api.common.GitHubMilestone;
import io.github.piotr_janczukowicz.github.api.common.GitHubMilestoneBuilder;
import io.github.piotr_janczukowicz.github.api.common.GitHubMilestoneState;
import io.github.piotr_janczukowicz.github.api.common.GitHubMinimalRepository;
import io.github.piotr_janczukowicz.github.api.common.GitHubOrganizationActionsVariable;
import io.github.piotr_janczukowicz.github.api.common.GitHubOrganizationActionsVariableVisibility;
import io.github.piotr_janczukowicz.github.api.common.GitHubOrganizationInvitation;
import io.github.piotr_janczukowicz.github.api.common.GitHubPullRequestBranchRef;
import io.github.piotr_janczukowicz.github.api.common.GitHubPullRequestReviewComment;
import io.github.piotr_janczukowicz.github.api.common.GitHubPullRequestReviewCommentBuilder;
import io.github.piotr_janczukowicz.github.api.common.GitHubPullRequestReviewCommentLinks;
import io.github.piotr_janczukowicz.github.api.common.GitHubPullRequestSimpleLinks;
import io.github.piotr_janczukowicz.github.api.common.GitHubPullRequestUpdateState;
import io.github.piotr_janczukowicz.github.api.common.GitHubRelease;
import io.github.piotr_janczukowicz.github.api.common.GitHubReleaseAsset;
import io.github.piotr_janczukowicz.github.api.common.GitHubReleaseAssetBuilder;
import io.github.piotr_janczukowicz.github.api.common.GitHubReleaseAssetState;
import io.github.piotr_janczukowicz.github.api.common.GitHubReleaseBuilder;
import io.github.piotr_janczukowicz.github.api.common.GitHubRepositoryRule;
import io.github.piotr_janczukowicz.github.api.common.GitHubRepositoryRuleEnforcement;
import io.github.piotr_janczukowicz.github.api.common.GitHubRepositoryRuleset;
import io.github.piotr_janczukowicz.github.api.common.GitHubRepositoryRulesetBypassActor;
import io.github.piotr_janczukowicz.github.api.common.GitHubRepositoryRulesetTarget;
import io.github.piotr_janczukowicz.github.api.common.GitHubSimpleUser;
import io.github.piotr_janczukowicz.github.api.common.GitHubTeam;
import io.github.piotr_janczukowicz.github.api.common.GitHubWebhookConfig;
import io.github.piotr_janczukowicz.github.api.dependabot.GitHubDependabotAlert;
import io.github.piotr_janczukowicz.github.api.dependabot.GitHubDependabotAlertDependency;
import io.github.piotr_janczukowicz.github.api.dependabot.GitHubDependabotAlertPackage;
import io.github.piotr_janczukowicz.github.api.dependabot.GitHubDependabotAlertSecurityAdvisory;
import io.github.piotr_janczukowicz.github.api.dependabot.GitHubDependabotAlertSeverity;
import io.github.piotr_janczukowicz.github.api.dependabot.GitHubDependabotAlertState;
import io.github.piotr_janczukowicz.github.api.deploykeys.GitHubDeployKey;
import io.github.piotr_janczukowicz.github.api.deploykeys.GitHubDeployKeyBuilder;
import io.github.piotr_janczukowicz.github.api.deployments.GitHubDeploymentStatus;
import io.github.piotr_janczukowicz.github.api.deployments.GitHubDeploymentStatusBuilder;
import io.github.piotr_janczukowicz.github.api.deployments.GitHubDeploymentStatusState;
import io.github.piotr_janczukowicz.github.api.deployments.GitHubEnvironment;
import io.github.piotr_janczukowicz.github.api.deployments.GitHubEnvironmentBuilder;
import io.github.piotr_janczukowicz.github.api.gists.GitHubGistSimple;
import io.github.piotr_janczukowicz.github.api.gists.GitHubGistSimpleBuilder;
import io.github.piotr_janczukowicz.github.api.gists.GitHubGistSimpleFile;
import io.github.piotr_janczukowicz.github.api.gists.GitHubGistSimpleFileBuilder;
import io.github.piotr_janczukowicz.github.api.gitdatabase.GitHubGitRef;
import io.github.piotr_janczukowicz.github.api.gitdatabase.GitHubGitRefObject;
import io.github.piotr_janczukowicz.github.api.organizations.GitHubOrgHook;
import io.github.piotr_janczukowicz.github.api.packages.GitHubPackage;
import io.github.piotr_janczukowicz.github.api.packages.GitHubPackageType;
import io.github.piotr_janczukowicz.github.api.packages.GitHubPackageVisibility;
import io.github.piotr_janczukowicz.github.api.pages.GitHubPagesBuildType;
import io.github.piotr_janczukowicz.github.api.pages.GitHubPagesSite;
import io.github.piotr_janczukowicz.github.api.pages.GitHubPagesSiteBuilder;
import io.github.piotr_janczukowicz.github.api.pages.GitHubPagesSiteStatus;
import io.github.piotr_janczukowicz.github.api.projects.GitHubProject;
import io.github.piotr_janczukowicz.github.api.projects.GitHubProjectState;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubPullRequest;
import io.github.piotr_janczukowicz.github.api.pullrequests.GitHubPullRequestBuilder;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubAutolink;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubContentFile;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubContentFileBuilder;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubContentFileType;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubContentLinks;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubHook;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubHookBuilder;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubHookResponse;
import io.github.piotr_janczukowicz.github.api.secretscanning.GitHubSecretScanningAlertResolutionResponse;
import io.github.piotr_janczukowicz.github.api.secretscanning.GitHubSecretScanningAlertState;
import io.github.piotr_janczukowicz.github.api.secretscanning.GitHubSecretScanningAlertWithMetadata;
import io.github.piotr_janczukowicz.github.api.securityadvisories.GitHubRepositoryAdvisory;
import io.github.piotr_janczukowicz.github.api.securityadvisories.GitHubRepositoryAdvisorySeverity;
import io.github.piotr_janczukowicz.github.api.securityadvisories.GitHubRepositoryAdvisoryState;
import io.github.piotr_janczukowicz.github.api.teams.GitHubTeamFull;
import io.github.piotr_janczukowicz.github.api.users.GitHubGpgKey;
import io.github.piotr_janczukowicz.github.api.users.GitHubSocialAccount;
import io.github.piotr_janczukowicz.github.api.users.GitHubSshSigningKey;
import io.github.piotr_janczukowicz.github.api.users.GitHubUser;
import io.github.piotr_janczukowicz.github.api.users.GitHubUserView;
import io.github.piotr_janczukowicz.github.sdk.rulesets.Rules;
import java.time.Instant;
import java.util.List;
import java.util.Map;

final class SdkFixtures {

    private SdkFixtures() {
        throw new UnsupportedOperationException("Utility class");
    }

    static final String SLUG = "octo-app";

    static GitHubIntegration integration() {
        final GitHubIntegration app = mock(GitHubIntegration.class);
        lenient().when(app.id()).thenReturn(APP_ID);
        lenient().when(app.slug()).thenReturn(SLUG);
        lenient().when(app.name()).thenReturn("Octo App");
        return app;
    }

    static GitHubGistSimple gist() {
        return GitHubGistSimpleBuilder.builder()
                .id(ID)
                .nodeId("G_kwDOA")
                .url(API)
                .htmlUrl("https://gist.github.com/" + ID)
                .description("A greeting")
                .isPublic(true)
                .owner(owner())
                .files(Map.of(FILE, file("hello", false)))
                .build();
    }

    static GitHubBaseGist baseGist() {
        return GitHubBaseGistBuilder.builder()
                .id(ID)
                .nodeId("G_kwDOA")
                .url(API)
                .forksUrl(API + "/forks")
                .commitsUrl(API + "/commits")
                .commentsUrl(API + "/comments")
                .gitPullUrl("https://gist.github.com/" + ID + ".git")
                .gitPushUrl("https://gist.github.com/" + ID + ".git")
                .htmlUrl("https://gist.github.com/" + ID)
                .isPublic(true)
                .createdAt(MOMENT)
                .updatedAt(MOMENT)
                .comments(0)
                .files(Map.of())
                .build();
    }

    static final String ID = "aa5a315d61ae9438b18d";

    static GitHubThread thread() {
        return GitHubThreadBuilder.builder()
                .id(THREAD_ID)
                .repository(repository())
                .subject(subject())
                .reason("mention")
                .unread(true)
                .updatedAt(Instant.parse("2026-11-05T10:00:00Z"))
                .url(NOTIFICATION_API)
                .subscriptionUrl(NOTIFICATION_API + "/subscription")
                .build();
    }

    static GitHubInstallation installation() {
        return installationSuspendedAt(null);
    }

    static GitHubRunner runner() {
        final GitHubRunnerLabel label = mock(GitHubRunnerLabel.class);
        final GitHubRunner runner = mock(GitHubRunner.class);
        lenient().when(runner.id()).thenReturn(RUNNER_ID);
        lenient().when(runner.name()).thenReturn("build-1");
        lenient().when(runner.os()).thenReturn("linux");
        lenient().when(runner.status()).thenReturn("online");
        lenient().when(runner.busy()).thenReturn(true);
        lenient().when(runner.labels()).thenReturn(List.of(label));
        return runner;
    }

    static GitHubOrganizationInvitation emailInvitation() {
        return new GitHubOrganizationInvitation(
                INVITATION_ID,
                null,
                "new@example.com",
                "admin",
                Instant.parse("2026-11-05T10:00:00Z"),
                Instant.parse("2026-11-05T11:00:00Z"),
                "bounced",
                mock(GitHubSimpleUser.class),
                0,
                "OI_kwDOA",
                "https://api.github.com/orgs/acme/invitations/51/teams",
                "member");
    }

    static final long HOOK_ID = 61L;

    static final String ORG = "acme";

    static GitHubOrganizationActionsVariable variable() {
        return new GitHubOrganizationActionsVariable(
                "DEPLOY_ENV", "staging", MOMENT, MOMENT, GitHubOrganizationActionsVariableVisibility.ALL, null);
    }

    static GitHubOrgHook hook() {
        final GitHubOrgHook hook = mock(GitHubOrgHook.class);
        lenient().when(hook.id()).thenReturn(HOOK_ID);
        lenient().when(hook.events()).thenReturn(List.of("push"));
        lenient().when(hook.active()).thenReturn(true);
        return hook;
    }

    static GitHubOrganizationInvitation invitation() {
        return new GitHubOrganizationInvitation(
                INVITATION_ID,
                "hubot",
                null,
                "direct_member",
                Instant.parse("2026-11-05T10:00:00Z"),
                null,
                null,
                mock(GitHubSimpleUser.class),
                0,
                "OI_kwDOA",
                "https://api.github.com/orgs/acme/invitations/51/teams",
                "member");
    }

    static GitHubTeam listedTeam(final String slug) {
        final GitHubTeam listed = mock(GitHubTeam.class);
        lenient().when(listed.slug()).thenReturn(slug);
        return listed;
    }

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

    static final long NUMBER = 7L;

    static GitHubPackage registryPackage() {
        final GitHubPackage registryPackage = mock(GitHubPackage.class);
        lenient().when(registryPackage.name()).thenReturn(NAME);
        lenient().when(registryPackage.packageType()).thenReturn(GitHubPackageType.CONTAINER);
        lenient().when(registryPackage.visibility()).thenReturn(GitHubPackageVisibility.PUBLIC);
        lenient().when(registryPackage.versionCount()).thenReturn(3);
        return registryPackage;
    }

    static final String NAME = "hello-image";

    static GitHubUserView userView() {
        final GitHubUser view = mock(GitHubUser.class);
        lenient().when(view.login()).thenReturn("octocat");
        return view;
    }

    static GitHubTeamFull team() {
        final GitHubTeamFull team = mock(GitHubTeamFull.class);
        lenient().when(team.slug()).thenReturn(ORGANIZATION_SLUG);
        lenient().when(team.name()).thenReturn("Core");
        return team;
    }

    static GitHubPullRequest pullRequest() {
        return GitHubPullRequestBuilder.builder()
                .url(PULL_REQUESTS_API)
                .id(3003L)
                .nodeId("PR_kwDOA")
                .htmlUrl("https://github.com/octocat/hello-world/pull/7")
                .diffUrl("https://github.com/octocat/hello-world/pull/7.diff")
                .patchUrl("https://github.com/octocat/hello-world/pull/7.patch")
                .issueUrl("https://api.github.com/repos/octocat/hello-world/issues/7")
                .commitsUrl(PULL_REQUESTS_API + "/commits")
                .reviewCommentsUrl(PULL_REQUESTS_API + "/comments")
                .reviewCommentUrl(PULL_REQUESTS_API + "/comments{/number}")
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

    static GitHubPullRequestReviewComment comment() {
        return GitHubPullRequestReviewCommentBuilder.builder()
                .url(REVIEWS_API + "/comments/91")
                .pullRequestReviewId(REVIEW_ID)
                .id(REVIEWS_COMMENT_ID)
                .nodeId("PRRC_kwDOA")
                .diffHunk("@@ -1 +1 @@")
                .path("src/Main.java")
                .commitId("abc123")
                .originalCommitId("abc123")
                .user(simpleUser())
                .body("Rename this")
                .createdAt(REVIEWS_CREATED_AT)
                .updatedAt(REVIEWS_CREATED_AT)
                .htmlUrl("https://github.com/octocat/hello-world/pull/7#discussion_r91")
                .pullRequestUrl(REVIEWS_API)
                .authorAssociation(GitHubAuthorAssociation.COLLABORATOR)
                .links(mock(GitHubPullRequestReviewCommentLinks.class))
                .line(12)
                .build();
    }

    static GitHubIssueComment issueComment() {
        return GitHubIssueCommentBuilder.builder()
                .id(2002L)
                .nodeId("IC_kwDOA")
                .url("https://api.github.com/repos/octocat/hello-world/issues/comments/2002")
                .body("First comment")
                .htmlUrl("https://github.com/octocat/hello-world/issues/42#issuecomment-2002")
                .createdAt(ISSUES_CREATED_AT)
                .updatedAt(ISSUES_CREATED_AT)
                .issueUrl(ISSUES_API)
                .build();
    }

    static GitHubRelease release() {
        return GitHubReleaseBuilder.builder()
                .url(REPOSITORY_CONTENT_API + "/releases/9009")
                .htmlUrl("https://github.com/octocat/hello-world/releases/tag/v1.0.0")
                .assetsUrl(REPOSITORY_CONTENT_API + "/releases/9009/assets")
                .uploadUrl(REPOSITORY_CONTENT_API + "/releases/9009/assets{?name,label}")
                .id(9009L)
                .nodeId("RE_kwDOA")
                .tagName("v1.0.0")
                .targetCommitish("main")
                .draft(false)
                .prerelease(false)
                .createdAt(Instant.parse("2026-03-04T05:06:07Z"))
                .author(simpleUser())
                .assets(List.of())
                .build();
    }

    static GitHubCommitComment commitComment() {
        return commitCommentWith(null, null);
    }

    static final long ARTIFACT_ID = 1010L;

    static final long RUN_ID = 8008L;

    static GitHubArtifact artifact() {
        return GitHubArtifactBuilder.builder()
                .id(ARTIFACT_ID)
                .nodeId("MDg6QXJ0aWZhY3Q")
                .name("report")
                .sizeInBytes(2048)
                .url(ACTIONS_API + "/actions/artifacts/1010")
                .archiveDownloadUrl(ACTIONS_API + "/actions/artifacts/1010/zip")
                .expired(false)
                .createdAt(MOMENT)
                .expiresAt(MOMENT.plusSeconds(86_400))
                .updatedAt(MOMENT)
                .build();
    }

    static GitHubActionsVariable actionsVariable() {
        return GitHubActionsVariableBuilder.builder()
                .name("DEPLOY_ENV")
                .value("staging")
                .createdAt(MOMENT)
                .updatedAt(MOMENT)
                .build();
    }

    static GitHubWorkflow workflow() {
        return GitHubWorkflowBuilder.builder()
                .id(WORKFLOW_ID)
                .nodeId("W_kwDOA")
                .name("build")
                .path(".github/workflows/build.yml")
                .state(GitHubWorkflowState.ACTIVE)
                .createdAt(MOMENT)
                .updatedAt(MOMENT)
                .url(ACTIONS_API + "/actions/workflows/7007")
                .htmlUrl("https://github.com/octocat/hello-world/blob/main/.github/workflows/build.yml")
                .badgeUrl("https://github.com/octocat/hello-world/workflows/build/badge.svg")
                .build();
    }

    static GitHubWorkflowRun workflowRun() {
        return GitHubWorkflowRunBuilder.builder()
                .id(RUN_ID)
                .name("build")
                .nodeId("WFR_kwDOA")
                .headBranch("main")
                .headSha(ACTIONS_SHA)
                .path(".github/workflows/build.yml")
                .runNumber(12)
                .runAttempt(1)
                .event("push")
                .status(GitHubCheckSuiteStatus.COMPLETED)
                .conclusion(GitHubCheckSuiteConclusion.SUCCESS)
                .workflowId(WORKFLOW_ID)
                .url(ACTIONS_API + "/actions/runs/8008")
                .htmlUrl("https://github.com/octocat/hello-world/actions/runs/8008")
                .createdAt(MOMENT)
                .updatedAt(MOMENT)
                .jobsUrl(ACTIONS_API + "/actions/runs/8008/jobs")
                .logsUrl(ACTIONS_API + "/actions/runs/8008/logs")
                .checkSuiteUrl(ACTIONS_API + "/check-suites/1")
                .artifactsUrl(ACTIONS_API + "/actions/runs/8008/artifacts")
                .cancelUrl(ACTIONS_API + "/actions/runs/8008/cancel")
                .rerunUrl(ACTIONS_API + "/actions/runs/8008/rerun")
                .workflowUrl(ACTIONS_API + "/actions/workflows/7007")
                .displayTitle("Build")
                .repository(mock(GitHubMinimalRepository.class))
                .headRepository(mock(GitHubMinimalRepository.class))
                .build();
    }

    static GitHubCodeScanningAlert codeAlert() {
        return codeAlertWith(GitHubCodeScanningAlertState.OPEN);
    }

    static final int DEPENDABOT_NUMBER = 7;

    static final int SECRET_NUMBER = 5;

    static GitHubDependabotAlert dependabotAlert() {
        return dependabotAlertWith(GitHubDependabotAlertState.OPEN);
    }

    static final int CODE_NUMBER = 3;

    static GitHubSecretScanningAlertWithMetadata secretAlert() {
        return secretAlertWith(GitHubSecretScanningAlertState.OPEN, null, true);
    }

    static GitHubCheckRun checkRun() {
        return GitHubCheckRunBuilder.builder()
                .id(CHECK_RUN_ID)
                .headSha(CHECKS_SHA)
                .nodeId("CR_kwDOA")
                .url(CHECKS_API + "/check-runs/5005")
                .detailsUrl("https://ci.example.com/run/5005")
                .status(GitHubCheckRunStatus.COMPLETED)
                .conclusion(GitHubCheckRunConclusion.SUCCESS)
                .output(mock(GitHubCheckRunOutput.class))
                .name("build")
                .pullRequests(List.of())
                .build();
    }

    static final long CHECK_RUN_ID = 5005L;

    static GitHubCheckSuite checkSuite() {
        return checkSuiteWith("main", GitHubCheckSuiteStatus.COMPLETED, GitHubCheckSuiteConclusion.SUCCESS);
    }

    static GitHubCollaborator collaborator() {
        return GitHubCollaboratorBuilder.builder()
                .login("hubot")
                .id(1L)
                .nodeId("U_kgDOA")
                .avatarUrl("https://avatars.githubusercontent.com/u/1")
                .url(USERS)
                .htmlUrl("https://github.com/hubot")
                .followersUrl(USERS + "/followers")
                .followingUrl(USERS + "/following{/other_user}")
                .gistsUrl(USERS + "/gists{/gist_id}")
                .starredUrl(USERS + "/starred{/owner}{/repo}")
                .subscriptionsUrl(USERS + "/subscriptions")
                .organizationsUrl(USERS + "/orgs")
                .reposUrl(USERS + "/repos")
                .eventsUrl(USERS + "/events{/privacy}")
                .receivedEventsUrl(USERS + "/received_events")
                .type("User")
                .siteAdmin(false)
                .roleName("write")
                .build();
    }

    static GitHubRepositoryInvitation collaboratorsInvitation() {
        return GitHubRepositoryInvitationBuilder.builder()
                .id(COLLABORATORS_INVITATION_ID)
                .repository(mock(GitHubMinimalRepository.class))
                .invitee(simpleUser())
                .inviter(simpleUser())
                .permissions(GitHubRepositoryInvitationPermission.WRITE)
                .createdAt(Instant.parse("2026-02-03T04:05:06Z"))
                .expired(false)
                .url("https://api.github.com/repos/octocat/hello-world/invitations/9009")
                .htmlUrl("https://github.com/octocat/hello-world/invitations")
                .nodeId("RI_kwDOA")
                .build();
    }

    static GitHubCommit commit() {
        final GitHubCommitDetail detail = mock(GitHubCommitDetail.class);
        lenient().when(detail.message()).thenReturn("Fix the bug");
        return GitHubCommitBuilder.builder()
                .url(REPOSITORY_CONTENT_API + "/commits/abc123")
                .sha("abc123")
                .nodeId("C_kwDOA")
                .htmlUrl("https://github.com/octocat/hello-world/commit/abc123")
                .commentsUrl(REPOSITORY_CONTENT_API + "/commits/abc123/comments")
                .commit(detail)
                .parents(List.of())
                .build();
    }

    static GitHubBranchWithProtection branch() {
        return GitHubBranchWithProtectionBuilder.builder()
                .name("main")
                .commit(commit())
                .links(mock(GitHubBranchWithProtectionLinks.class))
                .isProtected(false)
                .protection(mock(GitHubBranchProtection.class))
                .protectionUrl(REPOSITORY_CONTENT_API + "/branches/main/protection")
                .build();
    }

    static GitHubDeployment deployment() {
        return GitHubDeploymentBuilder.builder()
                .url(DEPLOYMENT_API + "/deployments/7007")
                .id(DEPLOYMENT_ID)
                .nodeId("DE_kwDOA")
                .sha(DEPLOYMENT_SHA)
                .ref("main")
                .task("deploy")
                .payload(GitHubDeploymentPayloadValue.of(""))
                .environment("staging")
                .originalEnvironment("staging")
                .description("Release")
                .creator(creator())
                .createdAt(MOMENT)
                .updatedAt(MOMENT)
                .statusesUrl(DEPLOYMENT_API + "/deployments/7007/statuses")
                .repositoryUrl(DEPLOYMENT_API)
                .productionEnvironment(true)
                .build();
    }

    static GitHubEnvironment environment() {
        return GitHubEnvironmentBuilder.builder()
                .id(8008L)
                .nodeId("EN_kwDOA")
                .name("staging")
                .url(DEPLOYMENT_API + "/environments/staging")
                .htmlUrl("https://github.com/octocat/hello-world/deployments/staging")
                .createdAt(MOMENT)
                .updatedAt(MOMENT)
                .protectionRules(List.of())
                .build();
    }

    static GitHubPagesSite pagesSite() {
        return GitHubPagesSiteBuilder.builder()
                .url("https://api.github.com/repos/octocat/hello-world/pages")
                .status(GitHubPagesSiteStatus.BUILT)
                .htmlUrl("https://octocat.github.io/hello-world/")
                .cname("example.com")
                .buildType(GitHubPagesBuildType.LEGACY)
                .custom404(false)
                .isPublic(true)
                .httpsEnforced(true)
                .build();
    }

    static final long COMMENT_ID = 11L;

    static final long AUTOLINK_ID = 31L;

    static final long SUITE_ID = 21L;

    static GitHubAutolink autolink() {
        return new GitHubAutolink(
                AUTOLINK_ID,
                "TICKET-",
                "https://tickets.example.com/<num>",
                false,
                Instant.parse("2026-11-05T10:00:00Z"));
    }

    static GitHubContentFile contentFile(final String encoding, final String content) {
        return GitHubContentFileBuilder.builder()
                .type(GitHubContentFileType.FILE)
                .encoding(encoding)
                .size(5)
                .name("README.md")
                .path("docs/README.md")
                .content(content)
                .sha("blob123")
                .url(REPOSITORY_CONTENT_API + "/contents/docs/README.md")
                .links(mock(GitHubContentLinks.class))
                .build();
    }

    static GitHubCommitComparison comparison() {
        final GitHubCommitComparison comparison = mock(GitHubCommitComparison.class);
        final List<GitHubCommit> commits = List.of(SdkFixtures.commit());
        final List<GitHubDiffEntry> files = List.of(mock(GitHubDiffEntry.class));
        lenient().when(comparison.status()).thenReturn(GitHubCommitComparisonStatus.AHEAD);
        lenient().when(comparison.aheadBy()).thenReturn(2);
        lenient().when(comparison.behindBy()).thenReturn(0);
        lenient().when(comparison.totalCommits()).thenReturn(2);
        lenient().when(comparison.commits()).thenReturn(commits);
        lenient().when(comparison.files()).thenReturn(files);
        return comparison;
    }

    static GitHubGitRef ref() {
        return refWith("refs/heads/main", SHA);
    }

    static GitHubGitRef refWith(final String name, final String sha) {
        return new GitHubGitRef(name, "REF_kwDOA", GIT_API, new GitHubGitRefObject("commit", sha, GIT_API));
    }

    static final String SHA = "a".repeat(40);

    static GitHubMilestone milestone() {
        final Instant at = Instant.parse("2026-04-05T06:07:08Z");
        return GitHubMilestoneBuilder.builder()
                .url(REPOSITORY_CONTENT_API + "/milestones/3")
                .htmlUrl("https://github.com/octocat/hello-world/milestone/3")
                .labelsUrl(REPOSITORY_CONTENT_API + "/milestones/3/labels")
                .id(5005L)
                .nodeId("MI_kwDOA")
                .number(3)
                .state(GitHubMilestoneState.OPEN)
                .title("v1.0")
                .openIssues(2)
                .closedIssues(1)
                .createdAt(at)
                .updatedAt(at)
                .build();
    }

    static GitHubLabel label() {
        return GitHubLabelBuilder.builder()
                .id(4004L)
                .nodeId("LA_kwDOA")
                .url(REPOSITORY_CONTENT_API + "/labels/bug")
                .name("bug")
                .color("d73a4a")
                .isDefault(true)
                .build();
    }

    static final long KEY_ID = 6006L;

    static GitHubDeployKey deployKey() {
        return GitHubDeployKeyBuilder.builder()
                .id(KEY_ID)
                .key("ssh-ed25519 AAAAC3NzaC1lZDI1NTE5AAAAIExample")
                .url("https://api.github.com/repos/octocat/hello-world/keys/6006")
                .title("ci")
                .verified(true)
                .createdAt(Instant.parse("2026-11-05T10:00:00Z"))
                .readOnly(true)
                .build();
    }

    static final String THREAD_ID = "5005";

    static GitHubReleaseAsset releaseAsset() {
        return GitHubReleaseAssetBuilder.builder()
                .url(REPOSITORY_CONTENT_API + "/releases/assets/77")
                .browserDownloadUrl("https://github.com/octocat/hello-world/releases/download/v1.0.0/app.zip")
                .id(77L)
                .nodeId("RA_kwDOA")
                .name("app.zip")
                .state(GitHubReleaseAssetState.UPLOADED)
                .contentType("application/zip")
                .size(1024L)
                .downloadCount(3)
                .createdAt(Instant.parse("2026-03-04T05:06:07Z"))
                .updatedAt(Instant.parse("2026-03-04T05:06:07Z"))
                .build();
    }

    static GitHubRepositoryRuleset ruleset() {
        return rulesetWith(List.of(Rules.restrictCreation()));
    }

    static GitHubHook webhook() {
        final Instant at = Instant.parse("2026-05-06T07:08:09Z");
        return GitHubHookBuilder.builder()
                .type("Repository")
                .id(7007L)
                .name("web")
                .active(true)
                .events(List.of("push"))
                .config(new GitHubWebhookConfig("https://example.com/hook", "json", null, null))
                .updatedAt(at)
                .createdAt(at)
                .url(REPOSITORY_CONTENT_API + "/hooks/7007")
                .testUrl(REPOSITORY_CONTENT_API + "/hooks/7007/test")
                .pingUrl(REPOSITORY_CONTENT_API + "/hooks/7007/pings")
                .lastResponse(mock(GitHubHookResponse.class))
                .build();
    }

    static GitHubRepositoryAdvisory advisory() {
        final GitHubRepositoryAdvisory advisory = mock(GitHubRepositoryAdvisory.class);
        lenient().when(advisory.ghsaId()).thenReturn(GHSA);
        lenient().when(advisory.summary()).thenReturn("Injection in parser");
        lenient().when(advisory.severity()).thenReturn(GitHubRepositoryAdvisorySeverity.HIGH);
        lenient().when(advisory.state()).thenReturn(GitHubRepositoryAdvisoryState.DRAFT);
        return advisory;
    }

    static final String GHSA = "GHSA-aaaa-bbbb-cccc";

    static final long RULESET_ID = 41L;

    static final String ORGANIZATION_SLUG = "core";

    static GitHubSocialAccount socialAccount() {
        return new GitHubSocialAccount("mastodon", "https://example.social/@octocat");
    }

    static GitHubGpgKey gpgKey() {
        final GitHubGpgKey key = mock(GitHubGpgKey.class);
        lenient().when(key.id()).thenReturn(ACCOUNTS_KEY_ID);
        lenient().when(key.name()).thenReturn("work");
        lenient().when(key.keyId()).thenReturn("3262EFF25BA0D270");
        lenient().when(key.canSign()).thenReturn(true);
        return key;
    }

    static GitHubSshSigningKey signingKey() {
        return new GitHubSshSigningKey(
                "ssh-ed25519 AAAAC3NzaC1lZDI1NTE5AAAAIExample", ACCOUNTS_KEY_ID, "signing", MOMENT);
    }

    static final long APP_ID = 71L;

    static final String FILE = "hello.txt";

    private static final String API = "https://api.github.com/gists/" + ID;

    static GitHubGistSimpleFile file(final String content, final boolean isTruncated) {
        return GitHubGistSimpleFileBuilder.builder()
                .filename(FILE)
                .content(content)
                .truncated(isTruncated)
                .build();
    }

    private static GitHubSimpleUser owner() {
        final GitHubSimpleUser owner = mock(GitHubSimpleUser.class);
        lenient().when(owner.login()).thenReturn("octocat");
        return owner;
    }

    private static final Instant MOMENT = Instant.parse("2026-11-05T10:00:00Z");

    private static final String NOTIFICATION_API = "https://api.github.com/notifications/threads/5005";

    static GitHubThreadSubscription subscription() {
        return GitHubThreadSubscriptionBuilder.builder()
                .subscribed(true)
                .ignored(false)
                .createdAt(Instant.parse("2026-11-05T10:00:00Z"))
                .url(NOTIFICATION_API + "/subscription")
                .threadUrl(NOTIFICATION_API)
                .build();
    }

    private static GitHubThreadSubject subject() {
        return GitHubThreadSubjectBuilder.builder()
                .title("Found a bug")
                .url("https://api.github.com/repos/octocat/hello-world/issues/1")
                .latestCommentUrl("https://api.github.com/repos/octocat/hello-world/issues/comments/1")
                .type("Issue")
                .build();
    }

    private static GitHubMinimalRepository repository() {
        final GitHubSimpleUser owner = mock(GitHubSimpleUser.class);
        lenient().when(owner.login()).thenReturn("octocat");
        final GitHubMinimalRepository repository = mock(GitHubMinimalRepository.class);
        lenient().when(repository.owner()).thenReturn(owner);
        lenient().when(repository.name()).thenReturn("hello-world");
        return repository;
    }

    static GitHubInstallation installationSuspendedAt(final Instant suspendedAt) {
        final GitHubInstallation installation = mock(GitHubInstallation.class);
        lenient().when(installation.id()).thenReturn(INSTALLATION_ID);
        lenient().when(installation.appSlug()).thenReturn(SLUG);
        lenient().when(installation.targetId()).thenReturn(5L);
        lenient().when(installation.targetType()).thenReturn("Organization");
        lenient().when(installation.suspendedAt()).thenReturn(suspendedAt);
        return installation;
    }

    static final long RUNNER_ID = 101L;

    static final long INVITATION_ID = 51L;

    static final String OWNER = "octocat";

    static final long OWNER_ID = 583_231L;

    private static final String PULL_REQUESTS_API = "https://api.github.com/repos/octocat/hello-world/pulls/7";

    private static final Instant CREATED_AT = Instant.parse("2026-02-03T04:05:06Z");

    private static final String ISSUES_API = "https://api.github.com/repos/octocat/hello-world/issues/42";

    private static final Instant ISSUES_CREATED_AT = Instant.parse("2026-01-02T03:04:05Z");

    static final long REVIEW_ID = 80L;

    static final long REVIEWS_COMMENT_ID = 91L;

    private static final String REVIEWS_API = "https://api.github.com/repos/octocat/hello-world/pulls/7";

    private static final Instant REVIEWS_CREATED_AT = Instant.parse("2026-02-03T04:05:06Z");

    private static final String REPOSITORY_CONTENT_API = "https://api.github.com/repos/octocat/hello-world";

    static GitHubCommitComment commitCommentWith(final String path, final Integer line) {
        final GitHubSimpleUser author = mock(GitHubSimpleUser.class);
        lenient().when(author.login()).thenReturn("octocat");
        final GitHubCommitComment comment = mock(GitHubCommitComment.class);
        lenient().when(comment.id()).thenReturn(COMMENT_ID);
        lenient().when(comment.body()).thenReturn("Nice");
        lenient().when(comment.commitId()).thenReturn(EXTRAS_SHA);
        lenient().when(comment.user()).thenReturn(author);
        lenient().when(comment.path()).thenReturn(path);
        lenient().when(comment.line()).thenReturn(line);
        return comment;
    }

    private static final String ACTIONS_API = "https://api.github.com/repos/octocat/hello-world";

    static final long WORKFLOW_ID = 7007L;

    static final String ACTIONS_SHA = "abc123";

    static GitHubCodeScanningAlert codeAlertWith(final GitHubCodeScanningAlertState state) {
        final GitHubCodeScanningAlertRule rule = mock(GitHubCodeScanningAlertRule.class);
        lenient().when(rule.id()).thenReturn("java/sql-injection");
        lenient().when(rule.name()).thenReturn("SQL injection");
        final GitHubCodeScanningAlert alert = mock(GitHubCodeScanningAlert.class);
        lenient().when(alert.number()).thenReturn(CODE_NUMBER);
        lenient().when(alert.state()).thenReturn(state);
        lenient().when(alert.rule()).thenReturn(rule);
        lenient().when(alert.htmlUrl()).thenReturn(HTML + "code-scanning/3");
        return alert;
    }

    static GitHubDependabotAlert dependabotAlertWith(final GitHubDependabotAlertState state) {
        final GitHubDependabotAlertPackage dependencyPackage = mock(GitHubDependabotAlertPackage.class);
        lenient().when(dependencyPackage.name()).thenReturn("lodash");
        final GitHubDependabotAlertDependency dependency = mock(GitHubDependabotAlertDependency.class);
        lenient().when(dependency.packageValue()).thenReturn(dependencyPackage);
        final GitHubDependabotAlertSecurityAdvisory advisory = mock(GitHubDependabotAlertSecurityAdvisory.class);
        lenient().when(advisory.severity()).thenReturn(GitHubDependabotAlertSeverity.HIGH);
        lenient().when(advisory.summary()).thenReturn("Prototype pollution");
        final GitHubDependabotAlert alert = mock(GitHubDependabotAlert.class);
        lenient().when(alert.number()).thenReturn(DEPENDABOT_NUMBER);
        lenient().when(alert.state()).thenReturn(state);
        lenient().when(alert.dependency()).thenReturn(dependency);
        lenient().when(alert.securityAdvisory()).thenReturn(advisory);
        lenient().when(alert.htmlUrl()).thenReturn(HTML + "dependabot/7");
        return alert;
    }

    static GitHubSecretScanningAlertWithMetadata secretAlertWith(
            final GitHubSecretScanningAlertState state,
            final GitHubSecretScanningAlertResolutionResponse resolution,
            final Boolean isLeaked) {
        final GitHubSecretScanningAlertWithMetadata alert = mock(GitHubSecretScanningAlertWithMetadata.class);
        lenient().when(alert.number()).thenReturn(SECRET_NUMBER);
        lenient().when(alert.state()).thenReturn(state);
        lenient().when(alert.resolution()).thenReturn(resolution);
        lenient().when(alert.secretType()).thenReturn("github_personal_access_token");
        lenient().when(alert.publiclyLeaked()).thenReturn(isLeaked);
        lenient().when(alert.htmlUrl()).thenReturn(HTML + "secret-scanning/5");
        return alert;
    }

    static final String CHECKS_SHA = "abc123";

    private static final String CHECKS_API = "https://api.github.com/repos/octocat/hello-world";

    static GitHubCheckSuite checkSuiteWith(
            final String branch, final GitHubCheckSuiteStatus status, final GitHubCheckSuiteConclusion conclusion) {
        final GitHubCheckSuite suite = mock(GitHubCheckSuite.class);
        lenient().when(suite.id()).thenReturn(SUITE_ID);
        lenient().when(suite.headSha()).thenReturn(EXTRAS_SHA);
        lenient().when(suite.headBranch()).thenReturn(branch);
        lenient().when(suite.status()).thenReturn(status);
        lenient().when(suite.conclusion()).thenReturn(conclusion);
        return suite;
    }

    private static final String USERS = "https://api.github.com/users/hubot";

    static final long COLLABORATORS_INVITATION_ID = 9009L;

    static final long DEPLOYMENT_ID = 7007L;

    static final String DEPLOYMENT_SHA = "a".repeat(40);

    private static final String DEPLOYMENT_API = "https://api.github.com/repos/octocat/hello-world";

    private static GitHubSimpleUser creator() {
        final GitHubSimpleUser user = mock(GitHubSimpleUser.class);
        lenient().when(user.login()).thenReturn("octocat");
        return user;
    }

    static GitHubDeploymentStatus status() {
        return GitHubDeploymentStatusBuilder.builder()
                .url(DEPLOYMENT_API + "/deployments/7007/statuses/1")
                .id(1L)
                .nodeId("DES_kwDOA")
                .state(GitHubDeploymentStatusState.SUCCESS)
                .creator(creator())
                .description("Done")
                .environment("staging")
                .targetUrl("https://example.com")
                .createdAt(MOMENT)
                .updatedAt(MOMENT)
                .deploymentUrl(DEPLOYMENT_API + "/deployments/7007")
                .repositoryUrl(DEPLOYMENT_API)
                .build();
    }

    private static final String GIT_API = "https://api.github.com/repos/octocat/hello-world/git/refs/heads/main";

    static GitHubRepositoryRuleset rulesetWith(final List<GitHubRepositoryRule> rules) {
        final GitHubRepositoryRuleset ruleset = mock(GitHubRepositoryRuleset.class);
        lenient().when(ruleset.id()).thenReturn(RULESET_ID);
        lenient().when(ruleset.name()).thenReturn("protect-main");
        lenient().when(ruleset.target()).thenReturn(GitHubRepositoryRulesetTarget.BRANCH);
        lenient().when(ruleset.enforcement()).thenReturn(GitHubRepositoryRuleEnforcement.ACTIVE);
        lenient().when(ruleset.rules()).thenReturn(rules);
        lenient().when(ruleset.bypassActors()).thenReturn(List.of(mock(GitHubRepositoryRulesetBypassActor.class)));
        return ruleset;
    }

    static final long ACCOUNTS_KEY_ID = 41L;

    static final long INSTALLATION_ID = 81L;

    static final String EXTRAS_SHA = "a".repeat(40);

    private static final String HTML = "https://github.com/octocat/hello-world/security/";

    private static GitHubSimpleUser simpleUser() {
        return mock(
                GitHubSimpleUser.class,
                invocation -> "login".equals(invocation.getMethod().getName())
                        ? "octocat"
                        : RETURNS_DEFAULTS.answer(invocation));
    }
}
