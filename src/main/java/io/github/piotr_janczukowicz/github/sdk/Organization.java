package io.github.piotr_janczukowicz.github.sdk;

import static io.github.piotr_janczukowicz.github.sdk.internal.Resources.requirePresent;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNotBlank;

import io.github.piotr_janczukowicz.github.api.actions.GitHubActionsCacheUsageByRepository;
import io.github.piotr_janczukowicz.github.api.actions.GitHubActionsCacheUsageOrgEnterprise;
import io.github.piotr_janczukowicz.github.api.actions.GitHubCreateOrgVariablePayload;
import io.github.piotr_janczukowicz.github.api.actions.GitHubCreateOrgVariablePayloadBuilder;
import io.github.piotr_janczukowicz.github.api.actions.GitHubOidcCustomPropertyInclusion;
import io.github.piotr_janczukowicz.github.api.actions.GitHubOidcCustomPropertyInclusionInput;
import io.github.piotr_janczukowicz.github.api.actions.GitHubOidcCustomSub;
import io.github.piotr_janczukowicz.github.api.actions.GitHubOrgVariableVisibility;
import io.github.piotr_janczukowicz.github.api.actions.GitHubUpdateOidcCustomSubTemplateForOrgPayloadBuilder;
import io.github.piotr_janczukowicz.github.api.activity.GitHubEvent;
import io.github.piotr_janczukowicz.github.api.common.GitHubFullRepository;
import io.github.piotr_janczukowicz.github.api.common.GitHubOrganizationActionsSecret;
import io.github.piotr_janczukowicz.github.api.common.GitHubSimpleUser;
import io.github.piotr_janczukowicz.github.api.common.GitHubTeam;
import io.github.piotr_janczukowicz.github.api.organizations.GitHubCreateOrgWebhookPayload;
import io.github.piotr_janczukowicz.github.api.organizations.GitHubCreateOrganizationInvitationPayload;
import io.github.piotr_janczukowicz.github.api.organizations.GitHubCreateOrganizationInvitationPayloadBuilder;
import io.github.piotr_janczukowicz.github.api.organizations.GitHubOrgMembership;
import io.github.piotr_janczukowicz.github.api.organizations.GitHubOrganizationFull;
import io.github.piotr_janczukowicz.github.api.organizations.GitHubOrganizationInvitationRole;
import io.github.piotr_janczukowicz.github.api.organizations.GitHubOrganizationMembershipRole;
import io.github.piotr_janczukowicz.github.api.organizations.GitHubSetOrganizationMembershipPayload;
import io.github.piotr_janczukowicz.github.api.packages.GitHubPackageType;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubCreateRepositoryInOrgPayload;
import io.github.piotr_janczukowicz.github.api.securityadvisories.GitHubRepositoryAdvisory;
import io.github.piotr_janczukowicz.github.api.teams.GitHubCreateTeamPayload;
import io.github.piotr_janczukowicz.github.api.teams.GitHubCreateTeamPayloadBuilder;
import io.github.piotr_janczukowicz.github.sdk.actions.SelfHostedRunners;
import io.github.piotr_janczukowicz.github.sdk.internal.Internals;
import io.github.piotr_janczukowicz.github.sdk.organizations.OrganizationInvitation;
import io.github.piotr_janczukowicz.github.sdk.organizations.OrganizationVariable;
import io.github.piotr_janczukowicz.github.sdk.organizations.OrganizationWebhook;
import io.github.piotr_janczukowicz.github.sdk.packages.RegistryPackage;
import io.github.piotr_janczukowicz.github.sdk.packages.RegistryPackages;
import io.github.piotr_janczukowicz.github.sdk.projects.Project;
import io.github.piotr_janczukowicz.github.sdk.projects.Projects;
import io.github.piotr_janczukowicz.util.IoUtils;
import io.github.piotr_janczukowicz.util.ValidationUtils;
import java.io.IOException;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;

/**
 * An organization, identified by its login. A handle from {@link GitHubSdk#organization(String)} holds no data from
 * GitHub; {@link #find()} returns a loaded organization. It is the starting point for the operations that belong to an
 * organization.
 */
public final class Organization {

    private static final String PAYLOAD = "payload";
    private static final String LOGIN = "login";
    private static final String ROLE = "role";
    private static final String VARIABLE_NAME = "variableName";

    static {
        Internals.registerOrganizationAccess(organization -> organization.sdk);
    }

    private final GitHubSdk sdk;
    private final String login;
    private final @Nullable GitHubOrganizationFull response;

    Organization(final GitHubSdk sdk, final String login, final @Nullable GitHubOrganizationFull response) {
        this.sdk = requireNonNull(sdk, "sdk");
        this.login = requireNotBlank(login, LOGIN);
        this.response = response;
    }

    /**
     * Returns the login name.
     *
     * @return the login
     */
    public String login() {
        return login;
    }

    /**
     * Loads the organization ({@code GET /orgs/{org}}). This object is not changed. The result carries the login as
     * GitHub spells it, which can differ from this handle in letter case.
     *
     * @return the loaded organization, or empty when GitHub answers HTTP 404
     * @throws IOException if the transport fails
     */
    public Optional<Organization> find() throws IOException {
        return sdk.github()
                .organizations()
                .organization()
                .get(login)
                .map(loaded -> new Organization(sdk, loaded.login(), loaded));
    }

    /**
     * Loads the organization again ({@code GET /orgs/{org}}). This object is not changed.
     *
     * @return the loaded organization
     * @throws IllegalStateException if the organization is gone
     * @throws IOException if the transport fails
     */
    public Organization refresh() throws IOException {
        return requirePresent(find(), "Organization " + login);
    }

    /**
     * Returns the time the organization was created.
     *
     * @return the creation time
     * @throws IllegalStateException if this is a handle that was not loaded with {@link #find()}
     */
    public Instant createdAt() {
        return response().createdAt();
    }

    /**
     * Returns the time the organization was last updated.
     *
     * @return the time of the last update
     * @throws IllegalStateException if this is a handle that was not loaded with {@link #find()}
     */
    public Instant updatedAt() {
        return response().updatedAt();
    }

    /**
     * Returns the complete response of a loaded organization.
     *
     * @return the response record
     * @throws IllegalStateException if this is a handle that was not loaded with {@link #find()}
     */
    public GitHubOrganizationFull response() {
        if (response == null) {
            throw new IllegalStateException("Organization " + login + " is not loaded; call find()");
        }
        return response;
    }

    /**
     * Returns the display name of a loaded organization.
     *
     * @return the name, or empty when the organization has none
     * @throws IllegalStateException if this is a handle that was not loaded with {@link #find()}
     */
    public Optional<String> name() {
        return Optional.ofNullable(response().name());
    }

    /**
     * Lists the repositories of the organization that the credentials can see ({@code GET /orgs/{org}/repos}). The
     * repositories are handles built from GitHub's list and hold no data; call {@link Repository#find()} to load one.
     * Pages are fetched only as the stream is consumed; transport failures during iteration are
     * {@link java.io.UncheckedIOException}.
     *
     * @return the repository handles
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<Repository> repositories() throws IOException {
        return sdk.github().repositories().repository().listForOrg(login()).stream()
                .map(listed -> sdk.repository(listed.owner().login(), listed.name()));
    }

    /**
     * Creates a repository in the organization ({@code POST /orgs/{org}/repos}).
     *
     * @param payload the repository to create
     * @return the new repository, loaded with what GitHub returned
     * @throws NullPointerException if {@code payload} is {@code null}
     * @throws IOException if the transport fails
     */
    public Repository createRepository(final GitHubCreateRepositoryInOrgPayload payload) throws IOException {
        final GitHubFullRepository created =
                sdk.github().repositories().repository().createInOrg(login(), requireNonNull(payload, PAYLOAD));
        return new Repository(sdk, login(), created.name(), created);
    }

    /**
     * Lists the members ({@code GET /orgs/{org}/members}) as GitHub returns them. Pages are fetched only as the stream
     * is consumed; transport failures during iteration are {@link java.io.UncheckedIOException}.
     *
     * @return the members
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<GitHubSimpleUser> members() throws IOException {
        return sdk.github().organizations().members().listMembers(login()).stream();
    }

    /**
     * Loads one team ({@code GET /orgs/{org}/teams/{team_slug}}).
     *
     * @param slug the team slug
     * @return the team, or empty when GitHub answers HTTP 404
     * @throws NullPointerException if {@code slug} is {@code null}
     * @throws IllegalArgumentException if {@code slug} is blank
     * @throws IOException if the transport fails
     */
    public Optional<Team> team(final String slug) throws IOException {
        return sdk.github()
                .teams()
                .team()
                .getByName(login(), requireNotBlank(slug, "slug"))
                .map(loaded -> new Team(this, loaded));
    }

    /**
     * Lists the teams ({@code GET /orgs/{org}/teams}). GitHub's list holds only a summary of each team, so every listed
     * team is loaded with one more request as the stream reaches it; a {@code limit} on the stream bounds the cost. A
     * transport failure during iteration is an {@link java.io.UncheckedIOException}, and a listed team that is gone
     * before it is loaded is skipped.
     *
     * @return the teams
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<Team> teams() throws IOException {
        return sdk.github().teams().team().list(login()).stream()
                .map(this::loadTeam)
                .flatMap(Optional::stream);
    }

    /**
     * Tells whether a user is a member ({@code GET /orgs/{org}/members/{username}}).
     *
     * @param login the login of the user
     * @return {@code true} when the user is a member
     * @throws NullPointerException if {@code login} is {@code null}
     * @throws IllegalArgumentException if {@code login} is blank
     * @throws IOException if the transport fails
     */
    public boolean isMember(final String login) throws IOException {
        return sdk.github()
                .organizations()
                .members()
                .checkMembershipForUser(this.login(), requireNotBlank(login, LOGIN));
    }

    /**
     * Loads the membership of a user ({@code GET /orgs/{org}/memberships/{username}}) as GitHub returns it.
     *
     * @param login the login of the user
     * @return the membership, or empty when the user has none or GitHub answers HTTP 404
     * @throws NullPointerException if {@code login} is {@code null}
     * @throws IllegalArgumentException if {@code login} is blank
     * @throws IOException if the transport fails
     */
    public Optional<GitHubOrgMembership> membership(final String login) throws IOException {
        return sdk.github().organizations().members().getMembershipForUser(this.login(), requireNotBlank(login, LOGIN));
    }

    /**
     * Adds a user to the organization or changes their role ({@code PUT /orgs/{org}/memberships/{username}}). A user
     * who is not a member yet receives an invitation, and the membership is pending until they accept.
     *
     * @param login the login of the user
     * @param role the role of the user
     * @return the membership as GitHub holds it afterwards
     * @throws NullPointerException if {@code login} or {@code role} is {@code null}
     * @throws IllegalArgumentException if {@code login} is blank
     * @throws IOException if the transport fails
     */
    public GitHubOrgMembership updateMembership(final String login, final GitHubOrganizationMembershipRole role)
            throws IOException {
        return sdk.github()
                .organizations()
                .members()
                .setMembershipForUser(
                        this.login(),
                        requireNotBlank(login, LOGIN),
                        new GitHubSetOrganizationMembershipPayload(requireNonNull(role, "role")));
    }

    /**
     * Removes a user from the organization ({@code DELETE /orgs/{org}/members/{username}}).
     *
     * @param login the login of the user
     * @throws NullPointerException if {@code login} is {@code null}
     * @throws IllegalArgumentException if {@code login} is blank
     * @throws IOException if the transport fails
     */
    public void removeMember(final String login) throws IOException {
        sdk.github().organizations().members().removeMember(this.login(), requireNotBlank(login, LOGIN));
    }

    /**
     * Lists the outside collaborators ({@code GET /orgs/{org}/outside_collaborators}), people who can access some
     * repositories of the organization without being members, as GitHub returns them. Pages are fetched only as the
     * stream is consumed; transport failures during iteration are {@link java.io.UncheckedIOException}.
     *
     * @return the outside collaborators
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<GitHubSimpleUser> outsideCollaborators() throws IOException {
        return sdk.github().organizations().outsideCollaborators().listOutsideCollaborators(login()).stream();
    }

    /**
     * Invites a person by email address ({@code POST /orgs/{org}/invitations}).
     *
     * @param email the email address
     * @param role the role the invitation offers
     * @return the invitation
     * @throws NullPointerException if {@code email} or {@code role} is {@code null}
     * @throws IllegalArgumentException if {@code email} is blank
     * @throws IOException if the transport fails
     */
    public OrganizationInvitation inviteByEmail(final String email, final GitHubOrganizationInvitationRole role)
            throws IOException {
        return invite(GitHubCreateOrganizationInvitationPayloadBuilder.builder()
                .email(requireNotBlank(email, "email"))
                .role(requireNonNull(role, ROLE))
                .build());
    }

    /**
     * Invites a user by their numeric id ({@code POST /orgs/{org}/invitations}).
     *
     * @param userId the id of the user
     * @param role the role the invitation offers
     * @return the invitation
     * @throws NullPointerException if {@code role} is {@code null}
     * @throws IOException if the transport fails
     */
    public OrganizationInvitation inviteUser(final long userId, final GitHubOrganizationInvitationRole role)
            throws IOException {
        return invite(GitHubCreateOrganizationInvitationPayloadBuilder.builder()
                .inviteeId(userId)
                .role(requireNonNull(role, ROLE))
                .build());
    }

    /**
     * Lists the pending invitations ({@code GET /orgs/{org}/invitations}). Pages are fetched only as the stream is
     * consumed; transport failures during iteration are {@link java.io.UncheckedIOException}.
     *
     * @return the invitations
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<OrganizationInvitation> invitations() throws IOException {
        return sdk.github().organizations().members().listPendingInvitations(login()).stream()
                .map(listed -> new OrganizationInvitation(this, listed));
    }

    /**
     * Creates a team with a name only ({@code POST /orgs/{org}/teams}). See
     * {@link #createTeam(GitHubCreateTeamPayload)} for the other options.
     *
     * @param name the name of the team
     * @return the new team
     * @throws NullPointerException if {@code name} is {@code null}
     * @throws IllegalArgumentException if {@code name} is blank
     * @throws IOException if the transport fails
     */
    public Team createTeam(final String name) throws IOException {
        return createTeam(GitHubCreateTeamPayloadBuilder.builder()
                .name(requireNotBlank(name, "name"))
                .build());
    }

    /**
     * Creates a team with every option the client offers ({@code POST /orgs/{org}/teams}).
     *
     * @param payload the name and options of the team
     * @return the new team
     * @throws NullPointerException if {@code payload} is {@code null}
     * @throws IOException if the transport fails
     */
    public Team createTeam(final GitHubCreateTeamPayload payload) throws IOException {
        return new Team(this, sdk.github().teams().team().create(login(), requireNonNull(payload, PAYLOAD)));
    }

    /**
     * Lists the webhooks of the organization ({@code GET /orgs/{org}/hooks}). Pages are fetched only as the stream is
     * consumed; transport failures during iteration are {@link java.io.UncheckedIOException}.
     *
     * @return the webhooks
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<OrganizationWebhook> webhooks() throws IOException {
        return sdk.github().organizations().webhooks().listWebhooks(login()).stream()
                .map(listed -> new OrganizationWebhook(this, listed));
    }

    /**
     * Loads one webhook of the organization ({@code GET /orgs/{org}/hooks/{hook_id}}).
     *
     * @param id the webhook id
     * @return the webhook, or empty when GitHub answers HTTP 404
     * @throws IOException if the transport fails
     */
    public Optional<OrganizationWebhook> webhook(final long id) throws IOException {
        return sdk.github()
                .organizations()
                .webhooks()
                .getWebhook(login(), id)
                .map(loaded -> new OrganizationWebhook(this, loaded));
    }

    /**
     * Creates a webhook of the organization ({@code POST /orgs/{org}/hooks}).
     *
     * @param payload the name, delivery configuration, events and state of the webhook
     * @return the new webhook
     * @throws NullPointerException if {@code payload} is {@code null}
     * @throws IOException if the transport fails
     */
    public OrganizationWebhook createWebhook(final GitHubCreateOrgWebhookPayload payload) throws IOException {
        return new OrganizationWebhook(
                this, sdk.github().organizations().webhooks().createWebhook(login(), requireNonNull(payload, PAYLOAD)));
    }

    /**
     * Lists the Actions variables of the organization ({@code GET /orgs/{org}/actions/variables}). Pages are fetched
     * only as the stream is consumed; transport failures during iteration are {@link java.io.UncheckedIOException}.
     *
     * @return the variables
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<OrganizationVariable> variables() throws IOException {
        return sdk.github().actions().variables().listOrgVariables(login()).stream()
                .map(listed -> new OrganizationVariable(this, listed));
    }

    /**
     * Loads one Actions variable of the organization ({@code GET /orgs/{org}/actions/variables/{name}}).
     *
     * @param variableName the variable name
     * @return the variable, or empty when GitHub answers HTTP 404
     * @throws NullPointerException if {@code variableName} is {@code null}
     * @throws IllegalArgumentException if {@code variableName} is blank
     * @throws IOException if the transport fails
     */
    public Optional<OrganizationVariable> variable(final String variableName) throws IOException {
        return sdk.github()
                .actions()
                .variables()
                .getOrgVariable(login(), requireNotBlank(variableName, VARIABLE_NAME))
                .map(loaded -> new OrganizationVariable(this, loaded));
    }

    /**
     * Creates an Actions variable of the organization ({@code POST /orgs/{org}/actions/variables}) that all or the
     * private repositories can read. For selected repositories use {@link #createVariable(String, String, Collection)}.
     *
     * @param variableName the variable name
     * @param value the value
     * @param visibility {@code ALL} or {@code PRIVATE}
     * @return the variable as GitHub holds it afterwards
     * @throws NullPointerException if {@code variableName}, {@code value} or {@code visibility} is {@code null}
     * @throws IllegalArgumentException if {@code variableName} is blank or {@code visibility} is {@code SELECTED}
     * @throws IOException if the transport fails
     * @throws IllegalStateException if GitHub does not have the variable it just created
     */
    public OrganizationVariable createVariable(
            final String variableName, final String value, final GitHubOrgVariableVisibility visibility)
            throws IOException {
        final String validName = requireNotBlank(variableName, VARIABLE_NAME);
        if (requireNonNull(visibility, "visibility") == GitHubOrgVariableVisibility.SELECTED) {
            throw new IllegalArgumentException(
                    "Visibility SELECTED needs repository ids; use createVariable(name, value, repositoryIds)");
        }
        return create(GitHubCreateOrgVariablePayloadBuilder.builder()
                .name(validName)
                .value(requireNonNull(value, "value"))
                .visibility(visibility)
                .build());
    }

    /**
     * Creates an Actions variable that only the given repositories can read ({@code POST
     * /orgs/{org}/actions/variables}).
     *
     * @param variableName the variable name
     * @param value the value
     * @param repositoryIds the ids of the repositories that can read the variable
     * @return the variable as GitHub holds it afterwards
     * @throws NullPointerException if {@code variableName}, {@code value} or {@code repositoryIds} is {@code null}
     * @throws IllegalArgumentException if {@code variableName} is blank
     * @throws IOException if the transport fails
     * @throws IllegalStateException if GitHub does not have the variable it just created
     */
    public OrganizationVariable createVariable(
            final String variableName, final String value, final Collection<Long> repositoryIds) throws IOException {
        final String validName = requireNotBlank(variableName, VARIABLE_NAME);
        return create(GitHubCreateOrgVariablePayloadBuilder.builder()
                .name(validName)
                .value(requireNonNull(value, "value"))
                .visibility(GitHubOrgVariableVisibility.SELECTED)
                .selectedRepositoryIds(List.copyOf(requireNonNull(repositoryIds, "repositoryIds")))
                .build());
    }

    /**
     * Lists the Actions secrets of the organization ({@code GET /orgs/{org}/actions/secrets}) as GitHub returns them.
     * GitHub never returns a secret value, only the name and the dates. Creating a secret needs the value encrypted
     * with the organization public key, which this library does not do; use the client for that. Pages are fetched only
     * as the stream is consumed; transport failures during iteration are {@link java.io.UncheckedIOException}.
     *
     * @return the secrets
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<GitHubOrganizationActionsSecret> secrets() throws IOException {
        return sdk.github().actions().secrets().listOrgSecrets(login()).stream();
    }

    /**
     * Deletes an Actions secret of the organization ({@code DELETE /orgs/{org}/actions/secrets/{secret_name}}).
     *
     * @param secretName the secret name
     * @throws NullPointerException if {@code secretName} is {@code null}
     * @throws IllegalArgumentException if {@code secretName} is blank
     * @throws IOException if the transport fails
     */
    public void deleteSecret(final String secretName) throws IOException {
        sdk.github().actions().secrets().deleteOrgSecret(login(), requireNotBlank(secretName, "secretName"));
    }

    /**
     * Lists the public events of the organization, newest first ({@code GET /orgs/{org}/events}). GitHub keeps only the
     * last 90 days of events, at most 300, and caches the feed for a few seconds, so a new event can take a moment to
     * show. The stream is lazy and can be used once.
     *
     * @return the events as GitHub returns them
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<GitHubEvent> events() throws IOException {
        return sdk.github().activity().events().listPublicOrgEvents(login()).stream();
    }

    /**
     * Lists the packages of the organization of one type ({@code GET /orgs/{org}/packages}). GitHub requires the type,
     * and its REST API for packages needs a classic token. The stream is lazy and can be used once.
     *
     * @param type the package type
     * @return the packages
     * @throws NullPointerException if {@code type} is {@code null}
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<RegistryPackage> registryPackages(final GitHubPackageType type) throws IOException {
        return RegistryPackages.forOrganization(this).all(type);
    }

    /**
     * Loads one package of the organization ({@code GET /orgs/{org}/packages/{package_type}/{package_name}}).
     *
     * @param type the package type
     * @param name the package name
     * @return the package, or empty when GitHub answers HTTP 404
     * @throws NullPointerException if {@code type} or {@code name} is {@code null}
     * @throws IllegalArgumentException if {@code name} is blank
     * @throws IOException if the transport fails
     */
    public Optional<RegistryPackage> registryPackage(final GitHubPackageType type, final String name)
            throws IOException {
        return RegistryPackages.forOrganization(this).find(type, name);
    }

    /**
     * Lists the repository security advisories across the organization ({@code GET /orgs/{org}/security-advisories}) as
     * GitHub returns them. The stream is lazy and can be used once.
     *
     * @return the advisories
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<GitHubRepositoryAdvisory> advisories() throws IOException {
        return sdk.github().securityAdvisories().repositoryAdvisories().listOrgRepositoryAdvisories(login()).stream();
    }

    /**
     * Returns the GitHub Actions cache usage of the whole organization ({@code GET /orgs/{org}/actions/cache/usage}) as
     * GitHub returns it.
     *
     * @return the usage
     * @throws IOException if the transport fails
     */
    public GitHubActionsCacheUsageOrgEnterprise actionsCacheUsage() throws IOException {
        return sdk.github().actions().cache().getActionsCacheUsageForOrg(login());
    }

    /**
     * Lists the GitHub Actions cache usage of each repository of the organization ({@code GET
     * /orgs/{org}/actions/cache/usage-by-repository}) as GitHub returns it. The stream is lazy and can be used once.
     *
     * @return the usage per repository
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<GitHubActionsCacheUsageByRepository> actionsCacheUsageByRepository() throws IOException {
        return sdk.github().actions().cache().getActionsCacheUsageByRepoForOrg(login()).stream();
    }

    /**
     * Returns the self-hosted runners of the organization. Nothing is requested until a method of the result is called.
     *
     * @return the runners
     */
    public SelfHostedRunners selfHostedRunners() {
        return SelfHostedRunners.forOrganization(this);
    }

    /**
     * Loads the OpenID Connect subject claim template of the organization ({@code GET
     * /orgs/{org}/actions/oidc/customization/sub}) as GitHub returns it.
     *
     * @return the template
     * @throws IOException if the transport fails
     */
    public GitHubOidcCustomSub oidcSubjectClaim() throws IOException {
        return sdk.github().actions().oidc().getOidcCustomSubTemplateForOrg(login());
    }

    /**
     * Sets the OpenID Connect subject claim template of the organization ({@code PUT
     * /orgs/{org}/actions/oidc/customization/sub}).
     *
     * @param includeClaimKeys the claim keys that make up the subject
     * @param isImmutableSubjectUsed {@code true} to use the immutable subject, or {@code null} to leave it unset
     * @throws NullPointerException if {@code includeClaimKeys} or a key is {@code null}
     * @throws IllegalArgumentException if a key is blank
     * @throws IOException if the transport fails
     */
    public void updateOidcSubjectClaim(
            final List<String> includeClaimKeys, final @Nullable Boolean isImmutableSubjectUsed) throws IOException {
        sdk.github()
                .actions()
                .oidc()
                .updateOidcCustomSubTemplateForOrg(
                        login(),
                        GitHubUpdateOidcCustomSubTemplateForOrgPayloadBuilder.builder()
                                .includeClaimKeys(
                                        ValidationUtils.requireNotBlankElements(includeClaimKeys, "includeClaimKeys"))
                                .useImmutableSubject(isImmutableSubjectUsed)
                                .build());
    }

    /**
     * Lists the repository custom properties that are included in the OpenID Connect token ({@code GET
     * /orgs/{org}/actions/oidc/customization/properties/repo}) as GitHub returns them.
     *
     * @return the included custom properties
     * @throws IOException if the transport fails
     */
    public List<GitHubOidcCustomPropertyInclusion> oidcCustomProperties() throws IOException {
        return sdk.github().actions().oidc().listOidcCustomPropertyInclusionsForOrg(login());
    }

    /**
     * Includes a repository custom property in the OpenID Connect token ({@code POST
     * /orgs/{org}/actions/oidc/customization/properties/repo}).
     *
     * @param propertyName the name of the custom property
     * @return the inclusion as GitHub returns it
     * @throws NullPointerException if {@code propertyName} is {@code null}
     * @throws IllegalArgumentException if {@code propertyName} is blank
     * @throws IOException if the transport fails
     */
    public GitHubOidcCustomPropertyInclusion includeOidcCustomProperty(final String propertyName) throws IOException {
        return sdk.github()
                .actions()
                .oidc()
                .createOidcCustomPropertyInclusionForOrg(
                        login(),
                        new GitHubOidcCustomPropertyInclusionInput(requireNotBlank(propertyName, "propertyName")));
    }

    /**
     * Stops including a repository custom property in the OpenID Connect token ({@code DELETE
     * /orgs/{org}/actions/oidc/customization/properties/repo/{custom_property_name}}).
     *
     * @param propertyName the name of the custom property
     * @throws NullPointerException if {@code propertyName} is {@code null}
     * @throws IllegalArgumentException if {@code propertyName} is blank
     * @throws IOException if the transport fails
     */
    public void excludeOidcCustomProperty(final String propertyName) throws IOException {
        sdk.github()
                .actions()
                .oidc()
                .deleteOidcCustomPropertyInclusionForOrg(login(), requireNotBlank(propertyName, "propertyName"));
    }

    /**
     * Lists the projects (Projects v2) of the organization that the caller can see ({@code GET
     * /orgs/{org}/projectsV2}). The stream is lazy and can be used once.
     *
     * @return the projects
     * @throws IOException if the transport fails
     */
    public Stream<Project> projects() throws IOException {
        return Projects.forOrganization(this).all();
    }

    /**
     * Loads one project by its number ({@code GET /orgs/{org}/projectsV2/{project_number}}).
     *
     * @param number the project number, as in the project URL
     * @return the project, or empty when GitHub answers HTTP 404
     * @throws IOException if the transport fails
     */
    public Optional<Project> project(final long number) throws IOException {
        return Projects.forOrganization(this).find(number);
    }

    GitHubSdk sdk() {
        return sdk;
    }

    Optional<Team> loadTeam(final GitHubTeam listed) {
        return IoUtils.uncheckedIo(() -> team(listed.slug()));
    }

    private OrganizationVariable create(final GitHubCreateOrgVariablePayload payload) throws IOException {
        sdk.github().actions().variables().createOrgVariable(login(), payload);
        return requirePresent(variable(payload.name()), "Organization variable " + payload.name());
    }

    private OrganizationInvitation invite(final GitHubCreateOrganizationInvitationPayload payload) throws IOException {
        return new OrganizationInvitation(
                this, sdk.github().organizations().members().createInvitation(login(), payload));
    }
}
