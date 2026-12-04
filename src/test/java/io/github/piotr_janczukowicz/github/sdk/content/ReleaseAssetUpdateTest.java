package io.github.piotr_janczukowicz.github.sdk.content;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.common.GitHubReleaseAsset;
import io.github.piotr_janczukowicz.github.api.common.GitHubReleaseAssetBuilder;
import io.github.piotr_janczukowicz.github.api.releases.GitHubUpdateReleaseAssetPayload;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

@UnitTest
class ReleaseAssetUpdateTest {

    private static final String OWNER = "octocat";
    private static final String NAME = "hello-world";
    private static final long ID = 77L;

    private final GitHub github = mock(GitHub.class, RETURNS_DEEP_STUBS);
    private final Repository repository = GitHubSdk.of(github).repository(OWNER, NAME);
    private final GitHubReleaseAsset response = RepositoryContentFixtures.releaseAsset();
    private final ReleaseAsset sut = new ReleaseAsset(repository, response);

    @Test
    void update_shouldSendTheChangedFields_whenNameAndLabelAreSet() throws IOException {
        final GitHubReleaseAsset updated =
                GitHubReleaseAssetBuilder.builder(response).name("tool.zip").build();
        when(github.releases().assets().updateReleaseAsset(eq(OWNER), eq(NAME), eq(ID), any()))
                .thenReturn(updated);
        final ArgumentCaptor<GitHubUpdateReleaseAssetPayload> payload =
                ArgumentCaptor.forClass(GitHubUpdateReleaseAssetPayload.class);

        final ReleaseAsset result = sut.update().name("tool.zip").label("Tool").send();

        verify(github.releases().assets()).updateReleaseAsset(eq(OWNER), eq(NAME), eq(ID), payload.capture());
        assertSoftly(softly -> {
            softly.assertThat(result.response()).isSameAs(updated);
            softly.assertThat(payload.getValue().name()).isEqualTo("tool.zip");
            softly.assertThat(payload.getValue().label()).isEqualTo("Tool");
        });
    }

    @Test
    void update_shouldThrowIllegalStateException_whenNothingIsSet() {
        final ReleaseAssetUpdate update = sut.update();

        final Throwable thrown = catchThrowable(update::send);

        assertThat(thrown).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void update_shouldThrowIllegalArgumentException_whenNameIsBlank() {
        final ReleaseAssetUpdate update = sut.update();

        final Throwable thrown = catchThrowable(() -> update.name(" "));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("name");
    }

    @Test
    void update_shouldThrowNullPointerException_whenLabelIsNull() {
        final ReleaseAssetUpdate update = sut.update();

        final Throwable thrown = catchThrowable(() -> update.label(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("label");
    }

    @Test
    void update_shouldSendOnlyTheName_whenOnlyTheNameIsSet() throws IOException {
        when(github.releases().assets().updateReleaseAsset(eq(OWNER), eq(NAME), eq(ID), any()))
                .thenReturn(response);
        final ArgumentCaptor<GitHubUpdateReleaseAssetPayload> payload =
                ArgumentCaptor.forClass(GitHubUpdateReleaseAssetPayload.class);

        sut.update().name("tool.zip").send();

        verify(github.releases().assets()).updateReleaseAsset(eq(OWNER), eq(NAME), eq(ID), payload.capture());
        assertSoftly(softly -> {
            softly.assertThat(payload.getValue().name()).isEqualTo("tool.zip");
            softly.assertThat(payload.getValue().label()).isNull();
        });
    }

    @Test
    void update_shouldSendOnlyTheLabel_whenOnlyTheLabelIsSet() throws IOException {
        when(github.releases().assets().updateReleaseAsset(eq(OWNER), eq(NAME), eq(ID), any()))
                .thenReturn(response);
        final ArgumentCaptor<GitHubUpdateReleaseAssetPayload> payload =
                ArgumentCaptor.forClass(GitHubUpdateReleaseAssetPayload.class);

        sut.update().label("Tool").send();

        verify(github.releases().assets()).updateReleaseAsset(eq(OWNER), eq(NAME), eq(ID), payload.capture());
        assertSoftly(softly -> {
            softly.assertThat(payload.getValue().label()).isEqualTo("Tool");
            softly.assertThat(payload.getValue().name()).isNull();
        });
    }

    @Test
    void constructor_shouldThrowNullPointerException_whenAssetIsNull() {
        final Throwable thrown = catchThrowable(() -> new ReleaseAssetUpdate(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("asset");
    }
}
