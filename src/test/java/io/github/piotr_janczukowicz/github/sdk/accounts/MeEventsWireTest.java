package io.github.piotr_janczukowicz.github.sdk.accounts;

import static io.github.piotr_janczukowicz.http.HttpHeaderNames.CONTENT_TYPE;
import static io.github.piotr_janczukowicz.http.HttpMethod.GET;
import static org.assertj.core.api.Assertions.assertThat;

import io.github.piotr_janczukowicz.github.api.activity.GitHubEvent;
import io.github.piotr_janczukowicz.github.client.GitHubClient;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.fixtures.StubServerFixtures;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

@IntegrationTest
class MeEventsWireTest {

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    @BeforeEach
    void stubProfile() throws IOException {
        try (InputStream profile = MeEventsWireTest.class.getResourceAsStream("/fixtures/private-user.json")) {
            HTTP.stub(
                    GET,
                    "/user",
                    StubHttpServer.status(200)
                            .header(CONTENT_TYPE, "application/json")
                            .body(profile.readAllBytes()));
        }
        HTTP.stub(GET, "/users/octocat/events", StubServerFixtures.emptyPage());
        HTTP.stub(GET, "/users/octocat/received_events", StubServerFixtures.emptyPage());
    }

    @Test
    void events_shouldRequestTheEventsOfTheProfileLogin_whenCalled() throws IOException {
        final List<GitHubEvent> events;
        try (GitHubClient client = StubServerFixtures.client(HTTP)) {
            events = Me.forSdk(GitHubSdk.of(client)).events().toList();
        }

        assertThat(events).isEmpty();
        HTTP.verifyRequested(GET, "/users/octocat/events");
    }

    @Test
    void receivedEvents_shouldRequestTheReceivedEventsOfTheProfileLogin_whenCalled() throws IOException {
        final List<GitHubEvent> events;
        try (GitHubClient client = StubServerFixtures.client(HTTP)) {
            events = Me.forSdk(GitHubSdk.of(client)).receivedEvents().toList();
        }

        assertThat(events).isEmpty();
        HTTP.verifyRequested(GET, "/users/octocat/received_events");
    }
}
