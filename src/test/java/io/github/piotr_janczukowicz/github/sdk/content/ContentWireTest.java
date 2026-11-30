package io.github.piotr_janczukowicz.github.sdk.content;

import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.delete;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.get;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.patch;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.post;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.put;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireTarget.REPO;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireTarget.repository;
import static org.assertj.core.api.Assertions.assertThatCode;

import io.github.piotr_janczukowicz.github.api.commits.GitHubCommitStatusState;
import io.github.piotr_janczukowicz.github.api.reactions.GitHubReactionContent;
import io.github.piotr_janczukowicz.github.api.reactions.GitHubReleaseReactionContent;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.wire.WireCall;
import io.github.piotr_janczukowicz.github.sdk.wire.WireSweep;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@IntegrationTest
class ContentWireTest {

    private static final String BRANCH = REPO + "/branches/main";
    private static final String COMMIT = REPO + "/commits/abc123";
    private static final String COMMENT = REPO + "/comments/11";
    private static final String RELEASE = REPO + "/releases/9009";
    private static final String ASSET = REPO + "/releases/assets/77";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                get(
                        "Branch.protection()",
                        BRANCH + "/protection",
                        sdk -> branch(sdk).protection()),
                put(
                        "Branch.updateProtection().send()",
                        BRANCH + "/protection",
                        sdk -> branch(sdk)
                                .updateProtection()
                                .requirePullRequestReviews(1)
                                .send()),
                get(
                        "Branch.rules()",
                        REPO + "/rules/branches/main",
                        sdk -> branch(sdk).rules().toList()),
                get("Branch.refresh()", BRANCH, sdk -> branch(sdk).refresh()),
                get(
                        "BranchProtection.refresh()",
                        BRANCH + "/protection",
                        sdk -> protection(sdk).refresh()),
                delete(
                        "Branch.unprotect()",
                        BRANCH + "/protection",
                        sdk -> branch(sdk).unprotect()),
                get(
                        "Commit.checkRuns()",
                        COMMIT + "/check-runs",
                        sdk -> commit(sdk).checkRuns().toList()),
                get(
                        "Commit.checkRuns(name)",
                        COMMIT + "/check-runs",
                        sdk -> commit(sdk).checkRuns("build").toList()),
                get(
                        "Commit.statuses()",
                        COMMIT + "/statuses",
                        sdk -> commit(sdk).statuses().toList()),
                get(
                        "Commit.combinedStatus()",
                        COMMIT + "/status",
                        sdk -> commit(sdk).combinedStatus()),
                post(
                        "Commit.createStatus(state, context)",
                        REPO + "/statuses/abc123",
                        sdk -> commit(sdk).createStatus(GitHubCommitStatusState.SUCCESS, "ci/build")),
                post(
                        "Commit.createStatus(state, context, description, targetUrl)",
                        REPO + "/statuses/abc123",
                        sdk -> commit(sdk)
                                .createStatus(
                                        GitHubCommitStatusState.FAILURE, "ci/build", "Broken", "https://example.com")),
                get(
                        "Commit.comments()",
                        COMMIT + "/comments",
                        sdk -> commit(sdk).comments().toList()),
                post(
                        "Commit.comment(body)",
                        COMMIT + "/comments",
                        sdk -> commit(sdk).comment("Nice")),
                post(
                        "Commit.comment(body, path, line)",
                        COMMIT + "/comments",
                        sdk -> commit(sdk).comment("Nice", "src/Main.java", 3)),
                get(
                        "Commit.checkSuites()",
                        COMMIT + "/check-suites",
                        sdk -> commit(sdk).checkSuites().toList()),
                get(
                        "CommitComment.refresh()",
                        COMMENT,
                        sdk -> commitComment(sdk).refresh()),
                patch(
                        "CommitComment.update(body)",
                        COMMENT,
                        sdk -> commitComment(sdk).update("Better")),
                delete(
                        "CommitComment.delete()",
                        COMMENT,
                        sdk -> commitComment(sdk).delete()),
                post(
                        "CommitComment.react(content)",
                        COMMENT + "/reactions",
                        sdk -> commitComment(sdk).react(GitHubReactionContent.EYES)),
                get(
                        "CommitComment.reactions()",
                        COMMENT + "/reactions",
                        sdk -> commitComment(sdk).reactions().toList()),
                get(
                        "Release.assets()",
                        RELEASE + "/assets",
                        sdk -> release(sdk).assets().toList()),
                post(
                        "Release.uploadAsset(file)",
                        RELEASE + "/assets",
                        sdk -> release(sdk).uploadAsset(file())),
                post(
                        "Release.uploadAsset(file, contentType, name, label)",
                        RELEASE + "/assets",
                        sdk -> release(sdk).uploadAsset(file(), "text/plain", "notes.txt", "Notes")),
                get("Release.refresh()", RELEASE, sdk -> release(sdk).refresh()),
                delete("Release.delete()", RELEASE, sdk -> release(sdk).delete()),
                patch(
                        "Release.update().send()",
                        RELEASE,
                        sdk -> release(sdk).update().name("One").send()),
                post(
                        "Release.react(content)",
                        RELEASE + "/reactions",
                        sdk -> release(sdk).react(GitHubReleaseReactionContent.ROCKET)),
                get(
                        "Release.reactions()",
                        RELEASE + "/reactions",
                        sdk -> release(sdk).reactions().toList()),
                get("ReleaseAsset.refresh()", ASSET, sdk -> asset(sdk).refresh()),
                patch(
                        "ReleaseAsset.update().send()",
                        ASSET,
                        sdk -> asset(sdk).update().name("renamed.zip").send()),
                get(
                        "ReleaseAsset.download(target)",
                        ASSET,
                        sdk -> asset(sdk)
                                .download(Path.of(System.getProperty("java.io.tmpdir"), "github-sdk-wire-asset.zip"))),
                get("ReleaseAsset.download(out)", ASSET, sdk -> asset(sdk).download(new ByteArrayOutputStream())),
                delete("ReleaseAsset.delete()", ASSET, sdk -> asset(sdk).delete()),
                delete(
                        "RepositoryFile.delete(message)",
                        REPO + "/contents/docs/README.md",
                        sdk -> file(sdk).delete("Remove")),
                delete(
                        "RepositoryFile.delete(message, branch)",
                        REPO + "/contents/docs/README.md",
                        sdk -> file(sdk).delete("Remove", "main")),
                get(
                        "Autolink.refresh()",
                        REPO + "/autolinks/31",
                        sdk -> autolink(sdk).refresh()),
                delete(
                        "Autolink.delete()",
                        REPO + "/autolinks/31",
                        sdk -> autolink(sdk).delete()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) {
        assertThatCode(() -> WireSweep.run(HTTP, call)).doesNotThrowAnyException();
    }

    private static Branch branch(final GitHubSdk sdk) {
        return new Branch(repository(sdk), RepositoryContentFixtures.branch());
    }

    private static BranchProtection protection(final GitHubSdk sdk) {
        return new BranchProtection(branch(sdk), ProtectionFixtures.protection());
    }

    private static Commit commit(final GitHubSdk sdk) {
        return new Commit(repository(sdk), RepositoryContentFixtures.commit());
    }

    private static CommitComment commitComment(final GitHubSdk sdk) {
        return new CommitComment(repository(sdk), ExtrasFixtures.commitComment());
    }

    private static Release release(final GitHubSdk sdk) {
        return new Release(repository(sdk), RepositoryContentFixtures.release());
    }

    private static ReleaseAsset asset(final GitHubSdk sdk) {
        return new ReleaseAsset(repository(sdk), RepositoryContentFixtures.releaseAsset());
    }

    private static RepositoryFile file(final GitHubSdk sdk) {
        return new RepositoryFile(repository(sdk), null, RepositoryContentFixtures.contentFile("base64", "aGVsbG8="));
    }

    private static Autolink autolink(final GitHubSdk sdk) {
        return new Autolink(repository(sdk), ExtrasFixtures.autolink());
    }

    private static Path file() throws IOException {
        final Path file = Files.createTempFile("github-sdk-wire", ".txt");
        file.toFile().deleteOnExit();
        return file;
    }
}
