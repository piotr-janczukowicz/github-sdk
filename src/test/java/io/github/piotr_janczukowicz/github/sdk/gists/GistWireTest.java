package io.github.piotr_janczukowicz.github.sdk.gists;

import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.delete;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.get;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.patch;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.post;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.put;
import static org.assertj.core.api.Assertions.assertThatCode;

import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.wire.WireCall;
import io.github.piotr_janczukowicz.github.sdk.wire.WireSweep;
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
                patch(
                        "Gist.update().send()",
                        GIST,
                        sdk -> gist(sdk)
                                .update()
                                .writeFile("hello.txt", "changed")
                                .send()),
                get("Gist.refresh()", GIST, sdk -> gist(sdk).refresh()),
                delete("Gist.delete()", GIST, sdk -> gist(sdk).delete()),
                put("Gist.star()", GIST + "/star", sdk -> gist(sdk).star()),
                delete("Gist.unstar()", GIST + "/star", sdk -> gist(sdk).unstar()),
                get("Gist.isStarred()", GIST + "/star", sdk -> gist(sdk).isStarred()),
                post("Gist.fork()", GIST + "/forks", sdk -> gist(sdk).fork()),
                get("Gist.forks()", GIST + "/forks", sdk -> gist(sdk).forks().toList()),
                get(
                        "Gist.commits()",
                        GIST + "/commits",
                        sdk -> gist(sdk).commits().toList()),
                get("Gist.revision(sha)", GIST + "/abc123", sdk -> gist(sdk).revision("abc123")),
                get(
                        "Gist.comments()",
                        GIST + "/comments",
                        sdk -> gist(sdk).comments().toList()),
                get("Gist.findComment(commentId)", COMMENT, sdk -> gist(sdk).findComment(4004L)),
                post("Gist.comment(body)", GIST + "/comments", sdk -> gist(sdk).comment("Nice")),
                get("GistComment.refresh()", COMMENT, sdk -> comment(sdk).refresh()),
                patch("GistComment.update(body)", COMMENT, sdk -> comment(sdk).update("Better")),
                delete("GistComment.delete()", COMMENT, sdk -> comment(sdk).delete()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) {
        assertThatCode(() -> WireSweep.run(HTTP, call)).doesNotThrowAnyException();
    }

    private static Gist gist(final GitHubSdk sdk) {
        return new Gist(sdk, GistFixtures.gist());
    }

    private static GistComment comment(final GitHubSdk sdk) {
        return new GistComment(gist(sdk), GistFixtures.comment());
    }
}
