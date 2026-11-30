package io.github.piotr_janczukowicz.github.sdk;

import static io.github.piotr_janczukowicz.github.sdk.fixtures.StubServerFixtures.PER_PAGE;
import static io.github.piotr_janczukowicz.http.HttpMethod.GET;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.github.api.users.GitHubUser;
import io.github.piotr_janczukowicz.github.client.GitHubClient;
import io.github.piotr_janczukowicz.github.sdk.fixtures.StubServerFixtures;
import io.github.piotr_janczukowicz.github.sdk.gists.Gist;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

@IntegrationTest
class UserPagingTest {

    private static final String GISTS = "/users/octocat/gists";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    @Test
    void gists_shouldAskForTheFirstPageWithoutAPageNumber_whenListed() throws IOException {
        HTTP.stub(GET, GISTS, StubServerFixtures.emptyPage());
        final GitHubUser response = mock(GitHubUser.class);
        when(response.login()).thenReturn("octocat");

        final List<Gist> gists;
        try (GitHubClient client = StubServerFixtures.client(HTTP)) {
            gists = new User(GitHubSdk.of(client), response).gists().toList();
        }

        assertThat(gists).isEmpty();
        HTTP.verifyQueryParam(GET, GISTS, "per_page", PER_PAGE);
        HTTP.verifyNoQueryParam(GET, GISTS, "page");
    }
}
