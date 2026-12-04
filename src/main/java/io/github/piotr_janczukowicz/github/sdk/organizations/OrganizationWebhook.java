package io.github.piotr_janczukowicz.github.sdk.organizations;

import static io.github.piotr_janczukowicz.github.sdk.internal.Resources.requirePresent;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.common.GitHubHookDeliveryItem;
import io.github.piotr_janczukowicz.github.api.organizations.GitHubOrgHook;
import io.github.piotr_janczukowicz.github.api.organizations.GitHubUpdateOrgWebhookPayload;
import io.github.piotr_janczukowicz.github.sdk.Organization;
import io.github.piotr_janczukowicz.github.sdk.internal.Internals;
import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.stream.Stream;

/**
 * A webhook of an organization, as GitHub returned it. The object is immutable, and {@link #response()} gives the
 * complete response, including the delivery configuration, for every field the accessors here do not cover.
 */
public final class OrganizationWebhook {

    private final Organization organization;
    private final GitHubOrgHook response;

    /**
     * Wraps a response. Applications normally get this object from the object that owns it; call the constructor only
     * to wrap a response that was loaded some other way.
     *
     * @param organization the organization the object belongs to
     * @param response the response record the object is built from
     * @throws NullPointerException if an argument is {@code null}
     */
    public OrganizationWebhook(final Organization organization, final GitHubOrgHook response) {
        this.organization = requireNonNull(organization, "organization");
        this.response = requireNonNull(response, "response");
    }

    /**
     * Returns the organization webhook belongs to.
     *
     * @return the organization
     */
    public Organization organization() {
        return organization;
    }

    /**
     * Returns the webhook id.
     *
     * @return the id
     */
    public long id() {
        return response.id();
    }

    /**
     * Returns the events the webhook is subscribed to.
     *
     * @return the event names
     */
    public List<String> events() {
        return response.events();
    }

    /**
     * Tells whether the webhook delivers events.
     *
     * @return {@code true} when it is active
     */
    public boolean isActive() {
        return response.active();
    }

    /**
     * Loads the webhook again ({@code GET /orgs/{org}/hooks/{hook_id}}). This object is not changed.
     *
     * @return the webhook as GitHub holds it now
     * @throws IOException if the transport fails
     * @throws IllegalStateException if the webhook is gone
     */
    public OrganizationWebhook refresh() throws IOException {
        return requirePresent(organization.webhook(id()), "Organization webhook " + id());
    }

    /**
     * Starts a change of the subscribed events or the active state. Nothing is sent until
     * {@link OrganizationWebhookUpdate#send()}.
     *
     * @return the update builder
     */
    public OrganizationWebhookUpdate update() {
        return new OrganizationWebhookUpdate(this);
    }

    /**
     * Asks GitHub to send a ping event to the webhook ({@code POST /orgs/{org}/hooks/{hook_id}/pings}).
     *
     * @throws IOException if the transport fails
     */
    public void ping() throws IOException {
        github().organizations().webhooks().pingWebhook(organization.login(), id());
    }

    /**
     * Lists the recent deliveries ({@code GET /orgs/{org}/hooks/{hook_id}/deliveries}) as GitHub returns them. Pages
     * are fetched only as the stream is consumed; transport failures during iteration are
     * {@link java.io.UncheckedIOException}.
     *
     * @return the deliveries, newest first
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<GitHubHookDeliveryItem> deliveries() throws IOException {
        return github().organizations().webhooks().listWebhookDeliveries(organization.login(), id()).stream();
    }

    /**
     * Deletes the webhook ({@code DELETE /orgs/{org}/hooks/{hook_id}}).
     *
     * @throws IOException if the transport fails
     */
    public void delete() throws IOException {
        github().organizations().webhooks().deleteWebhook(organization.login(), id());
    }

    /**
     * Returns the time the organization webhook was created.
     *
     * @return the creation time
     */
    public Instant createdAt() {
        return response.createdAt();
    }

    /**
     * Returns the time the organization webhook was last updated.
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
    public GitHubOrgHook response() {
        return response;
    }

    OrganizationWebhook apply(final GitHubUpdateOrgWebhookPayload payload) throws IOException {
        return new OrganizationWebhook(
                organization, github().organizations().webhooks().updateWebhook(organization.login(), id(), payload));
    }

    private GitHub github() {
        return Internals.github(organization);
    }
}
