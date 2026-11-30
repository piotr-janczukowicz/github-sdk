package io.github.piotr_janczukowicz.github.sdk;

import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.delete;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.get;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.patch;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.post;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.put;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireTarget.repository;
import static org.assertj.core.api.Assertions.assertThatCode;

import io.github.piotr_janczukowicz.github.api.actions.GitHubOrgVariableVisibility;
import io.github.piotr_janczukowicz.github.api.organizations.GitHubCreateOrgWebhookConfig;
import io.github.piotr_janczukowicz.github.api.organizations.GitHubCreateOrgWebhookPayloadBuilder;
import io.github.piotr_janczukowicz.github.api.organizations.GitHubOrganizationInvitationRole;
import io.github.piotr_janczukowicz.github.api.organizations.GitHubOrganizationMembershipRole;
import io.github.piotr_janczukowicz.github.api.packages.GitHubPackageType;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubCreateRepositoryInOrgPayloadBuilder;
import io.github.piotr_janczukowicz.github.api.teams.GitHubCreateTeamPayloadBuilder;
import io.github.piotr_janczukowicz.github.api.teams.GitHubTeamRole;
import io.github.piotr_janczukowicz.github.sdk.organizations.OrganizationInvitation;
import io.github.piotr_janczukowicz.github.sdk.organizations.OrganizationVariable;
import io.github.piotr_janczukowicz.github.sdk.organizations.OrganizationWebhook;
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
class OwnerWireTest {

    private static final String ORG = "/orgs/acme";
    private static final String TEAM = ORG + "/teams/core";
    private static final String USER = "/users/octocat";
    private static final String HOOK = ORG + "/hooks/61";
    private static final String VARIABLE = ORG + "/actions/variables/DEPLOY_ENV";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                get("Organization.find()", ORG, sdk -> sdk.organization("acme").find()),
                get(
                        "Organization.refresh()",
                        ORG,
                        sdk -> sdk.organization("acme").refresh()),
                get(
                        "Organization.repositories()",
                        ORG + "/repos",
                        sdk -> organization(sdk).repositories().toList()),
                post(
                        "Organization.createRepository(payload)",
                        ORG + "/repos",
                        sdk -> organization(sdk)
                                .createRepository(GitHubCreateRepositoryInOrgPayloadBuilder.builder()
                                        .name("new")
                                        .build())),
                get(
                        "Organization.members()",
                        ORG + "/members",
                        sdk -> organization(sdk).members().toList()),
                get("Organization.team(slug)", TEAM, sdk -> organization(sdk).team("core")),
                get(
                        "Organization.teams()",
                        ORG + "/teams",
                        sdk -> organization(sdk).teams().toList()),
                get(
                        "Organization.isMember(login)",
                        ORG + "/members/hubot",
                        sdk -> organization(sdk).isMember("hubot")),
                get(
                        "Organization.membership(login)",
                        ORG + "/memberships/hubot",
                        sdk -> organization(sdk).membership("hubot")),
                put(
                        "Organization.updateMembership(login, role)",
                        ORG + "/memberships/hubot",
                        sdk -> organization(sdk).updateMembership("hubot", GitHubOrganizationMembershipRole.MEMBER)),
                delete(
                        "Organization.removeMember(login)",
                        ORG + "/members/hubot",
                        sdk -> organization(sdk).removeMember("hubot")),
                get(
                        "Organization.outsideCollaborators()",
                        ORG + "/outside_collaborators",
                        sdk -> organization(sdk).outsideCollaborators().toList()),
                post(
                        "Organization.inviteByEmail(email, role)",
                        ORG + "/invitations",
                        sdk -> organization(sdk)
                                .inviteByEmail("new@example.com", GitHubOrganizationInvitationRole.DIRECT_MEMBER)),
                post(
                        "Organization.inviteUser(userId, role)",
                        ORG + "/invitations",
                        sdk -> organization(sdk).inviteUser(583_231L, GitHubOrganizationInvitationRole.ADMIN)),
                get(
                        "Organization.invitations()",
                        ORG + "/invitations",
                        sdk -> organization(sdk).invitations().toList()),
                post(
                        "Organization.createTeam(name)",
                        ORG + "/teams",
                        sdk -> organization(sdk).createTeam("core")),
                post(
                        "Organization.createTeam(payload)",
                        ORG + "/teams",
                        sdk -> organization(sdk)
                                .createTeam(GitHubCreateTeamPayloadBuilder.builder()
                                        .name("core")
                                        .build())),
                get(
                        "Organization.webhooks()",
                        ORG + "/hooks",
                        sdk -> organization(sdk).webhooks().toList()),
                get("Organization.webhook(id)", HOOK, sdk -> organization(sdk).webhook(61L)),
                post(
                        "Organization.createWebhook(payload)",
                        ORG + "/hooks",
                        sdk -> organization(sdk)
                                .createWebhook(GitHubCreateOrgWebhookPayloadBuilder.builder()
                                        .name("web")
                                        .config(new GitHubCreateOrgWebhookConfig(
                                                "https://example.com/hook", null, null, null, null, null))
                                        .build())),
                get(
                        "Organization.variables()",
                        ORG + "/actions/variables",
                        sdk -> organization(sdk).variables().toList()),
                get(
                        "Organization.variable(name)",
                        VARIABLE,
                        sdk -> organization(sdk).variable("DEPLOY_ENV")),
                post(
                        "Organization.createVariable(name, value, visibility)",
                        ORG + "/actions/variables",
                        sdk -> organization(sdk).createVariable("DEPLOY_ENV", "x", GitHubOrgVariableVisibility.ALL)),
                get(
                        "Organization.secrets()",
                        ORG + "/actions/secrets",
                        sdk -> organization(sdk).secrets().toList()),
                delete(
                        "Organization.deleteSecret(name)",
                        ORG + "/actions/secrets/TOKEN",
                        sdk -> organization(sdk).deleteSecret("TOKEN")),
                get(
                        "Organization.events()",
                        ORG + "/events",
                        sdk -> organization(sdk).events().toList()),
                get(
                        "Organization.registryPackages(type)",
                        ORG + "/packages",
                        sdk -> organization(sdk)
                                .registryPackages(GitHubPackageType.CONTAINER)
                                .toList()),
                get(
                        "Organization.registryPackage(type, name)",
                        ORG + "/packages/container/hello-image",
                        sdk -> organization(sdk).registryPackage(GitHubPackageType.CONTAINER, "hello-image")),
                get(
                        "Organization.advisories()",
                        ORG + "/security-advisories",
                        sdk -> organization(sdk).advisories().toList()),
                get(
                        "Organization.actionsCacheUsage()",
                        ORG + "/actions/cache/usage",
                        sdk -> organization(sdk).actionsCacheUsage()),
                get(
                        "Organization.actionsCacheUsageByRepository()",
                        ORG + "/actions/cache/usage-by-repository",
                        sdk -> organization(sdk).actionsCacheUsageByRepository().toList()),
                get(
                        "Organization.oidcSubjectClaim()",
                        ORG + "/actions/oidc/customization/sub",
                        sdk -> organization(sdk).oidcSubjectClaim()),
                put(
                        "Organization.updateOidcSubjectClaim(includeClaimKeys, isImmutableSubjectUsed)",
                        ORG + "/actions/oidc/customization/sub",
                        sdk -> organization(sdk).updateOidcSubjectClaim(List.of("repo"), null)),
                get(
                        "Organization.oidcCustomProperties()",
                        ORG + "/actions/oidc/customization/properties/repo",
                        sdk -> organization(sdk).oidcCustomProperties()),
                post(
                        "Organization.includeOidcCustomProperty(name)",
                        ORG + "/actions/oidc/customization/properties/repo",
                        sdk -> organization(sdk).includeOidcCustomProperty("team")),
                delete(
                        "Organization.excludeOidcCustomProperty(name)",
                        ORG + "/actions/oidc/customization/properties/repo/team",
                        sdk -> organization(sdk).excludeOidcCustomProperty("team")),
                get(
                        "Organization.projects()",
                        ORG + "/projectsV2",
                        sdk -> organization(sdk).projects().toList()),
                get(
                        "Organization.project(number)",
                        ORG + "/projectsV2/7",
                        sdk -> organization(sdk).project(7L)),
                delete(
                        "OrganizationInvitation.cancel()",
                        ORG + "/invitations/51",
                        sdk -> invitation(sdk).cancel()),
                get(
                        "OrganizationVariable.refresh()",
                        VARIABLE,
                        sdk -> organizationVariable(sdk).refresh()),
                patch(
                        "OrganizationVariable.update(value)",
                        VARIABLE,
                        sdk -> organizationVariable(sdk).update("y")),
                delete(
                        "OrganizationVariable.delete()",
                        VARIABLE,
                        sdk -> organizationVariable(sdk).delete()),
                get("OrganizationWebhook.refresh()", HOOK, sdk -> webhook(sdk).refresh()),
                patch(
                        "OrganizationWebhookUpdate.send()",
                        HOOK,
                        sdk -> webhook(sdk).update().active(false).send()),
                post(
                        "OrganizationWebhook.ping()",
                        HOOK + "/pings",
                        sdk -> webhook(sdk).ping()),
                get(
                        "OrganizationWebhook.deliveries()",
                        HOOK + "/deliveries",
                        sdk -> webhook(sdk).deliveries().toList()),
                delete("OrganizationWebhook.delete()", HOOK, sdk -> webhook(sdk).delete()),
                get(
                        "Team.members()",
                        TEAM + "/members",
                        sdk -> team(sdk).members().toList()),
                get(
                        "Team.repositories()",
                        TEAM + "/repos",
                        sdk -> team(sdk).repositories().toList()),
                get(
                        "Team.childTeams()",
                        TEAM + "/teams",
                        sdk -> team(sdk).childTeams().toList()),
                patch(
                        "TeamUpdate.send()",
                        TEAM,
                        sdk -> team(sdk).update().description("Core team").send()),
                delete("Team.delete()", TEAM, sdk -> team(sdk).delete()),
                put(
                        "Team.addMember(login)",
                        TEAM + "/memberships/hubot",
                        sdk -> team(sdk).addMember("hubot")),
                put(
                        "Team.addMember(login, role)",
                        TEAM + "/memberships/hubot",
                        sdk -> team(sdk).addMember("hubot", GitHubTeamRole.MAINTAINER)),
                delete(
                        "Team.removeMember(login)",
                        TEAM + "/memberships/hubot",
                        sdk -> team(sdk).removeMember("hubot")),
                get(
                        "Team.membership(login)",
                        TEAM + "/memberships/hubot",
                        sdk -> team(sdk).membership("hubot")),
                put(
                        "Team.addRepository(repository)",
                        TEAM + "/repos/octocat/hello-world",
                        sdk -> team(sdk).addRepository(repository(sdk))),
                put(
                        "Team.addRepository(repository, permission)",
                        TEAM + "/repos/octocat/hello-world",
                        sdk -> team(sdk).addRepository(repository(sdk), "push")),
                delete(
                        "Team.removeRepository(repository)",
                        TEAM + "/repos/octocat/hello-world",
                        sdk -> team(sdk).removeRepository(repository(sdk))),
                get(
                        "User.followers()",
                        USER + "/followers",
                        sdk -> user(sdk).followers().toList()),
                get(
                        "User.following()",
                        USER + "/following",
                        sdk -> user(sdk).following().toList()),
                get("User.sshKeys()", USER + "/keys", sdk -> user(sdk).sshKeys().toList()),
                get(
                        "User.gpgKeys()",
                        USER + "/gpg_keys",
                        sdk -> user(sdk).gpgKeys().toList()),
                get(
                        "User.signingKeys()",
                        USER + "/ssh_signing_keys",
                        sdk -> user(sdk).signingKeys().toList()),
                get(
                        "User.socialAccounts()",
                        USER + "/social_accounts",
                        sdk -> user(sdk).socialAccounts().toList()),
                get("User.gists()", USER + "/gists", sdk -> user(sdk).gists().toList()),
                get(
                        "User.repositories()",
                        USER + "/repos",
                        sdk -> user(sdk).repositories().toList()),
                get(
                        "User.starredRepositories()",
                        USER + "/starred",
                        sdk -> user(sdk).starredRepositories().toList()),
                get(
                        "User.watchedRepositories()",
                        USER + "/subscriptions",
                        sdk -> user(sdk).watchedRepositories().toList()),
                get(
                        "User.organizations()",
                        USER + "/orgs",
                        sdk -> user(sdk).organizations().toList()),
                get(
                        "User.events()",
                        USER + "/events/public",
                        sdk -> user(sdk).events().toList()),
                get(
                        "User.receivedEvents()",
                        USER + "/received_events/public",
                        sdk -> user(sdk).receivedEvents().toList()),
                get(
                        "User.registryPackages(type)",
                        USER + "/packages",
                        sdk -> user(sdk)
                                .registryPackages(GitHubPackageType.CONTAINER)
                                .toList()),
                get(
                        "User.registryPackage(type, name)",
                        USER + "/packages/container/hello-image",
                        sdk -> user(sdk).registryPackage(GitHubPackageType.CONTAINER, "hello-image")),
                get(
                        "User.projects()",
                        USER + "/projectsV2",
                        sdk -> user(sdk).projects().toList()),
                get(
                        "User.project(number)",
                        USER + "/projectsV2/7",
                        sdk -> user(sdk).project(7L)));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) {
        assertThatCode(() -> WireSweep.run(HTTP, call)).doesNotThrowAnyException();
    }

    private static Organization organization(final GitHubSdk sdk) {
        return sdk.organization(SdkFixtures.ORG);
    }

    private static Team team(final GitHubSdk sdk) {
        return new Team(organization(sdk), SdkFixtures.team());
    }

    private static User user(final GitHubSdk sdk) {
        return new User(sdk, SdkFixtures.userView());
    }

    private static OrganizationInvitation invitation(final GitHubSdk sdk) {
        return new OrganizationInvitation(organization(sdk), SdkFixtures.invitation());
    }

    private static OrganizationVariable organizationVariable(final GitHubSdk sdk) {
        return new OrganizationVariable(organization(sdk), SdkFixtures.variable());
    }

    private static OrganizationWebhook webhook(final GitHubSdk sdk) {
        return new OrganizationWebhook(organization(sdk), SdkFixtures.hook());
    }
}
