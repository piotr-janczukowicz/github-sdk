package io.github.piotr_janczukowicz.github.sdk.organizations;

import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;

import io.github.piotr_janczukowicz.github.api.organizations.GitHubUpdateOrgWebhookPayloadBuilder;
import io.github.piotr_janczukowicz.github.sdk.internal.UpdateState;
import io.github.piotr_janczukowicz.util.ValidationUtils;
import java.io.IOException;
import java.util.Collection;

/**
 * Collects changes to an {@link OrganizationWebhook} and sends them in one request. Only the fields that were set are
 * sent, and nothing is sent until {@link #send()}. The delivery configuration (payload URL, content type, secret) is
 * not part of it, because GitHub replaces the whole configuration when any of it is sent; change that through the
 * client.
 */
public final class OrganizationWebhookUpdate {

    private final OrganizationWebhook webhook;
    private final GitHubUpdateOrgWebhookPayloadBuilder payload = GitHubUpdateOrgWebhookPayloadBuilder.builder();
    private final UpdateState state = new UpdateState();

    /**
     * Starts a change of one object. Nothing is sent until {@code send()}.
     *
     * @param webhook the webhook
     * @throws NullPointerException if {@code webhook} is {@code null}
     */
    OrganizationWebhookUpdate(final OrganizationWebhook webhook) {
        this.webhook = requireNonNull(webhook, "webhook");
    }

    /**
     * Replaces the events the webhook is subscribed to.
     *
     * @param events the event names
     * @return this update
     * @throws NullPointerException if {@code events} or an event name is {@code null}
     * @throws IllegalArgumentException if an event name is blank
     */
    public OrganizationWebhookUpdate events(final Collection<String> events) {
        payload.events(ValidationUtils.requireNotBlankElements(events, "events"));
        return changed();
    }

    /**
     * Sets whether the webhook delivers events.
     *
     * @param isActive {@code true} to deliver events
     * @return this update
     */
    public OrganizationWebhookUpdate active(final boolean isActive) {
        payload.active(isActive);
        return changed();
    }

    /**
     * Sends the changes ({@code PATCH /orgs/{org}/hooks/{hook_id}}). The webhook this update was made from is not
     * changed.
     *
     * @return the webhook as GitHub returned it after the update
     * @throws IllegalStateException if nothing was set
     * @throws IOException if the transport fails
     */
    public OrganizationWebhook send() throws IOException {
        state.requireChange();
        return webhook.apply(payload.build());
    }

    private OrganizationWebhookUpdate changed() {
        state.mark();
        return this;
    }
}
