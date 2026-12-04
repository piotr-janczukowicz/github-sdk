package io.github.piotr_janczukowicz.github.sdk;

import static io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall.REPO;
import static io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall.repository;
import static io.github.piotr_janczukowicz.http.HttpMethod.GET;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import io.github.piotr_janczukowicz.github.client.GitHubClient;
import io.github.piotr_janczukowicz.github.sdk.fixtures.StubServerFixtures;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

@IntegrationTest
class RepositoryPathWireTest {

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    @Test
    void file_shouldThrowIllegalArgumentExceptionAndSendNoRequest_whenThePathHasADotSegment() throws Exception {
        final Throwable thrown;
        try (GitHubClient client = StubServerFixtures.client(HTTP)) {
            thrown = catchThrowable(() -> repository(GitHubSdk.of(client)).file("docs/../secrets.txt"));
        }

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
        HTTP.verifyRequested(GET, REPO + "/contents/docs/../secrets.txt", 0);
        HTTP.verifyRequested(GET, REPO + "/contents/secrets.txt", 0);
    }
}
