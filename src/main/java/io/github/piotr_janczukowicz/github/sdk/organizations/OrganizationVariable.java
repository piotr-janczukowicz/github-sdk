package io.github.piotr_janczukowicz.github.sdk.organizations;

import static io.github.piotr_janczukowicz.github.sdk.internal.Resources.requirePresent;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.actions.GitHubUpdateOrgVariablePayloadBuilder;
import io.github.piotr_janczukowicz.github.api.common.GitHubOrganizationActionsVariable;
import io.github.piotr_janczukowicz.github.api.common.GitHubOrganizationActionsVariableVisibility;
import io.github.piotr_janczukowicz.github.sdk.Organization;
import io.github.piotr_janczukowicz.github.sdk.internal.Internals;
import java.io.IOException;
import java.time.Instant;

/**
 * An Actions variable of an organization, as GitHub returned it. The object is immutable, and {@link #response()} gives
 * the complete response.
 */
public final class OrganizationVariable {

    private final Organization organization;
    private final GitHubOrganizationActionsVariable response;

    /**
     * Wraps a response. Applications normally get this object from the object that owns it; call the constructor only
     * to wrap a response that was loaded some other way.
     *
     * @param organization the organization the object belongs to
     * @param response the response record the object is built from
     * @throws NullPointerException if an argument is {@code null}
     */
    public OrganizationVariable(final Organization organization, final GitHubOrganizationActionsVariable response) {
        this.organization = requireNonNull(organization, "organization");
        this.response = requireNonNull(response, "response");
    }

    /**
     * Returns the organization variable belongs to.
     *
     * @return the organization
     */
    public Organization organization() {
        return organization;
    }

    /**
     * Returns the name of the variable.
     *
     * @return the name
     */
    public String name() {
        return response.name();
    }

    /**
     * Returns the value of the variable.
     *
     * @return the value
     */
    public String value() {
        return response.value();
    }

    /**
     * Returns which repositories can read the variable, as the client decoded it.
     *
     * @return the visibility
     */
    public GitHubOrganizationActionsVariableVisibility visibility() {
        return response.visibility();
    }

    /**
     * Loads the variable again ({@code GET /orgs/{org}/actions/variables/{name}}). This object is not changed.
     *
     * @return the variable as GitHub holds it now
     * @throws IOException if the transport fails
     * @throws IllegalStateException if the variable is gone
     */
    public OrganizationVariable refresh() throws IOException {
        return requirePresent(organization.variable(name()), "Organization variable " + name());
    }

    /**
     * Changes the value ({@code PATCH /orgs/{org}/actions/variables/{name}}). This object is not changed.
     *
     * @param value the new value
     * @return the variable as GitHub holds it afterwards
     * @throws NullPointerException if {@code value} is {@code null}
     * @throws IOException if the transport fails
     * @throws IllegalStateException if the variable is gone
     */
    public OrganizationVariable update(final String value) throws IOException {
        github().actions()
                .variables()
                .updateOrgVariable(
                        organization.login(),
                        name(),
                        GitHubUpdateOrgVariablePayloadBuilder.builder()
                                .value(requireNonNull(value, "value"))
                                .build());
        return refresh();
    }

    /**
     * Deletes the variable ({@code DELETE /orgs/{org}/actions/variables/{name}}).
     *
     * @throws IOException if the transport fails
     */
    public void delete() throws IOException {
        github().actions().variables().deleteOrgVariable(organization.login(), name());
    }

    /**
     * Returns the time the organization variable was created.
     *
     * @return the creation time
     */
    public Instant createdAt() {
        return response.createdAt();
    }

    /**
     * Returns the time the organization variable was last updated.
     *
     * @return the time of the last update
     */
    public Instant updatedAt() {
        return response.updatedAt();
    }

    /**
     * Returns the complete response this object was built from.
     *
     * @return the response record
     */
    public GitHubOrganizationActionsVariable response() {
        return response;
    }

    private GitHub github() {
        return Internals.github(organization);
    }
}
