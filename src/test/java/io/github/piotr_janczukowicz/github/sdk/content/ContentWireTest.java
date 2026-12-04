package io.github.piotr_janczukowicz.github.sdk.content;

import static io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall.REPO;
import static io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall.call;
import static io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall.repository;
import static io.github.piotr_janczukowicz.http.HttpMethod.DELETE;
import static io.github.piotr_janczukowicz.http.HttpMethod.GET;
import static io.github.piotr_janczukowicz.http.HttpMethod.PATCH;
import static io.github.piotr_janczukowicz.http.HttpMethod.POST;
import static io.github.piotr_janczukowicz.http.HttpMethod.PUT;

import io.github.piotr_janczukowicz.github.api.commits.GitHubCommitStatusState;
import io.github.piotr_janczukowicz.github.api.reactions.GitHubReactionContent;
import io.github.piotr_janczukowicz.github.api.reactions.GitHubReleaseReactionContent;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.fixtures.ExtrasFixtures;
import io.github.piotr_janczukowicz.github.sdk.fixtures.ProtectionFixtures;
import io.github.piotr_janczukowicz.github.sdk.fixtures.RepositoryContentFixtures;
import io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall;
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
                call(
                        "Branch.protection()",
                        GET,
                        BRANCH + "/protection",
                        sdk -> branch(sdk).protection()),
                call(
                        "Branch.updateProtection().send()",
                        PUT,
                        BRANCH + "/protection",
                        sdk -> branch(sdk)
                                .updateProtection()
                                .requirePullRequestReviews(1)
                                .send()),
                call(
                        "Branch.rules()",
                        GET,
                        REPO + "/rules/branches/main",
                        sdk -> branch(sdk).rules().toList()),
                call("Branch.refresh()", GET, BRANCH, sdk -> branch(sdk).refresh()),
                call(
                        "BranchProtection.refresh()",
                        GET,
                        BRANCH + "/protection",
                        sdk -> protection(sdk).refresh()),
                call(
                        "Branch.unprotect()",
                        DELETE,
                        BRANCH + "/protection",
                        sdk -> branch(sdk).unprotect()),
                call(
                        "Commit.checkRuns()",
                        GET,
                        COMMIT + "/check-runs",
                        sdk -> commit(sdk).checkRuns().toList()),
                call(
                        "Commit.checkRuns(name)",
                        GET,
                        COMMIT + "/check-runs",
                        sdk -> commit(sdk).checkRuns("build").toList()),
                call(
                        "Commit.statuses()",
                        GET,
                        COMMIT + "/statuses",
                        sdk -> commit(sdk).statuses().toList()),
                call(
                        "Commit.combinedStatus()",
                        GET,
                        COMMIT + "/status",
                        sdk -> commit(sdk).combinedStatus()),
                call(
                        "Commit.createStatus(state, context)",
                        POST,
                        REPO + "/statuses/abc123",
                        sdk -> commit(sdk).createStatus(GitHubCommitStatusState.SUCCESS, "ci/build")),
                call(
                        "Commit.createStatus(state, context, description, targetUrl)",
                        POST,
                        REPO + "/statuses/abc123",
                        sdk -> commit(sdk)
                                .createStatus(
                                        GitHubCommitStatusState.FAILURE, "ci/build", "Broken", "https://example.com")),
                call(
                        "Commit.comments()",
                        GET,
                        COMMIT + "/comments",
                        sdk -> commit(sdk).comments().toList()),
                call(
                        "Commit.comment(body)",
                        POST,
                        COMMIT + "/comments",
                        sdk -> commit(sdk).comment("Nice")),
                call(
                        "Commit.comment(body, path, line)",
                        POST,
                        COMMIT + "/comments",
                        sdk -> commit(sdk).comment("Nice", "src/Main.java", 3)),
                call(
                        "Commit.checkSuites()",
                        GET,
                        COMMIT + "/check-suites",
                        sdk -> commit(sdk).checkSuites().toList()),
                call(
                        "CommitComment.refresh()",
                        GET,
                        COMMENT,
                        sdk -> commitComment(sdk).refresh()),
                call(
                        "CommitComment.update(body)",
                        PATCH,
                        COMMENT,
                        sdk -> commitComment(sdk).update("Better")),
                call(
                        "CommitComment.delete()",
                        DELETE,
                        COMMENT,
                        sdk -> commitComment(sdk).delete()),
                call(
                        "CommitComment.react(content)",
                        POST,
                        COMMENT + "/reactions",
                        sdk -> commitComment(sdk).react(GitHubReactionContent.EYES)),
                call(
                        "CommitComment.reactions()",
                        GET,
                        COMMENT + "/reactions",
                        sdk -> commitComment(sdk).reactions().toList()),
                call(
                        "Release.assets()",
                        GET,
                        RELEASE + "/assets",
                        sdk -> release(sdk).assets().toList()),
                call(
                        "Release.uploadAsset(file)",
                        POST,
                        RELEASE + "/assets",
                        sdk -> release(sdk).uploadAsset(file())),
                call(
                        "Release.uploadAsset(file, contentType, name, label)",
                        POST,
                        RELEASE + "/assets",
                        sdk -> release(sdk).uploadAsset(file(), "text/plain", "notes.txt", "Notes")),
                call("Release.refresh()", GET, RELEASE, sdk -> release(sdk).refresh()),
                call("Release.delete()", DELETE, RELEASE, sdk -> release(sdk).delete()),
                call(
                        "Release.update().send()",
                        PATCH,
                        RELEASE,
                        sdk -> release(sdk).update().name("One").send()),
                call(
                        "Release.react(content)",
                        POST,
                        RELEASE + "/reactions",
                        sdk -> release(sdk).react(GitHubReleaseReactionContent.ROCKET)),
                call(
                        "Release.reactions()",
                        GET,
                        RELEASE + "/reactions",
                        sdk -> release(sdk).reactions().toList()),
                call("ReleaseAsset.refresh()", GET, ASSET, sdk -> asset(sdk).refresh()),
                call(
                        "ReleaseAsset.update().send()",
                        PATCH,
                        ASSET,
                        sdk -> asset(sdk).update().name("renamed.zip").send()),
                call(
                        "ReleaseAsset.download(target)",
                        GET,
                        ASSET,
                        sdk -> asset(sdk)
                                .download(Path.of(System.getProperty("java.io.tmpdir"), "github-sdk-wire-asset.zip"))),
                call("ReleaseAsset.download(out)", GET, ASSET, sdk -> asset(sdk).download(new ByteArrayOutputStream())),
                call("ReleaseAsset.delete()", DELETE, ASSET, sdk -> asset(sdk).delete()),
                call(
                        "RepositoryFile.delete(message)",
                        DELETE,
                        REPO + "/contents/docs/README.md",
                        sdk -> file(sdk).delete("Remove")),
                call(
                        "RepositoryFile.delete(message, branch)",
                        DELETE,
                        REPO + "/contents/docs/README.md",
                        sdk -> file(sdk).delete("Remove", "main")),
                call(
                        "Autolink.refresh()",
                        GET,
                        REPO + "/autolinks/31",
                        sdk -> autolink(sdk).refresh()),
                call(
                        "Autolink.delete()",
                        DELETE,
                        REPO + "/autolinks/31",
                        sdk -> autolink(sdk).delete()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheWire_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        call.reach(HTTP);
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
        return new RepositoryFile(repository(sdk), RepositoryContentFixtures.contentFile("base64", "aGVsbG8="), null);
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
