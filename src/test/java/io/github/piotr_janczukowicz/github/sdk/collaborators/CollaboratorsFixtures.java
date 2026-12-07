package io.github.piotr_janczukowicz.github.sdk.collaborators;

import static org.mockito.Mockito.RETURNS_DEFAULTS;
import static org.mockito.Mockito.mock;

import io.github.piotr_janczukowicz.github.api.collaborators.GitHubCollaborator;
import io.github.piotr_janczukowicz.github.api.collaborators.GitHubCollaboratorBuilder;
import io.github.piotr_janczukowicz.github.api.collaborators.GitHubRepositoryInvitation;
import io.github.piotr_janczukowicz.github.api.collaborators.GitHubRepositoryInvitationBuilder;
import io.github.piotr_janczukowicz.github.api.collaborators.GitHubRepositoryInvitationPermission;
import io.github.piotr_janczukowicz.github.api.common.GitHubMinimalRepository;
import io.github.piotr_janczukowicz.github.api.common.GitHubSimpleUser;
import java.time.Instant;

final class CollaboratorsFixtures {

    private CollaboratorsFixtures() {
        throw new UnsupportedOperationException("Utility class");
    }

    static final long INVITATION_ID = 9009L;

    private static final String USERS = "https://api.github.com/users/hubot";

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

    static GitHubRepositoryInvitation invitation() {
        return GitHubRepositoryInvitationBuilder.builder()
                .id(INVITATION_ID)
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

    private static GitHubSimpleUser simpleUser() {
        return mock(
                GitHubSimpleUser.class,
                invocation -> "login".equals(invocation.getMethod().getName())
                        ? "octocat"
                        : RETURNS_DEFAULTS.answer(invocation));
    }
}
