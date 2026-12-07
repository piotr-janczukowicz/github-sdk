package io.github.piotr_janczukowicz.github.sdk.webhooks;

import static org.mockito.Mockito.mock;

import io.github.piotr_janczukowicz.github.api.common.GitHubWebhookConfig;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubHook;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubHookBuilder;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubHookResponse;
import java.time.Instant;
import java.util.List;

final class WebhooksFixtures {

    private WebhooksFixtures() {
        throw new UnsupportedOperationException("Utility class");
    }

    static GitHubHook webhook() {
        final Instant at = Instant.parse("2026-05-06T07:08:09Z");
        return GitHubHookBuilder.builder()
                .type("Repository")
                .id(7007L)
                .name("web")
                .active(true)
                .events(List.of("push"))
                .config(new GitHubWebhookConfig("https://example.com/hook", "json", null, null))
                .updatedAt(at)
                .createdAt(at)
                .url(API + "/hooks/7007")
                .testUrl(API + "/hooks/7007/test")
                .pingUrl(API + "/hooks/7007/pings")
                .lastResponse(mock(GitHubHookResponse.class))
                .build();
    }

    private static final String API = "https://api.github.com/repos/octocat/hello-world";
}
