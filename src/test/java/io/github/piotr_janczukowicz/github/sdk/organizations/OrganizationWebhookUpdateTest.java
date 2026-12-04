package io.github.piotr_janczukowicz.github.sdk.organizations;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.organizations.GitHubOrgHook;
import io.github.piotr_janczukowicz.github.api.organizations.GitHubUpdateOrgWebhookPayload;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.Organization;
import io.github.piotr_janczukowicz.github.sdk.fixtures.OrganizationFixtures;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

@UnitTest
class OrganizationWebhookUpdateTest {

    private static final String ORG = OrganizationFixtures.ORG;
    private static final long ID = OrganizationFixtures.HOOK_ID;

    private final GitHub github = mock(GitHub.class, RETURNS_DEEP_STUBS);
    private final Organization organization = GitHubSdk.of(github).organization(ORG);
    private final OrganizationWebhook webhook = new OrganizationWebhook(organization, OrganizationFixtures.hook());

    @Test
    void send_shouldSendOnlyTheSetFieldsAndReturnTheResponse_whenEventsAndActiveAreSet() throws IOException {
        final GitHubOrgHook updated = OrganizationFixtures.hook();
        when(github.organizations().webhooks().updateWebhook(eq(ORG), eq(ID), any(GitHubUpdateOrgWebhookPayload.class)))
                .thenReturn(updated);
        final ArgumentCaptor<GitHubUpdateOrgWebhookPayload> payload =
                ArgumentCaptor.forClass(GitHubUpdateOrgWebhookPayload.class);

        final OrganizationWebhook result =
                webhook.update().events(List.of("push", "issues")).active(false).send();

        verify(github.organizations().webhooks()).updateWebhook(eq(ORG), eq(ID), payload.capture());
        assertSoftly(softly -> {
            softly.assertThat(payload.getValue().events()).containsExactly("push", "issues");
            softly.assertThat(payload.getValue().active()).isFalse();
            softly.assertThat(payload.getValue().config()).isNull();
            softly.assertThat(payload.getValue().name()).isNull();
            softly.assertThat(result.response()).isSameAs(updated);
            softly.assertThat(result.organization()).isSameAs(organization);
        });
    }

    @Test
    void send_shouldSendOnlyActive_whenOnlyActiveIsSet() throws IOException {
        final ArgumentCaptor<GitHubUpdateOrgWebhookPayload> payload =
                ArgumentCaptor.forClass(GitHubUpdateOrgWebhookPayload.class);
        final GitHubOrgHook updated = OrganizationFixtures.hook();
        when(github.organizations().webhooks().updateWebhook(eq(ORG), eq(ID), any(GitHubUpdateOrgWebhookPayload.class)))
                .thenReturn(updated);

        webhook.update().active(true).send();

        verify(github.organizations().webhooks()).updateWebhook(eq(ORG), eq(ID), payload.capture());
        assertSoftly(softly -> {
            softly.assertThat(payload.getValue().active()).isTrue();
            softly.assertThat(payload.getValue().events()).isNull();
        });
    }

    @Test
    void send_shouldThrowIllegalStateExceptionWithoutARequest_whenNothingIsSet() {
        final OrganizationWebhookUpdate update = webhook.update();

        final Throwable thrown = catchThrowable(update::send);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("nothing");
        verifyNoInteractions(github.organizations().webhooks());
    }

    @Test
    void events_shouldThrowNullPointerException_whenEventsAreNull() {
        final OrganizationWebhookUpdate update = webhook.update();

        final Throwable thrown = catchThrowable(() -> update.events(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("events");
    }

    @Test
    void events_shouldThrowIllegalArgumentException_whenAnEventNameIsBlank() {
        final OrganizationWebhookUpdate update = webhook.update();
        final List<String> events = Arrays.asList("push", " ");

        final Throwable thrown = catchThrowable(() -> update.events(events));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("events");
    }
}
