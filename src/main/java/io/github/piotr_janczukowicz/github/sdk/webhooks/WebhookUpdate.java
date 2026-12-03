package io.github.piotr_janczukowicz.github.sdk.webhooks;

import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;

import io.github.piotr_janczukowicz.github.api.repositories.GitHubUpdateWebhookPayloadBuilder;
import io.github.piotr_janczukowicz.github.sdk.internal.UpdateState;
import io.github.piotr_janczukowicz.util.ValidationUtils;
import java.io.IOException;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * Collects changes to a {@link Webhook} and sends them in one request. Only the fields that were set are sent, and
 * nothing is sent until {@link #send()}. The delivery configuration (payload URL, content type, secret) is not part of
 * it, because GitHub replaces the whole configuration when any of it is sent; change that through the client.
 */
public final class WebhookUpdate {

    private static final String EVENTS_ARGUMENT = "events";

    private final Webhook webhook;
    private @Nullable List<String> events;
    private @Nullable List<String> addEvents;
    private @Nullable List<String> removeEvents;
    private @Nullable Boolean active;
    private final UpdateState state = new UpdateState();

    /**
     * Starts a change of one object. Applications normally get it from the {@code update()} method of that object.
     * Nothing is sent until {@code send()}.
     *
     * @param webhook the webhook
     * @throws NullPointerException if {@code webhook} is {@code null}
     */
    public WebhookUpdate(final Webhook webhook) {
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
    public WebhookUpdate events(final List<String> events) {
        this.events = ValidationUtils.requireNotBlankElements(events, EVENTS_ARGUMENT);
        return changed();
    }

    /**
     * Adds events to the subscription.
     *
     * @param events the event names
     * @return this update
     * @throws NullPointerException if {@code events} or an event name is {@code null}
     * @throws IllegalArgumentException if an event name is blank
     */
    public WebhookUpdate addEvents(final List<String> events) {
        this.addEvents = ValidationUtils.requireNotBlankElements(events, EVENTS_ARGUMENT);
        return changed();
    }

    /**
     * Removes events from the subscription.
     *
     * @param events the event names
     * @return this update
     * @throws NullPointerException if {@code events} or an event name is {@code null}
     * @throws IllegalArgumentException if an event name is blank
     */
    public WebhookUpdate removeEvents(final List<String> events) {
        this.removeEvents = ValidationUtils.requireNotBlankElements(events, EVENTS_ARGUMENT);
        return changed();
    }

    /**
     * Sets whether the webhook delivers events.
     *
     * @param isActive {@code true} to deliver events
     * @return this update
     */
    public WebhookUpdate active(final boolean isActive) {
        this.active = isActive;
        return changed();
    }

    /**
     * Sends the changes ({@code PATCH /repos/{owner}/{repo}/hooks/{hook_id}}). The webhook this update was made from is
     * not changed.
     *
     * @return the webhook as GitHub returned it after the update
     * @throws IllegalStateException if nothing was set
     * @throws IOException if the transport fails
     */
    public Webhook send() throws IOException {
        state.requireChange();
        return webhook.apply(GitHubUpdateWebhookPayloadBuilder.builder()
                .events(events)
                .addEvents(addEvents)
                .removeEvents(removeEvents)
                .active(active)
                .build());
    }

    private WebhookUpdate changed() {
        state.mark();
        return this;
    }
}
