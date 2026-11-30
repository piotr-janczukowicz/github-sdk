package io.github.piotr_janczukowicz.github.sdk.issues;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.common.GitHubLabel;
import io.github.piotr_janczukowicz.github.api.common.GitHubLabelBuilder;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import io.github.piotr_janczukowicz.github.sdk.internal.Internals;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

@UnitTest
class LabelTest {

    private final GitHub github = mock(GitHub.class, RETURNS_DEEP_STUBS);
    private final Repository repository = GitHubSdk.of(github).repository("octocat", "hello-world");
    private final GitHubLabel response = IssuesFixtures.label();
    private final Label sut = new Label(repository, response);
    private final Label handle = Internals.labelHandle(repository, "bug");

    @Test
    void accessors_shouldExposeTheResponse_whenLabelIsLoaded() {
        assertSoftly(softly -> {
            softly.assertThat(sut.repository()).isSameAs(repository);
            softly.assertThat(sut.name()).isEqualTo("bug");
            softly.assertThat(sut.color()).isEqualTo("d73a4a");
            softly.assertThat(sut.description()).isEmpty();
            softly.assertThat(sut.isDefault()).isTrue();
            softly.assertThat(sut.response()).isSameAs(response);
        });
    }

    @Test
    void description_shouldReturnTheDescription_whenTheResponseHasOne() {
        final Label described = new Label(
                repository,
                GitHubLabelBuilder.builder(response)
                        .description("Something broke")
                        .build());

        final Optional<String> description = described.description();

        assertThat(description).contains("Something broke");
    }

    @Test
    void refresh_shouldReturnTheReloadedLabel_whenGitHubHasIt() throws IOException {
        final GitHubLabel reloaded =
                GitHubLabelBuilder.builder(response).color("ffffff").build();
        when(github.issues().labels().getLabel("octocat", "hello-world", "bug")).thenReturn(Optional.of(reloaded));

        final Label refreshed = sut.refresh();

        assertSoftly(softly -> {
            softly.assertThat(refreshed.response()).isSameAs(reloaded);
            softly.assertThat(sut.color()).isEqualTo("d73a4a");
        });
    }

    @Test
    void refresh_shouldThrowIllegalStateException_whenTheLabelIsGone() throws IOException {
        when(github.issues().labels().getLabel("octocat", "hello-world", "bug")).thenReturn(Optional.empty());

        final Throwable thrown = catchThrowable(sut::refresh);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("bug");
    }

    @Test
    void delete_shouldDeleteTheLabel_whenCalled() throws IOException {
        sut.delete();

        verify(github.issues().labels()).deleteLabel("octocat", "hello-world", "bug");
    }

    @Test
    void name_shouldReturnName_whenLabelIsAHandle() {
        final String name = handle.name();

        assertThat(name).isEqualTo("bug");
    }

    @Test
    void accessors_shouldThrowIllegalStateException_whenLabelIsAHandle() {
        final List<Throwable> thrown = List.of(
                catchThrowable(handle::color),
                catchThrowable(handle::description),
                catchThrowable(handle::isDefault),
                catchThrowable(handle::response));

        assertThat(thrown)
                .isNotEmpty()
                .allSatisfy(each -> assertThat(each)
                        .isInstanceOf(IllegalStateException.class)
                        .hasMessage("Label bug is not loaded; call find()"));
    }

    @Test
    void delete_shouldDeleteByName_whenLabelIsAHandle() throws IOException {
        handle.delete();

        verify(github.issues().labels()).deleteLabel("octocat", "hello-world", "bug");
    }

    @Test
    void find_shouldReturnLoadedLabel_whenGitHubAnswers() throws IOException {
        when(github.issues().labels().getLabel("octocat", "hello-world", "bug")).thenReturn(Optional.of(response));

        final Optional<Label> found = handle.find();

        assertThat(found.map(Label::color)).hasValue("d73a4a");
    }

    @Test
    void find_shouldReturnEmpty_whenGitHubAnswers404() throws IOException {
        when(github.issues().labels().getLabel("octocat", "hello-world", "bug")).thenReturn(Optional.empty());

        final Optional<Label> found = handle.find();

        assertThat(found).isEmpty();
    }

    @Test
    void refresh_shouldLoad_whenLabelIsAHandle() throws IOException {
        when(github.issues().labels().getLabel("octocat", "hello-world", "bug")).thenReturn(Optional.of(response));

        final Label refreshed = handle.refresh();

        assertThat(refreshed.response()).isSameAs(response);
    }

    @Test
    void labelHandle_shouldMakeNoRequest_whenBuilt() {
        final GitHub client = mock(GitHub.class);

        final Label built = Internals.labelHandle(GitHubSdk.of(client).repository("octocat", "hello-world"), "bug");

        assertThat(built.name()).isEqualTo("bug");
        verifyNoInteractions(client);
    }
}
