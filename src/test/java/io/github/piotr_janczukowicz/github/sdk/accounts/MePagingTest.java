package io.github.piotr_janczukowicz.github.sdk.accounts;

import static io.github.piotr_janczukowicz.http.HttpMethod.GET;
import static org.assertj.core.api.Assertions.assertThat;

import io.github.piotr_janczukowicz.github.client.GitHubClient;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import io.github.piotr_janczukowicz.github.sdk.fixtures.StubServerFixtures;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

@IntegrationTest
class MePagingTest {

    private static final String REPOSITORIES = "/user/repos";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    @Test
    void repositories_shouldFollowTheNextLink_whenGitHubHasMorePages() throws IOException {
        HTTP.stub(
                GET,
                REPOSITORIES,
                StubServerFixtures.emptyPageWithNext(HTTP, REPOSITORIES),
                StubServerFixtures.emptyPage());

        final List<Repository> repositories;
        try (GitHubClient client = StubServerFixtures.client(HTTP)) {
            repositories = GitHubSdk.of(client).me().repositories().toList();
        }

        assertThat(repositories).isEmpty();
        HTTP.verifyRequested(GET, REPOSITORIES, 2);
        HTTP.verifyQueryParam(GET, REPOSITORIES, "page", "2");
    }
}
