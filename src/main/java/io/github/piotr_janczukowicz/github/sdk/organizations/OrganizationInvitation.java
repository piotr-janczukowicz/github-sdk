package io.github.piotr_janczukowicz.github.sdk.organizations;

import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.common.GitHubOrganizationInvitation;
import io.github.piotr_janczukowicz.github.sdk.Organization;
import io.github.piotr_janczukowicz.github.sdk.internal.Internals;
import java.io.IOException;
import java.time.Instant;
import java.util.Optional;

/**
 * A pending invitation to an organization, as GitHub returned it. The object is immutable, and {@link #response()}
 * gives the complete response for every field the accessors here do not cover. The client types the role as text, so it
 * is kept as GitHub wrote it, for example {@code direct_member}.
 */
public final class OrganizationInvitation {

    private final Organization organization;
    private final GitHubOrganizationInvitation response;

    /**
     * Wraps a response. Applications normally get this object from the object that owns it; call the constructor only
     * to wrap a response that was loaded some other way.
     *
     * @param organization the organization the object belongs to
     * @param response the response record the object is built from
     * @throws NullPointerException if an argument is {@code null}
     */
    public OrganizationInvitation(final Organization organization, final GitHubOrganizationInvitation response) {
        this.organization = requireNonNull(organization, "organization");
        this.response = requireNonNull(response, "response");
    }

    /**
     * Returns the organization invitation is for.
     *
     * @return the organization
     */
    public Organization organization() {
        return organization;
    }

    /**
     * Returns the invitation id.
     *
     * @return the id
     */
    public long id() {
        return response.id();
    }

    /**
     * Returns the login of the invited user.
     *
     * @return the login, or empty for an invitation sent to an email address
     */
    public Optional<String> login() {
        return Optional.ofNullable(response.login());
    }

    /**
     * Returns the email address the invitation was sent to.
     *
     * @return the address, or empty for an invitation sent to a user
     */
    public Optional<String> email() {
        return Optional.ofNullable(response.email());
    }

    /**
     * Returns the role the invitation offers, as GitHub wrote it.
     *
     * @return the role
     */
    public String role() {
        return response.role();
    }

    /**
     * Tells whether sending the invitation failed.
     *
     * @return {@code true} when GitHub reports a failure time
     */
    public boolean isFailed() {
        return response.failedAt() != null;
    }

    /**
     * Cancels the invitation ({@code DELETE /orgs/{org}/invitations/{invitation_id}}).
     *
     * @throws IOException if the transport fails
     */
    public void cancel() throws IOException {
        final GitHub github = Internals.github(organization);
        github.organizations().members().cancelInvitation(organization.login(), id());
    }

    /**
     * Returns the time the organization invitation was created.
     *
     * @return the creation time
     */
    public Instant createdAt() {
        return response.createdAt();
    }

    /**
     * Returns the complete response this object was built from.
     *
     * @return the response record
     */
    public GitHubOrganizationInvitation response() {
        return response;
    }
}
