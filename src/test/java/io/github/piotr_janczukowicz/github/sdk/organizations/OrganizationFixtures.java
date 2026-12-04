package io.github.piotr_janczukowicz.github.sdk.organizations;

import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;

import io.github.piotr_janczukowicz.github.api.common.GitHubOrganizationActionsVariable;
import io.github.piotr_janczukowicz.github.api.common.GitHubOrganizationActionsVariableVisibility;
import io.github.piotr_janczukowicz.github.api.common.GitHubOrganizationInvitation;
import io.github.piotr_janczukowicz.github.api.common.GitHubSimpleUser;
import io.github.piotr_janczukowicz.github.api.common.GitHubTeam;
import io.github.piotr_janczukowicz.github.api.organizations.GitHubOrgHook;
import io.github.piotr_janczukowicz.github.api.teams.GitHubTeamFull;
import java.time.Instant;
import java.util.List;

final class OrganizationFixtures {

    private OrganizationFixtures() {
        throw new UnsupportedOperationException("Utility class");
    }

    static final String ORG = "acme";

    static final String SLUG = "core";

    static final long INVITATION_ID = 51L;

    static final long HOOK_ID = 61L;

    private static final Instant MOMENT = Instant.parse("2026-11-05T10:00:00Z");

    static GitHubTeamFull team() {
        final GitHubTeamFull team = mock(GitHubTeamFull.class);
        lenient().when(team.slug()).thenReturn(SLUG);
        lenient().when(team.name()).thenReturn("Core");
        return team;
    }

    static GitHubTeam listedTeam(final String slug) {
        final GitHubTeam listed = mock(GitHubTeam.class);
        lenient().when(listed.slug()).thenReturn(slug);
        return listed;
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

    static GitHubOrgHook hook() {
        final GitHubOrgHook hook = mock(GitHubOrgHook.class);
        lenient().when(hook.id()).thenReturn(HOOK_ID);
        lenient().when(hook.events()).thenReturn(List.of("push"));
        lenient().when(hook.active()).thenReturn(true);
        return hook;
    }

    static GitHubOrganizationActionsVariable variable() {
        return new GitHubOrganizationActionsVariable(
                "DEPLOY_ENV", "staging", MOMENT, MOMENT, GitHubOrganizationActionsVariableVisibility.ALL, null);
    }
}
