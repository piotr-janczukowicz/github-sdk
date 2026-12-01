package io.github.piotr_janczukowicz.github.sdk.gists;

import static io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall.call;
import static io.github.piotr_janczukowicz.http.HttpMethod.DELETE;
import static io.github.piotr_janczukowicz.http.HttpMethod.GET;
import static io.github.piotr_janczukowicz.http.HttpMethod.PATCH;
import static io.github.piotr_janczukowicz.http.HttpMethod.POST;
import static io.github.piotr_janczukowicz.http.HttpMethod.PUT;

import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.fixtures.GistFixtures;
import io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@IntegrationTest
class GistWireTest {

    private static final String GIST = "/gists/" + GistFixtures.ID;
    private static final String COMMENT = GIST + "/comments/4004";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                call(
                        "Gist.update().send()",
                        PATCH,
                        GIST,
                        sdk -> gist(sdk)
                                .update()
                                .writeFile("hello.txt", "changed")
                                .send()),
                call("Gist.refresh()", GET, GIST, sdk -> gist(sdk).refresh()),
                call("Gist.delete()", DELETE, GIST, sdk -> gist(sdk).delete()),
                call("Gist.star()", PUT, GIST + "/star", sdk -> gist(sdk).star()),
                call("Gist.unstar()", DELETE, GIST + "/star", sdk -> gist(sdk).unstar()),
                call("Gist.isStarred()", GET, GIST + "/star", sdk -> gist(sdk).isStarred()),
                call("Gist.fork()", POST, GIST + "/forks", sdk -> gist(sdk).fork()),
                call(
                        "Gist.forks()",
                        GET,
                        GIST + "/forks",
                        sdk -> gist(sdk).forks().toList()),
                call(
                        "Gist.commits()",
                        GET,
                        GIST + "/commits",
                        sdk -> gist(sdk).commits().toList()),
                call(
                        "Gist.revision(sha)",
                        GET,
                        GIST + "/abc123",
                        sdk -> gist(sdk).revision("abc123")),
                call(
                        "Gist.comments()",
                        GET,
                        GIST + "/comments",
                        sdk -> gist(sdk).comments().toList()),
                call(
                        "Gist.findComment(commentId)",
                        GET,
                        COMMENT,
                        sdk -> gist(sdk).findComment(4004L)),
                call(
                        "Gist.comment(body)",
                        POST,
                        GIST + "/comments",
                        sdk -> gist(sdk).comment("Nice")),
                call("GistComment.refresh()", GET, COMMENT, sdk -> comment(sdk).refresh()),
                call(
                        "GistComment.update(body)",
                        PATCH,
                        COMMENT,
                        sdk -> comment(sdk).update("Better")),
                call(
                        "GistComment.delete()",
                        DELETE,
                        COMMENT,
                        sdk -> comment(sdk).delete()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheWire_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        call.reach(HTTP);
    }

    private static Gist gist(final GitHubSdk sdk) {
        return new Gist(sdk, GistFixtures.gist());
    }

    private static GistComment comment(final GitHubSdk sdk) {
        return new GistComment(gist(sdk), GistFixtures.comment());
    }
}
