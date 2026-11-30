package io.github.piotr_janczukowicz.github.sdk;

import static io.github.piotr_janczukowicz.github.sdk.internal.Resources.requirePresent;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNotBlank;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.teams.GitHubTeamFull;
import io.github.piotr_janczukowicz.github.api.teams.GitHubTeamMembership;
import io.github.piotr_janczukowicz.github.api.teams.GitHubTeamNotificationSetting;
import io.github.piotr_janczukowicz.github.api.teams.GitHubTeamPrivacy;
import io.github.piotr_janczukowicz.github.api.teams.GitHubTeamRole;
import io.github.piotr_janczukowicz.github.api.teams.GitHubUpdateTeamPayload;
import io.github.piotr_janczukowicz.github.api.teams.GitHubUpsertTeamMembershipPayload;
import io.github.piotr_janczukowicz.github.api.teams.GitHubUpsertTeamRepositoryPermissionPayload;
import io.github.piotr_janczukowicz.github.sdk.internal.Handles;
import io.github.piotr_janczukowicz.github.sdk.internal.Internals;
import java.io.IOException;
import java.time.Instant;
import java.util.Optional;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;

/**
 * A team of an {@link Organization}. The object is immutable and is either loaded or a handle. A loaded team holds
 * GitHub's response, and {@link #response()} gives it complete for every field the accessors here do not cover. A
 * handle, such as the parent of a team or a team listed with a repository, holds only the organization and the slug:
 * {@link #organization()}, {@link #slug()}, the listings, the actions and {@link #find()} work on it, and the other
 * accessors and {@link #response()} throw {@link IllegalStateException} until {@link #find()} loads the team.
 */
public final class Team {

    private static final String LOGIN = "login";
    private static final String REPOSITORY = "repository";

    static {
        Internals.registerTeamFactory(Team::new);
    }

    private final Organization organization;
    private final String slug;
    private final @Nullable GitHubTeamFull response;

    Team(final Organization organization, final GitHubTeamFull response) {
        this(organization, requireNonNull(response, "response").slug(), response);
    }

    private Team(final Organization organization, final String slug) {
        this(organization, requireNotBlank(slug, "slug"), null);
    }

    private Team(final Organization organization, final String slug, final @Nullable GitHubTeamFull response) {
        this.organization = requireNonNull(organization, "organization");
        this.slug = slug;
        this.response = response;
    }

    /**
     * Returns the organization the team belongs to.
     *
     * @return the organization
     */
    public Organization organization() {
        return organization;
    }

    /**
     * Returns the team slug.
     *
     * @return the slug
     */
    public String slug() {
        return slug;
    }

    /**
     * Loads the team ({@code GET /orgs/{org}/teams/{team_slug}}). This object is not changed.
     *
     * @return the loaded team, or empty when GitHub answers HTTP 404
     * @throws IOException if the transport fails
     */
    public Optional<Team> find() throws IOException {
        return organization.team(slug);
    }

    /**
     * Returns the team name.
     *
     * @return the name
     * @throws IllegalStateException if this is a handle that was not loaded with {@link #find()}
     */
    public String name() {
        return loaded().name();
    }

    /**
     * Lists the members ({@code GET /orgs/{org}/teams/{team_slug}/members}). The users are handles; call
     * {@link User#find()} to load one, and {@link #membership(String)} for a member's role. The stream is lazy and can
     * be used once.
     *
     * @return the members
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<User> members() throws IOException {
        return Handles.members(
                organization.sdk(), github().teams().members().listMembersInOrg(organization.login(), slug()).stream());
    }

    /**
     * Lists the repositories the team can access ({@code GET /orgs/{org}/teams/{team_slug}/repos}). The repositories
     * are handles built from GitHub's list and hold no data; call {@link Repository#find()} to load one. The stream is
     * lazy and can be used once.
     *
     * @return the repository handles
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<Repository> repositories() throws IOException {
        return github().teams().team().listReposInOrg(organization.login(), slug()).stream()
                .map(listed -> organization.sdk().repository(listed.owner().login(), listed.name()));
    }

    /**
     * Lists the child teams ({@code GET /orgs/{org}/teams/{team_slug}/teams}). GitHub's list holds only a summary of
     * each team, so every listed team is loaded with one more request as the stream reaches it; a {@code limit} on the
     * stream bounds the cost. A transport failure during iteration is an {@link java.io.UncheckedIOException}, and a
     * listed team that is gone before it is loaded is skipped. The stream is lazy and can be used once.
     *
     * @return the child teams
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<Team> childTeams() throws IOException {
        return github().teams().team().listChildInOrg(organization.login(), slug()).stream()
                .map(organization::loadTeam)
                .flatMap(Optional::stream);
    }

    /**
     * Loads the team ({@code GET /orgs/{org}/teams/{team_slug}}), whether this object is loaded or a handle. This
     * object is not changed.
     *
     * @return the team as GitHub holds it now
     * @throws IllegalStateException if the team is gone
     * @throws IOException if the transport fails
     */
    public Team refresh() throws IOException {
        return requirePresent(find(), "Team " + slug);
    }

    /**
     * Starts a change of the name, description, privacy, notification setting or parent team. Nothing is sent until
     * {@link TeamUpdate#send()}.
     *
     * @return the update builder
     */
    public TeamUpdate update() {
        return new TeamUpdate(this);
    }

    /**
     * Deletes the team ({@code DELETE /orgs/{org}/teams/{team_slug}}).
     *
     * @throws IOException if the transport fails
     */
    public void delete() throws IOException {
        github().teams().team().deleteInOrg(organization.login(), slug());
    }

    /**
     * Adds a user to the team as a regular member. GitHub's endpoint is an upsert, so this also sets the role of an
     * existing maintainer to member; check {@link #membership(String)} first or use {@link #addMember(String,
     * GitHubTeamRole)} to keep a role. See {@link #addMember(String, GitHubTeamRole)}.
     *
     * @param login the login of the user
     * @return the membership as GitHub holds it afterwards
     * @throws NullPointerException if {@code login} is {@code null}
     * @throws IllegalArgumentException if {@code login} is blank
     * @throws IOException if the transport fails
     */
    public GitHubTeamMembership addMember(final String login) throws IOException {
        return github().teams()
                .members()
                .addOrUpdateMembershipForUserInOrg(organization.login(), slug(), requireNotBlank(login, LOGIN));
    }

    /**
     * Adds a user to the team or changes their role ({@code PUT /orgs/{org}/teams/{team_slug}/memberships/{username}}).
     * A user who is not a member of the organization receives an invitation, and the membership is pending until they
     * accept.
     *
     * @param login the login of the user
     * @param role the role in the team
     * @return the membership as GitHub holds it afterwards
     * @throws NullPointerException if {@code login} or {@code role} is {@code null}
     * @throws IllegalArgumentException if {@code login} is blank
     * @throws IOException if the transport fails
     */
    public GitHubTeamMembership addMember(final String login, final GitHubTeamRole role) throws IOException {
        return github().teams()
                .members()
                .addOrUpdateMembershipForUserInOrg(
                        organization.login(),
                        slug(),
                        requireNotBlank(login, LOGIN),
                        new GitHubUpsertTeamMembershipPayload(requireNonNull(role, "role")));
    }

    /**
     * Removes a user from the team ({@code DELETE /orgs/{org}/teams/{team_slug}/memberships/{username}}).
     *
     * @param login the login of the user
     * @throws NullPointerException if {@code login} is {@code null}
     * @throws IllegalArgumentException if {@code login} is blank
     * @throws IOException if the transport fails
     */
    public void removeMember(final String login) throws IOException {
        github().teams()
                .members()
                .removeMembershipForUserInOrg(organization.login(), slug(), requireNotBlank(login, LOGIN));
    }

    /**
     * Loads the membership of a user in the team ({@code GET /orgs/{org}/teams/{team_slug}/memberships/{username}}) as
     * GitHub returns it.
     *
     * @param login the login of the user
     * @return the membership, or empty when the user has none or GitHub answers HTTP 404
     * @throws NullPointerException if {@code login} is {@code null}
     * @throws IllegalArgumentException if {@code login} is blank
     * @throws IOException if the transport fails
     */
    public Optional<GitHubTeamMembership> membership(final String login) throws IOException {
        return github().teams()
                .members()
                .getMembershipForUserInOrg(organization.login(), slug(), requireNotBlank(login, LOGIN));
    }

    /**
     * Gives the team access to a repository with the permission the organization sets by default. See
     * {@link #addRepository(Repository, String)}.
     *
     * @param repository the repository
     * @throws NullPointerException if {@code repository} is {@code null}
     * @throws IOException if the transport fails
     */
    public void addRepository(final Repository repository) throws IOException {
        final Repository target = requireNonNull(repository, REPOSITORY);
        github().teams()
                .team()
                .addOrUpdateRepoPermissionsInOrg(organization.login(), slug(), target.owner(), target.name());
    }

    /**
     * Gives the team access to a repository, or changes its permission ({@code PUT
     * /orgs/{org}/teams/{team_slug}/repos/{owner}/{repo}}).
     *
     * @param repository the repository
     * @param permission the permission of the team on the repository: {@code pull}, {@code triage}, {@code push},
     *     {@code maintain}, {@code admin}, or the name of a custom repository role of the organization
     * @throws NullPointerException if {@code repository} or {@code permission} is {@code null}
     * @throws IllegalArgumentException if {@code permission} is blank
     * @throws IOException if the transport fails
     */
    public void addRepository(final Repository repository, final String permission) throws IOException {
        final Repository target = requireNonNull(repository, REPOSITORY);
        github().teams()
                .team()
                .addOrUpdateRepoPermissionsInOrg(
                        organization.login(),
                        slug(),
                        target.owner(),
                        target.name(),
                        new GitHubUpsertTeamRepositoryPermissionPayload(requireNotBlank(permission, "permission")));
    }

    /**
     * Takes a repository away from the team ({@code DELETE /orgs/{org}/teams/{team_slug}/repos/{owner}/{repo}}).
     *
     * @param repository the repository
     * @throws NullPointerException if {@code repository} is {@code null}
     * @throws IOException if the transport fails
     */
    public void removeRepository(final Repository repository) throws IOException {
        final Repository target = requireNonNull(repository, REPOSITORY);
        github().teams().team().removeRepoInOrg(organization.login(), slug(), target.owner(), target.name());
    }

    /**
     * Returns the description.
     *
     * @return the description, or empty when the team has none
     * @throws IllegalStateException if this is a handle that was not loaded with {@link #find()}
     */
    public Optional<String> description() {
        return Optional.ofNullable(loaded().description());
    }

    /**
     * Returns who can see the team: only its members (secret) or every member of the organization (closed).
     *
     * @return the privacy, or empty when GitHub gives none
     * @throws IllegalStateException if this is a handle that was not loaded with {@link #find()}
     */
    public Optional<GitHubTeamPrivacy> privacy() {
        return Optional.ofNullable(loaded().privacy());
    }

    /**
     * Returns whether the members are notified when the team is mentioned.
     *
     * @return the notification setting, or empty when GitHub gives none
     * @throws IllegalStateException if this is a handle that was not loaded with {@link #find()}
     */
    public Optional<GitHubTeamNotificationSetting> notificationSetting() {
        return Optional.ofNullable(loaded().notificationSetting());
    }

    /**
     * Returns the team this team is nested under.
     *
     * @return a handle of the parent team in the same organization, or empty when the team is not nested
     * @throws IllegalStateException if this is a handle that was not loaded with {@link #find()}
     */
    public Optional<Team> parent() {
        return Optional.ofNullable(loaded().parent()).map(parent -> new Team(organization, parent.slug()));
    }

    /**
     * Returns the time the team was created.
     *
     * @return the creation time
     * @throws IllegalStateException if this is a handle that was not loaded with {@link #find()}
     */
    public Instant createdAt() {
        return loaded().createdAt();
    }

    /**
     * Returns the time the team was last updated.
     *
     * @return the time of the last update
     * @throws IllegalStateException if this is a handle that was not loaded with {@link #find()}
     */
    public Instant updatedAt() {
        return loaded().updatedAt();
    }

    /**
     * Returns the complete response this object was built from.
     *
     * @return the response record
     * @throws IllegalStateException if this is a handle that was not loaded with {@link #find()}
     */
    public GitHubTeamFull response() {
        return loaded();
    }

    Team apply(final GitHubUpdateTeamPayload payload) throws IOException {
        return new Team(organization, github().teams().team().updateInOrg(organization.login(), slug(), payload));
    }

    private GitHubTeamFull loaded() {
        if (response == null) {
            throw new IllegalStateException(
                    "Team " + organization.login() + "/" + slug + " is not loaded; call find()");
        }
        return response;
    }

    private GitHub github() {
        return organization.sdk().github();
    }
}
