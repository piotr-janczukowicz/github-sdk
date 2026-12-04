package io.github.piotr_janczukowicz.github.sdk.pages;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.pages.GitHubPagesApi;
import io.github.piotr_janczukowicz.github.api.pages.GitHubPagesBuildType;
import io.github.piotr_janczukowicz.github.api.pages.GitHubPagesSite;
import io.github.piotr_janczukowicz.github.api.pages.GitHubPagesSourceBranchAndPath;
import io.github.piotr_janczukowicz.github.api.pages.GitHubPagesSourcePath;
import io.github.piotr_janczukowicz.github.api.pages.GitHubUpdatePagesSitePayload;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import io.github.piotr_janczukowicz.github.sdk.fixtures.DeploymentFixtures;
import io.github.piotr_janczukowicz.json.OptionalNull;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

@UnitTest
class PagesSiteUpdateTest {

    private static final String OWNER = "octocat";
    private static final String NAME = "hello-world";

    private final GitHub github = mock(GitHub.class, RETURNS_DEEP_STUBS);
    private final GitHubPagesApi api = github.pages();
    private final Repository repository = GitHubSdk.of(github).repository(OWNER, NAME);
    private final PagesSite site = new PagesSite(repository, DeploymentFixtures.pagesSite());

    @Test
    void send_shouldSendOnlyTheSetFieldsAndReturnTheReloadedSite_whenSeveralFieldsAreSet() throws IOException {
        final GitHubPagesSite reloaded = DeploymentFixtures.barePagesSite();
        doReturn(Optional.of(reloaded)).when(api).getPages(OWNER, NAME);

        final PagesSite result = site.update()
                .cname("docs.example.com")
                .httpsEnforced(true)
                .buildType(GitHubPagesBuildType.LEGACY)
                .source("main", GitHubPagesSourcePath.DOCS)
                .send();

        final GitHubUpdatePagesSitePayload payload = sentPayload();
        assertSoftly(softly -> {
            softly.assertThat(payload.cname()).isEqualTo(OptionalNull.of("docs.example.com"));
            softly.assertThat(payload.httpsEnforced()).isTrue();
            softly.assertThat(payload.buildType()).isEqualTo(GitHubPagesBuildType.LEGACY);
            softly.assertThat(payload.source())
                    .isEqualTo(new GitHubPagesSourceBranchAndPath("main", GitHubPagesSourcePath.DOCS));
            softly.assertThat(payload.isPublic()).isNull();
            softly.assertThat(result.response()).isSameAs(reloaded);
            softly.assertThat(result.repository()).isSameAs(repository);
        });
    }

    @Test
    void send_shouldSendANullDomain_whenTheDomainIsCleared() throws IOException {
        doReturn(Optional.of(DeploymentFixtures.barePagesSite())).when(api).getPages(OWNER, NAME);

        site.update().clearCname().send();

        assertThat(sentPayload().cname()).isEqualTo(OptionalNull.ofNull());
    }

    @Test
    void send_shouldSendTheVisibility_whenIsPublicIsSet() throws IOException {
        doReturn(Optional.of(DeploymentFixtures.barePagesSite())).when(api).getPages(OWNER, NAME);

        site.update().isPublic(false).send();

        assertThat(sentPayload().isPublic()).isFalse();
    }

    @Test
    void send_shouldThrowIllegalStateException_whenThereIsNoSiteAfterTheUpdate() throws IOException {
        doReturn(Optional.empty()).when(api).getPages(OWNER, NAME);
        final PagesSiteUpdate update = site.update().httpsEnforced(true);

        final Throwable thrown = catchThrowable(update::send);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("no Pages site");
    }

    @Test
    void send_shouldThrowIllegalStateExceptionWithoutARequest_whenNothingIsSet() {
        final PagesSiteUpdate update = site.update();

        final Throwable thrown = catchThrowable(update::send);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("nothing");
        verifyNoInteractions(api);
    }

    @Test
    void cname_shouldThrowIllegalArgumentException_whenDomainIsBlank() {
        final PagesSiteUpdate update = site.update();

        final Throwable thrown = catchThrowable(() -> update.cname(" "));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("cname");
    }

    @Test
    void buildType_shouldThrowNullPointerException_whenBuildTypeIsNull() {
        final PagesSiteUpdate update = site.update();

        final Throwable thrown = catchThrowable(() -> update.buildType(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("buildType");
    }

    @Test
    void source_shouldThrowIllegalArgumentException_whenBranchIsBlank() {
        final PagesSiteUpdate update = site.update();

        final Throwable thrown = catchThrowable(() -> update.source(" ", GitHubPagesSourcePath.ROOT));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("branch");
    }

    @Test
    void source_shouldThrowNullPointerException_whenPathIsNull() {
        final PagesSiteUpdate update = site.update();

        final Throwable thrown = catchThrowable(() -> update.source("main", null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("path");
    }

    private GitHubUpdatePagesSitePayload sentPayload() throws IOException {
        final ArgumentCaptor<GitHubUpdatePagesSitePayload> payload =
                ArgumentCaptor.forClass(GitHubUpdatePagesSitePayload.class);
        verify(api).updateInformationAboutPagesSite(eq(OWNER), eq(NAME), payload.capture());
        return payload.getValue();
    }
}
