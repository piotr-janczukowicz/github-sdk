package io.github.piotr_janczukowicz.github.sdk;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.common.GitHubFullRepository;
import io.github.piotr_janczukowicz.github.api.common.GitHubMinimalRepository;
import io.github.piotr_janczukowicz.github.api.common.GitHubSimpleUser;
import io.github.piotr_janczukowicz.github.api.deployments.GitHubEnvironment;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubContributor;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubCreateDispatchEventPayload;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubCreateRepositoryUsingTemplatePayload;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubReplaceAllTopicsPayload;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubRepositoryApi;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubRepositoryTopics;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubTransferRepositoryPayload;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubUpdateRepositoryPayload;
import io.github.piotr_janczukowicz.github.sdk.deployments.Environment;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

@UnitTest
class RepositoryManagementTest {

    private static final String OWNER = "octocat";
    private static final String NAME = "hello-world";

    private final GitHub github = mock(GitHub.class, RETURNS_DEEP_STUBS);
    private final Repository sut = GitHubSdk.of(github).repository(OWNER, NAME);

    @Test
    void archive_shouldSendArchivedAndReturnTheRepository_whenCalled() throws IOException {
        final GitHubFullRepository archived = mock(GitHubFullRepository.class);
        when(archived.name()).thenReturn(NAME);
        final GitHubRepositoryApi api = github.repositories().repository();
        when(api.update(eq(OWNER), eq(NAME), any(GitHubUpdateRepositoryPayload.class)))
                .thenReturn(archived);
        final ArgumentCaptor<GitHubUpdateRepositoryPayload> payload =
                ArgumentCaptor.forClass(GitHubUpdateRepositoryPayload.class);

        final Repository result = sut.archive();

        verify(api).update(eq(OWNER), eq(NAME), payload.capture());
        assertSoftly(softly -> {
            softly.assertThat(payload.getValue().archived()).isTrue();
            softly.assertThat(payload.getValue().name()).isNull();
            softly.assertThat(result.response()).isSameAs(archived);
        });
    }

    @Test
    void delete_shouldDeleteTheRepository_whenCalled() throws IOException {
        final GitHubRepositoryApi api = github.repositories().repository();

        sut.delete();

        verify(api).delete(OWNER, NAME);
    }

    @Test
    void transfer_shouldKeepTheName_whenOnlyTheOwnerIsGiven() throws IOException {
        final GitHubRepositoryApi api = github.repositories().repository();
        stubTransfer(api, "hubot", NAME);
        final ArgumentCaptor<GitHubTransferRepositoryPayload> payload =
                ArgumentCaptor.forClass(GitHubTransferRepositoryPayload.class);

        final Repository moved = sut.transfer("hubot");

        verify(api).transfer(eq(OWNER), eq(NAME), payload.capture());
        assertSoftly(softly -> {
            softly.assertThat(payload.getValue().newOwner()).isEqualTo("hubot");
            softly.assertThat(payload.getValue().newName()).isNull();
            softly.assertThat(moved.owner()).isEqualTo("hubot");
            softly.assertThat(moved.name()).isEqualTo(NAME);
        });
    }

    @Test
    void transfer_shouldRename_whenANewNameIsGiven() throws IOException {
        final GitHubRepositoryApi api = github.repositories().repository();
        stubTransfer(api, "hubot", "renamed");
        final ArgumentCaptor<GitHubTransferRepositoryPayload> payload =
                ArgumentCaptor.forClass(GitHubTransferRepositoryPayload.class);

        final Repository moved = sut.transfer("hubot", "renamed");

        verify(api).transfer(eq(OWNER), eq(NAME), payload.capture());
        assertSoftly(softly -> {
            softly.assertThat(payload.getValue().newName()).isEqualTo("renamed");
            softly.assertThat(moved.name()).isEqualTo("renamed");
        });
    }

    @Test
    void transfer_shouldThrowNullPointerException_whenOwnerIsNull() {
        final Throwable thrown = catchThrowable(() -> sut.transfer(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("newOwner");
    }

    @Test
    void transfer_shouldThrowIllegalArgumentException_whenOwnerIsBlank() {
        final Throwable thrown = catchThrowable(() -> sut.transfer(" "));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("newOwner");
    }

    @Test
    void transfer_shouldThrowIllegalArgumentException_whenNameIsBlank() {
        final Throwable thrown = catchThrowable(() -> sut.transfer("hubot", " "));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("newName");
    }

    @Test
    void topics_shouldReturnTheTopicNames_whenCalled() throws IOException {
        final GitHubRepositoryApi api = github.repositories().repository();
        doReturn(new GitHubRepositoryTopics(List.of("java", "sdk"))).when(api).getAllTopics(OWNER, NAME);

        final List<String> topics = sut.topics();

        assertThat(topics).containsExactly("java", "sdk");
    }

    @Test
    void replaceTopics_shouldSendTheTopicsAndReturnWhatGitHubHolds_whenCalled() throws IOException {
        final GitHubRepositoryApi api = github.repositories().repository();
        doReturn(new GitHubRepositoryTopics(List.of("java")))
                .when(api)
                .replaceAllTopics(eq(OWNER), eq(NAME), any(GitHubReplaceAllTopicsPayload.class));
        final ArgumentCaptor<GitHubReplaceAllTopicsPayload> payload =
                ArgumentCaptor.forClass(GitHubReplaceAllTopicsPayload.class);

        final List<String> topics = sut.replaceTopics(List.of("java"));

        verify(api).replaceAllTopics(eq(OWNER), eq(NAME), payload.capture());
        assertSoftly(softly -> {
            softly.assertThat(payload.getValue().names()).containsExactly("java");
            softly.assertThat(topics).containsExactly("java");
        });
    }

    @Test
    void replaceTopics_shouldThrowNullPointerException_whenTopicsAreNull() {
        final Throwable thrown = catchThrowable(() -> sut.replaceTopics(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("topics");
    }

    @Test
    void replaceTopics_shouldThrowIllegalArgumentException_whenATopicIsBlank() {
        final Throwable thrown = catchThrowable(() -> sut.replaceTopics(List.of(" ")));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("topics");
    }

    @Test
    void replaceTopics_shouldSendAnEmptyList_whenNoTopicsAreGiven() throws IOException {
        final GitHubRepositoryApi api = github.repositories().repository();
        doReturn(new GitHubRepositoryTopics(List.of()))
                .when(api)
                .replaceAllTopics(eq(OWNER), eq(NAME), any(GitHubReplaceAllTopicsPayload.class));
        final ArgumentCaptor<GitHubReplaceAllTopicsPayload> payload =
                ArgumentCaptor.forClass(GitHubReplaceAllTopicsPayload.class);

        final List<String> topics = sut.replaceTopics(List.of());

        verify(api).replaceAllTopics(eq(OWNER), eq(NAME), payload.capture());
        assertSoftly(softly -> {
            softly.assertThat(payload.getValue().names()).isEmpty();
            softly.assertThat(topics).isEmpty();
        });
    }

    @Test
    void languages_shouldReturnTheBytesPerLanguage_whenCalled() throws IOException {
        final GitHubRepositoryApi api = github.repositories().repository();
        doReturn(Map.of("Java", 1200)).when(api).listLanguages(OWNER, NAME);

        final Map<String, Integer> languages = sut.languages();

        assertThat(languages).containsEntry("Java", 1200);
    }

    @Test
    void contributors_shouldStreamTheContributors_whenTheyExist() throws IOException {
        final GitHubContributor contributor = mock(GitHubContributor.class);
        when(github.repositories().repository().listContributors(eq(OWNER), eq(NAME)).stream())
                .thenReturn(Stream.of(contributor));

        final List<GitHubContributor> contributors = sut.contributors().toList();

        assertThat(contributors).containsExactly(contributor);
    }

    @Test
    void dispatchEvent_shouldSendOnlyTheType_whenNoPayloadIsGiven() throws IOException {
        final GitHubRepositoryApi api = github.repositories().repository();
        final ArgumentCaptor<GitHubCreateDispatchEventPayload> payload =
                ArgumentCaptor.forClass(GitHubCreateDispatchEventPayload.class);

        sut.dispatchEvent("deploy");

        verify(api).createDispatchEvent(eq(OWNER), eq(NAME), payload.capture());
        assertSoftly(softly -> {
            softly.assertThat(payload.getValue().eventType()).isEqualTo("deploy");
            softly.assertThat(payload.getValue().clientPayload()).isNull();
        });
    }

    @Test
    void dispatchEvent_shouldSendTheClientPayload_whenOneIsGiven() throws IOException {
        final GitHubRepositoryApi api = github.repositories().repository();
        final ArgumentCaptor<GitHubCreateDispatchEventPayload> payload =
                ArgumentCaptor.forClass(GitHubCreateDispatchEventPayload.class);

        sut.dispatchEvent("deploy", Map.of("environment", "staging"));

        verify(api).createDispatchEvent(eq(OWNER), eq(NAME), payload.capture());
        assertThat(payload.getValue().clientPayload()).containsEntry("environment", "staging");
    }

    @Test
    void dispatchEvent_shouldThrowIllegalArgumentException_whenTypeIsBlank() {
        final Throwable thrown = catchThrowable(() -> sut.dispatchEvent(" "));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("eventType");
    }

    @Test
    void dispatchEvent_shouldThrowNullPointerException_whenPayloadIsNull() {
        final Throwable thrown = catchThrowable(() -> sut.dispatchEvent("deploy", null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("clientPayload");
    }

    @Test
    void dispatchEvent_shouldAcceptNullValues_whenThePayloadHasThem() throws IOException {
        final Map<String, Object> payload = new HashMap<>();
        payload.put("ref", null);
        final GitHubRepositoryApi api = github.repositories().repository();
        final ArgumentCaptor<GitHubCreateDispatchEventPayload> captor =
                ArgumentCaptor.forClass(GitHubCreateDispatchEventPayload.class);

        sut.dispatchEvent("deploy", payload);

        verify(api).createDispatchEvent(eq(OWNER), eq(NAME), captor.capture());
        assertThat(captor.getValue().clientPayload()).containsEntry("ref", null);
    }

    @Test
    void dispatchEvent_shouldThrowNullPointerException_whenTypeIsNull() {
        final Throwable thrown = catchThrowable(() -> sut.dispatchEvent(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("eventType");
    }

    @Test
    void createFromTemplate_shouldCreateFromTheTemplate_whenOwnerAndNameAreGiven() throws IOException {
        final GitHubSimpleUser creator = mock(GitHubSimpleUser.class);
        when(creator.login()).thenReturn("hubot");
        final GitHubFullRepository created = mock(GitHubFullRepository.class);
        when(created.name()).thenReturn("from-template");
        when(created.owner()).thenReturn(creator);
        final GitHubRepositoryApi api = github.repositories().repository();
        doReturn(created)
                .when(api)
                .createUsingTemplate(eq(OWNER), eq(NAME), any(GitHubCreateRepositoryUsingTemplatePayload.class));
        final ArgumentCaptor<GitHubCreateRepositoryUsingTemplatePayload> payload =
                ArgumentCaptor.forClass(GitHubCreateRepositoryUsingTemplatePayload.class);

        final Repository generated = sut.createFromTemplate("hubot", "from-template");

        verify(api).createUsingTemplate(eq(OWNER), eq(NAME), payload.capture());
        assertSoftly(softly -> {
            softly.assertThat(payload.getValue().owner()).isEqualTo("hubot");
            softly.assertThat(payload.getValue().name()).isEqualTo("from-template");
            softly.assertThat(generated.owner()).isEqualTo("hubot");
            softly.assertThat(generated.name()).isEqualTo("from-template");
            softly.assertThat(generated.response()).isSameAs(created);
        });
    }

    @Test
    void createFromTemplate_shouldThrowIllegalArgumentException_whenOwnerIsBlank() {
        final Throwable thrown = catchThrowable(() -> sut.createFromTemplate(" ", "from-template"));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("newOwner");
    }

    @Test
    void createFromTemplate_shouldThrowIllegalArgumentException_whenNameIsBlank() {
        final Throwable thrown = catchThrowable(() -> sut.createFromTemplate("hubot", " "));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("newName");
    }

    @Test
    void createFromTemplate_shouldThrowNullPointerException_whenPayloadIsNull() {
        final Throwable thrown = catchThrowable(() -> sut.createFromTemplate(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("payload");
    }

    @Test
    void createWebhook_shouldThrowIllegalArgumentException_whenAnEventNameIsBlank() {
        final Throwable thrown =
                catchThrowable(() -> sut.createWebhook("https://example.com/hook", List.of("push", " ")));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("events");
    }

    @Test
    void saveEnvironment_shouldReturnTheExistingEnvironmentWithoutAPut_whenItExists() throws IOException {
        final GitHubEnvironment existing = mock(GitHubEnvironment.class);
        when(github.deployments().environments().getEnvironment(OWNER, NAME, "prod"))
                .thenReturn(Optional.of(existing));

        final Environment result = sut.saveEnvironment("prod");

        assertThat(result.response()).isSameAs(existing);
        verify(github.deployments().environments(), never()).createOrUpdateEnvironment(any(), any(), any(), any());
    }

    private void stubTransfer(final GitHubRepositoryApi api, final String newOwner, final String newName)
            throws IOException {
        final GitHubSimpleUser owner = mock(GitHubSimpleUser.class);
        when(owner.login()).thenReturn(newOwner);
        final GitHubMinimalRepository moved = mock(GitHubMinimalRepository.class);
        when(moved.owner()).thenReturn(owner);
        when(moved.name()).thenReturn(newName);
        doReturn(moved).when(api).transfer(eq(OWNER), eq(NAME), any(GitHubTransferRepositoryPayload.class));
    }
}
