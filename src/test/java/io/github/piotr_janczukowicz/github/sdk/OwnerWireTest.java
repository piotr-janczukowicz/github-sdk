package io.github.piotr_janczukowicz.github.sdk;

import static io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall.call;
import static io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall.repository;
import static io.github.piotr_janczukowicz.http.HttpMethod.DELETE;
import static io.github.piotr_janczukowicz.http.HttpMethod.GET;
import static io.github.piotr_janczukowicz.http.HttpMethod.PATCH;
import static io.github.piotr_janczukowicz.http.HttpMethod.POST;
import static io.github.piotr_janczukowicz.http.HttpMethod.PUT;

import io.github.piotr_janczukowicz.github.api.actions.GitHubOrgVariableVisibility;
import io.github.piotr_janczukowicz.github.api.organizations.GitHubCreateOrgWebhookConfig;
import io.github.piotr_janczukowicz.github.api.organizations.GitHubCreateOrgWebhookPayloadBuilder;
import io.github.piotr_janczukowicz.github.api.organizations.GitHubOrganizationInvitationRole;
import io.github.piotr_janczukowicz.github.api.organizations.GitHubOrganizationMembershipRole;
import io.github.piotr_janczukowicz.github.api.organizations.GitHubUpdateOrgWebhookPayloadBuilder;
import io.github.piotr_janczukowicz.github.api.packages.GitHubPackageType;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubCreateRepositoryInOrgPayloadBuilder;
import io.github.piotr_janczukowicz.github.api.teams.GitHubCreateTeamPayloadBuilder;
import io.github.piotr_janczukowicz.github.api.teams.GitHubTeamRole;
import io.github.piotr_janczukowicz.github.api.teams.GitHubUpdateTeamPayloadBuilder;
import io.github.piotr_janczukowicz.github.sdk.fixtures.AccountsFixtures;
import io.github.piotr_janczukowicz.github.sdk.fixtures.OrganizationFixtures;
import io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall;
import io.github.piotr_janczukowicz.github.sdk.organizations.OrganizationInvitation;
import io.github.piotr_janczukowicz.github.sdk.organizations.OrganizationVariable;
import io.github.piotr_janczukowicz.github.sdk.organizations.OrganizationWebhook;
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
                call(
                        "Organization.find()",
                        GET,
                        ORG,
                        sdk -> sdk.organization("acme").find()),
                call(
                        "Organization.refresh()",
                        GET,
                        ORG,
                        sdk -> sdk.organization("acme").refresh()),
                call(
                        "Organization.repositories()",
                        GET,
                        ORG + "/repos",
                        sdk -> organization(sdk).repositories().toList()),
                call(
                        "Organization.createRepository(payload)",
                        POST,
                        ORG + "/repos",
                        sdk -> organization(sdk)
                                .createRepository(GitHubCreateRepositoryInOrgPayloadBuilder.builder()
                                        .name("new")
                                        .build())),
                call(
                        "Organization.members()",
                        GET,
                        ORG + "/members",
                        sdk -> organization(sdk).members().toList()),
                call(
                        "Organization.team(slug)",
                        GET,
                        TEAM,
                        sdk -> organization(sdk).team("core")),
                call(
                        "Organization.teams()",
                        GET,
                        ORG + "/teams",
                        sdk -> organization(sdk).teams().toList()),
                call(
                        "Organization.isMember(login)",
                        GET,
                        ORG + "/members/hubot",
                        sdk -> organization(sdk).isMember("hubot")),
                call(
                        "Organization.membership(login)",
                        GET,
                        ORG + "/memberships/hubot",
                        sdk -> organization(sdk).membership("hubot")),
                call(
                        "Organization.updateMembership(login, role)",
                        PUT,
                        ORG + "/memberships/hubot",
                        sdk -> organization(sdk).updateMembership("hubot", GitHubOrganizationMembershipRole.MEMBER)),
                call(
                        "Organization.removeMember(login)",
                        DELETE,
                        ORG + "/members/hubot",
                        sdk -> organization(sdk).removeMember("hubot")),
                call(
                        "Organization.outsideCollaborators()",
                        GET,
                        ORG + "/outside_collaborators",
                        sdk -> organization(sdk).outsideCollaborators().toList()),
                call(
                        "Organization.inviteByEmail(email, role)",
                        POST,
                        ORG + "/invitations",
                        sdk -> organization(sdk)
                                .inviteByEmail("new@example.com", GitHubOrganizationInvitationRole.DIRECT_MEMBER)),
                call(
                        "Organization.inviteUser(userId, role)",
                        POST,
                        ORG + "/invitations",
                        sdk -> organization(sdk).inviteUser(583_231L, GitHubOrganizationInvitationRole.ADMIN)),
                call(
                        "Organization.invitations()",
                        GET,
                        ORG + "/invitations",
                        sdk -> organization(sdk).invitations().toList()),
                call(
                        "Organization.createTeam(name)",
                        POST,
                        ORG + "/teams",
                        sdk -> organization(sdk).createTeam("core")),
                call(
                        "Organization.createTeam(payload)",
                        POST,
                        ORG + "/teams",
                        sdk -> organization(sdk)
                                .createTeam(GitHubCreateTeamPayloadBuilder.builder()
                                        .name("core")
                                        .build())),
                call(
                        "Organization.webhooks()",
                        GET,
                        ORG + "/hooks",
                        sdk -> organization(sdk).webhooks().toList()),
                call(
                        "Organization.webhook(id)",
                        GET,
                        HOOK,
                        sdk -> organization(sdk).webhook(61L)),
                call(
                        "Organization.createWebhook(payload)",
                        POST,
                        ORG + "/hooks",
                        sdk -> organization(sdk)
                                .createWebhook(GitHubCreateOrgWebhookPayloadBuilder.builder()
                                        .name("web")
                                        .config(new GitHubCreateOrgWebhookConfig(
                                                "https://example.com/hook", null, null, null, null, null))
                                        .build())),
                call(
                        "Organization.variables()",
                        GET,
                        ORG + "/actions/variables",
                        sdk -> organization(sdk).variables().toList()),
                call(
                        "Organization.variable(name)",
                        GET,
                        VARIABLE,
                        sdk -> organization(sdk).variable("DEPLOY_ENV")),
                call(
                        "Organization.createVariable(name, value, visibility)",
                        POST,
                        ORG + "/actions/variables",
                        sdk -> organization(sdk).createVariable("DEPLOY_ENV", "x", GitHubOrgVariableVisibility.ALL)),
                call(
                        "Organization.secrets()",
                        GET,
                        ORG + "/actions/secrets",
                        sdk -> organization(sdk).secrets().toList()),
                call(
                        "Organization.deleteSecret(name)",
                        DELETE,
                        ORG + "/actions/secrets/TOKEN",
                        sdk -> organization(sdk).deleteSecret("TOKEN")),
                call(
                        "Organization.events()",
                        GET,
                        ORG + "/events",
                        sdk -> organization(sdk).events().toList()),
                call(
                        "Organization.registryPackages(type)",
                        GET,
                        ORG + "/packages",
                        sdk -> organization(sdk)
                                .registryPackages(GitHubPackageType.CONTAINER)
                                .toList()),
                call(
                        "Organization.registryPackage(type, name)",
                        GET,
                        ORG + "/packages/container/hello-image",
                        sdk -> organization(sdk).registryPackage(GitHubPackageType.CONTAINER, "hello-image")),
                call(
                        "Organization.advisories()",
                        GET,
                        ORG + "/security-advisories",
                        sdk -> organization(sdk).advisories().toList()),
                call(
                        "Organization.actionsCacheUsage()",
                        GET,
                        ORG + "/actions/cache/usage",
                        sdk -> organization(sdk).actionsCacheUsage()),
                call(
                        "Organization.actionsCacheUsageByRepository()",
                        GET,
                        ORG + "/actions/cache/usage-by-repository",
                        sdk -> organization(sdk).actionsCacheUsageByRepository().toList()),
                call(
                        "Organization.oidcSubjectClaim()",
                        GET,
                        ORG + "/actions/oidc/customization/sub",
                        sdk -> organization(sdk).oidcSubjectClaim()),
                call(
                        "Organization.updateOidcSubjectClaim(includeClaimKeys, isImmutableSubjectUsed)",
                        PUT,
                        ORG + "/actions/oidc/customization/sub",
                        sdk -> organization(sdk).updateOidcSubjectClaim(List.of("repo"), null)),
                call(
                        "Organization.oidcCustomProperties()",
                        GET,
                        ORG + "/actions/oidc/customization/properties/repo",
                        sdk -> organization(sdk).oidcCustomProperties()),
                call(
                        "Organization.includeOidcCustomProperty(propertyName)",
                        POST,
                        ORG + "/actions/oidc/customization/properties/repo",
                        sdk -> organization(sdk).includeOidcCustomProperty("team")),
                call(
                        "Organization.excludeOidcCustomProperty(propertyName)",
                        DELETE,
                        ORG + "/actions/oidc/customization/properties/repo/team",
                        sdk -> organization(sdk).excludeOidcCustomProperty("team")),
                call(
                        "Organization.projects()",
                        GET,
                        ORG + "/projectsV2",
                        sdk -> organization(sdk).projects().toList()),
                call(
                        "Organization.project(number)",
                        GET,
                        ORG + "/projectsV2/7",
                        sdk -> organization(sdk).project(7L)),
                call(
                        "OrganizationInvitation.cancel()",
                        DELETE,
                        ORG + "/invitations/51",
                        sdk -> invitation(sdk).cancel()),
                call(
                        "OrganizationVariable.refresh()",
                        GET,
                        VARIABLE,
                        sdk -> organizationVariable(sdk).refresh()),
                call(
                        "OrganizationVariable.update(value)",
                        PATCH,
                        VARIABLE,
                        sdk -> organizationVariable(sdk).update("y")),
                call(
                        "OrganizationVariable.delete()",
                        DELETE,
                        VARIABLE,
                        sdk -> organizationVariable(sdk).delete()),
                call(
                        "OrganizationWebhook.refresh()",
                        GET,
                        HOOK,
                        sdk -> webhook(sdk).refresh()),
                call(
                        "OrganizationWebhook.update(payload)",
                        PATCH,
                        HOOK,
                        sdk -> webhook(sdk)
                                .update(GitHubUpdateOrgWebhookPayloadBuilder.builder()
                                        .build())),
                call(
                        "OrganizationWebhook.ping()",
                        POST,
                        HOOK + "/pings",
                        sdk -> webhook(sdk).ping()),
                call(
                        "OrganizationWebhook.deliveries()",
                        GET,
                        HOOK + "/deliveries",
                        sdk -> webhook(sdk).deliveries().toList()),
                call(
                        "OrganizationWebhook.delete()",
                        DELETE,
                        HOOK,
                        sdk -> webhook(sdk).delete()),
                call(
                        "Team.members()",
                        GET,
                        TEAM + "/members",
                        sdk -> team(sdk).members().toList()),
                call(
                        "Team.repositories()",
                        GET,
                        TEAM + "/repos",
                        sdk -> team(sdk).repositories().toList()),
                call(
                        "Team.childTeams()",
                        GET,
                        TEAM + "/teams",
                        sdk -> team(sdk).childTeams().toList()),
                call(
                        "Team.update(payload)",
                        PATCH,
                        TEAM,
                        sdk -> team(sdk)
                                .update(GitHubUpdateTeamPayloadBuilder.builder().build())),
                call("Team.delete()", DELETE, TEAM, sdk -> team(sdk).delete()),
                call(
                        "Team.addMember(login)",
                        PUT,
                        TEAM + "/memberships/hubot",
                        sdk -> team(sdk).addMember("hubot")),
                call(
                        "Team.addMember(login, role)",
                        PUT,
                        TEAM + "/memberships/hubot",
                        sdk -> team(sdk).addMember("hubot", GitHubTeamRole.MAINTAINER)),
                call(
                        "Team.removeMember(login)",
                        DELETE,
                        TEAM + "/memberships/hubot",
                        sdk -> team(sdk).removeMember("hubot")),
                call(
                        "Team.membership(login)",
                        GET,
                        TEAM + "/memberships/hubot",
                        sdk -> team(sdk).membership("hubot")),
                call(
                        "Team.addRepository(repository)",
                        PUT,
                        TEAM + "/repos/octocat/hello-world",
                        sdk -> team(sdk).addRepository(repository(sdk))),
                call(
                        "Team.addRepository(repository, permission)",
                        PUT,
                        TEAM + "/repos/octocat/hello-world",
                        sdk -> team(sdk).addRepository(repository(sdk), "push")),
                call(
                        "Team.removeRepository(repository)",
                        DELETE,
                        TEAM + "/repos/octocat/hello-world",
                        sdk -> team(sdk).removeRepository(repository(sdk))),
                call(
                        "User.followers()",
                        GET,
                        USER + "/followers",
                        sdk -> user(sdk).followers().toList()),
                call(
                        "User.following()",
                        GET,
                        USER + "/following",
                        sdk -> user(sdk).following().toList()),
                call(
                        "User.sshKeys()",
                        GET,
                        USER + "/keys",
                        sdk -> user(sdk).sshKeys().toList()),
                call(
                        "User.gpgKeys()",
                        GET,
                        USER + "/gpg_keys",
                        sdk -> user(sdk).gpgKeys().toList()),
                call(
                        "User.signingKeys()",
                        GET,
                        USER + "/ssh_signing_keys",
                        sdk -> user(sdk).signingKeys().toList()),
                call(
                        "User.socialAccounts()",
                        GET,
                        USER + "/social_accounts",
                        sdk -> user(sdk).socialAccounts().toList()),
                call(
                        "User.gists()",
                        GET,
                        USER + "/gists",
                        sdk -> user(sdk).gists().toList()),
                call(
                        "User.repositories()",
                        GET,
                        USER + "/repos",
                        sdk -> user(sdk).repositories().toList()),
                call(
                        "User.starredRepositories()",
                        GET,
                        USER + "/starred",
                        sdk -> user(sdk).starredRepositories().toList()),
                call(
                        "User.watchedRepositories()",
                        GET,
                        USER + "/subscriptions",
                        sdk -> user(sdk).watchedRepositories().toList()),
                call(
                        "User.organizations()",
                        GET,
                        USER + "/orgs",
                        sdk -> user(sdk).organizations().toList()),
                call(
                        "User.events()",
                        GET,
                        USER + "/events/public",
                        sdk -> user(sdk).events().toList()),
                call(
                        "User.receivedEvents()",
                        GET,
                        USER + "/received_events/public",
                        sdk -> user(sdk).receivedEvents().toList()),
                call(
                        "User.registryPackages(type)",
                        GET,
                        USER + "/packages",
                        sdk -> user(sdk)
                                .registryPackages(GitHubPackageType.CONTAINER)
                                .toList()),
                call(
                        "User.registryPackage(type, name)",
                        GET,
                        USER + "/packages/container/hello-image",
                        sdk -> user(sdk).registryPackage(GitHubPackageType.CONTAINER, "hello-image")),
                call(
                        "User.projects()",
                        GET,
                        USER + "/projectsV2",
                        sdk -> user(sdk).projects().toList()),
                call(
                        "User.project(number)",
                        GET,
                        USER + "/projectsV2/7",
                        sdk -> user(sdk).project(7L)));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheWire_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        call.reach(HTTP);
    }

    private static Organization organization(final GitHubSdk sdk) {
        return sdk.organization(OrganizationFixtures.ORG);
    }

    private static Team team(final GitHubSdk sdk) {
        return new Team(organization(sdk), OrganizationFixtures.team());
    }

    private static User user(final GitHubSdk sdk) {
        return new User(sdk, AccountsFixtures.userView());
    }

    private static OrganizationInvitation invitation(final GitHubSdk sdk) {
        return new OrganizationInvitation(organization(sdk), OrganizationFixtures.invitation());
    }

    private static OrganizationVariable organizationVariable(final GitHubSdk sdk) {
        return new OrganizationVariable(organization(sdk), OrganizationFixtures.variable());
    }

    private static OrganizationWebhook webhook(final GitHubSdk sdk) {
        return new OrganizationWebhook(organization(sdk), OrganizationFixtures.hook());
    }
}
