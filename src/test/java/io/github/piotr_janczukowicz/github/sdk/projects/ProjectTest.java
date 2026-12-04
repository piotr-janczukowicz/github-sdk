package io.github.piotr_janczukowicz.github.sdk.projects;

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
import io.github.piotr_janczukowicz.github.api.projects.GitHubAddProjectFieldBasic;
import io.github.piotr_janczukowicz.github.api.projects.GitHubAddProjectFieldBasicDataType;
import io.github.piotr_janczukowicz.github.api.projects.GitHubAddProjectFieldSingleSelect;
import io.github.piotr_janczukowicz.github.api.projects.GitHubAddProjectItemPayload;
import io.github.piotr_janczukowicz.github.api.projects.GitHubCreateDraftItemPayload;
import io.github.piotr_janczukowicz.github.api.projects.GitHubCreateProjectViewPayload;
import io.github.piotr_janczukowicz.github.api.projects.GitHubListProjectItemsFilter;
import io.github.piotr_janczukowicz.github.api.projects.GitHubProject;
import io.github.piotr_janczukowicz.github.api.projects.GitHubProjectField;
import io.github.piotr_janczukowicz.github.api.projects.GitHubProjectFieldSingleSelectOption;
import io.github.piotr_janczukowicz.github.api.projects.GitHubProjectItem;
import io.github.piotr_janczukowicz.github.api.projects.GitHubProjectItemContentType;
import io.github.piotr_janczukowicz.github.api.projects.GitHubProjectItemSimple;
import io.github.piotr_janczukowicz.github.api.projects.GitHubProjectState;
import io.github.piotr_janczukowicz.github.api.projects.GitHubProjectView;
import io.github.piotr_janczukowicz.github.api.projects.GitHubProjectViewLayout;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import io.github.piotr_janczukowicz.github.sdk.issues.Issue;
import io.github.piotr_janczukowicz.github.sdk.pulls.PullRequest;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

@UnitTest
class ProjectTest {

    private static final String LOGIN = "octocat";
    private static final long NUMBER = ProjectFixtures.NUMBER;
    private static final long ITEM_ID = ProjectFixtures.ITEM_ID;

    private final GitHub github = mock(GitHub.class, RETURNS_DEEP_STUBS);
    private final Projects projects = Projects.forUser(GitHubSdk.of(github), LOGIN);
    private final GitHubProject response = ProjectFixtures.project();
    private final GitHubProjectItemSimple added = ProjectFixtures.itemSimple();
    private final Project sut = new Project(projects, response);
    private final Repository repository =
            GitHubSdk.of(mock(GitHub.class, RETURNS_DEEP_STUBS)).repository("octocat", "hello-world");

    @Test
    void constructor_shouldExposeTheResponse_whenProjectIsLoaded() {
        assertSoftly(softly -> {
            softly.assertThat(sut.number()).isEqualTo(NUMBER);
            softly.assertThat(sut.nodeId()).contains("PVT_1");
            softly.assertThat(sut.ownerLogin()).isEqualTo("octocat");
            softly.assertThat(sut.title()).isEqualTo("Roadmap");
            softly.assertThat(sut.state()).contains(GitHubProjectState.OPEN);
            softly.assertThat(sut.isPublic()).isTrue();
            softly.assertThat(sut.response()).isSameAs(response);
        });
    }

    @Test
    void projects_shouldReturnTheProjectsTheProjectWasMadeFrom_whenCalled() {
        assertThat(sut.projects()).isSameAs(projects);
    }

    @Test
    void constructor_shouldThrowNullPointerException_whenProjectsIsNull() {
        final Throwable thrown = catchThrowable(() -> new Project(null, response));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("projects");
    }

    @Test
    void refresh_shouldReturnTheReloadedProject_whenItExists() throws IOException {
        final GitHubProject reloaded = ProjectFixtures.project();
        when(github.projects().project().getForUser(LOGIN, NUMBER)).thenReturn(Optional.of(reloaded));

        final Project result = sut.refresh();

        assertThat(result.response()).isSameAs(reloaded);
    }

    @Test
    void refresh_shouldThrowIllegalStateException_whenTheProjectIsGone() throws IOException {
        when(github.projects().project().getForUser(LOGIN, NUMBER)).thenReturn(Optional.empty());

        final Throwable thrown = catchThrowable(sut::refresh);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("is gone");
    }

    @Test
    void items_shouldStreamTheItems_whenCalledWithoutAFilter() throws IOException {
        final GitHubProjectItem listed = ProjectFixtures.item();
        when(github
                        .projects()
                        .items()
                        .listItemsForUser(eq(LOGIN), eq(NUMBER), any(GitHubListProjectItemsFilter.class))
                        .stream())
                .thenReturn(Stream.of(listed));
        final ArgumentCaptor<GitHubListProjectItemsFilter> filter =
                ArgumentCaptor.forClass(GitHubListProjectItemsFilter.class);

        final List<ProjectItem> items = sut.items().toList();

        verify(github.projects().items()).listItemsForUser(eq(LOGIN), eq(NUMBER), filter.capture());
        assertSoftly(softly -> {
            softly.assertThat(items)
                    .singleElement()
                    .satisfies(item -> assertSoftly(inner -> {
                        inner.assertThat(item.response()).isSameAs(listed);
                        inner.assertThat(item.project()).isSameAs(sut);
                    }));
            softly.assertThat(filter.getValue().q()).isNull();
        });
    }

    @Test
    void items_shouldSendTheQuery_whenOneIsGiven() throws IOException {
        when(github
                        .projects()
                        .items()
                        .listItemsForUser(eq(LOGIN), eq(NUMBER), any(GitHubListProjectItemsFilter.class))
                        .stream())
                .thenReturn(Stream.empty());
        final ArgumentCaptor<GitHubListProjectItemsFilter> filter =
                ArgumentCaptor.forClass(GitHubListProjectItemsFilter.class);

        final List<ProjectItem> found = sut.items("is:issue").toList();

        verify(github.projects().items()).listItemsForUser(eq(LOGIN), eq(NUMBER), filter.capture());
        assertSoftly(softly -> {
            softly.assertThat(found).isEmpty();
            softly.assertThat(filter.getValue().q()).isEqualTo("is:issue");
        });
    }

    @Test
    void items_shouldThrowNullPointerException_whenQueryIsNull() {
        final Throwable thrown = catchThrowable(() -> sut.items(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("query");
    }

    @Test
    void items_shouldThrowIllegalArgumentException_whenQueryIsBlank() {
        final Throwable thrown = catchThrowable(() -> sut.items(" "));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("query");
    }

    @Test
    void item_shouldReturnTheItem_whenItExists() throws IOException {
        final GitHubProjectItem loaded = ProjectFixtures.item();
        when(github.projects().items().getUserItem(LOGIN, NUMBER, ITEM_ID)).thenReturn(Optional.of(loaded));

        final Optional<ProjectItem> found = sut.item(ITEM_ID);

        assertThat(found)
                .get()
                .satisfies(item -> assertSoftly(softly -> {
                    softly.assertThat(item.response()).isSameAs(loaded);
                    softly.assertThat(item.project()).isSameAs(sut);
                }));
    }

    @Test
    void item_shouldBeEmpty_whenItDoesNotExist() throws IOException {
        when(github.projects().items().getUserItem(LOGIN, NUMBER, ITEM_ID)).thenReturn(Optional.empty());

        final Optional<ProjectItem> found = sut.item(ITEM_ID);

        assertThat(found).isEmpty();
    }

    @Test
    void addIssue_shouldAddByTheRepositoryOfTheIssue_whenItIsNotTheOwnerOfTheProject() throws IOException {
        final Issue issue = mock(Issue.class);
        when(issue.repository()).thenReturn(GitHubSdk.of(mock(GitHub.class)).repository("hubot", "linguist"));
        when(issue.number()).thenReturn(12);
        final GitHubProjectItem loaded = ProjectFixtures.item();
        when(github.projects().items().addItemForUser(eq(LOGIN), eq(NUMBER), any()))
                .thenReturn(added);
        when(github.projects().items().getUserItem(LOGIN, NUMBER, ITEM_ID)).thenReturn(Optional.of(loaded));
        final ArgumentCaptor<GitHubAddProjectItemPayload> payload =
                ArgumentCaptor.forClass(GitHubAddProjectItemPayload.class);

        final ProjectItem result = sut.addIssue(issue);

        verify(github.projects().items()).addItemForUser(eq(LOGIN), eq(NUMBER), payload.capture());
        assertSoftly(softly -> {
            softly.assertThat(result.response()).isSameAs(loaded);
            softly.assertThat(payload.getValue().type()).isEqualTo(GitHubProjectItemContentType.ISSUE);
            softly.assertThat(payload.getValue().owner()).isEqualTo("hubot");
            softly.assertThat(payload.getValue().repo()).isEqualTo("linguist");
            softly.assertThat(payload.getValue().number()).isEqualTo(12);
        });
    }

    @Test
    void addPullRequest_shouldAddByRepositoryAndReturnTheItem_whenCalled() throws IOException {
        final PullRequest pullRequest = mock(PullRequest.class);
        when(pullRequest.repository()).thenReturn(repository);
        when(pullRequest.number()).thenReturn(34);
        final GitHubProjectItem loaded = ProjectFixtures.item();
        when(github.projects().items().addItemForUser(eq(LOGIN), eq(NUMBER), any()))
                .thenReturn(added);
        when(github.projects().items().getUserItem(LOGIN, NUMBER, ITEM_ID)).thenReturn(Optional.of(loaded));
        final ArgumentCaptor<GitHubAddProjectItemPayload> payload =
                ArgumentCaptor.forClass(GitHubAddProjectItemPayload.class);

        final ProjectItem result = sut.addPullRequest(pullRequest);

        verify(github.projects().items()).addItemForUser(eq(LOGIN), eq(NUMBER), payload.capture());
        assertSoftly(softly -> {
            softly.assertThat(result.response()).isSameAs(loaded);
            softly.assertThat(payload.getValue().type()).isEqualTo(GitHubProjectItemContentType.PULL_REQUEST);
            softly.assertThat(payload.getValue().number()).isEqualTo(34);
        });
    }

    @Test
    void addIssue_shouldThrowIllegalStateException_whenTheAddedItemIsNotFound() throws IOException {
        final Issue issue = mock(Issue.class);
        when(issue.repository()).thenReturn(repository);
        when(issue.number()).thenReturn(12);
        when(github.projects().items().addItemForUser(eq(LOGIN), eq(NUMBER), any()))
                .thenReturn(added);
        when(github.projects().items().getUserItem(LOGIN, NUMBER, ITEM_ID)).thenReturn(Optional.empty());

        final Throwable thrown = catchThrowable(() -> sut.addIssue(issue));

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("not found");
    }

    @Test
    void addDraft_shouldSendTitleAndBodyAndReturnTheItem_whenCalled() throws IOException {
        final GitHubProjectItem loaded = ProjectFixtures.item();
        when(github.projects()
                        .drafts()
                        .createDraftItemForAuthenticatedUser(
                                eq(String.valueOf(ProjectFixtures.OWNER_ID)), eq(NUMBER), any()))
                .thenReturn(added);
        when(github.projects().items().getUserItem(LOGIN, NUMBER, ITEM_ID)).thenReturn(Optional.of(loaded));
        final ArgumentCaptor<GitHubCreateDraftItemPayload> payload =
                ArgumentCaptor.forClass(GitHubCreateDraftItemPayload.class);

        final ProjectItem result = sut.addDraft("Idea", "Details");

        verify(github.projects().drafts())
                .createDraftItemForAuthenticatedUser(
                        eq(String.valueOf(ProjectFixtures.OWNER_ID)), eq(NUMBER), payload.capture());
        assertSoftly(softly -> {
            softly.assertThat(result.response()).isSameAs(loaded);
            softly.assertThat(payload.getValue().title()).isEqualTo("Idea");
            softly.assertThat(payload.getValue().body()).isEqualTo("Details");
        });
    }

    @Test
    void addDraft_shouldThrowIllegalArgumentException_whenTitleIsBlank() {
        final Throwable thrown = catchThrowable(() -> sut.addDraft(" ", null));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("title");
    }

    @Test
    void addDraft_shouldThrowNullPointerException_whenTitleIsNull() {
        final Throwable thrown = catchThrowable(() -> sut.addDraft(null, "Details"));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("title");
    }

    @Test
    void addIssue_shouldThrowNullPointerException_whenIssueIsNull() {
        final Throwable thrown = catchThrowable(() -> sut.addIssue(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("issue");
    }

    @Test
    void addPullRequest_shouldThrowNullPointerException_whenPullRequestIsNull() {
        final Throwable thrown = catchThrowable(() -> sut.addPullRequest(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("pullRequest");
    }

    @Test
    void fields_shouldStreamTheFields_whenTheyExist() throws IOException {
        final GitHubProjectField listed = ProjectFixtures.field();
        when(github.projects().fields().listFieldsForUser(LOGIN, NUMBER).stream())
                .thenReturn(Stream.of(listed));

        final List<ProjectField> fields = sut.fields().toList();

        assertThat(fields)
                .singleElement()
                .satisfies(field -> assertSoftly(softly -> {
                    softly.assertThat(field.response()).isSameAs(listed);
                    softly.assertThat(field.project()).isSameAs(sut);
                }));
    }

    @Test
    void field_shouldReturnTheField_whenItExists() throws IOException {
        final GitHubProjectField loaded = ProjectFixtures.field();
        when(github.projects().fields().getFieldForUser(LOGIN, NUMBER, ProjectFixtures.FIELD_ID))
                .thenReturn(Optional.of(loaded));

        final Optional<ProjectField> found = sut.field(ProjectFixtures.FIELD_ID);

        assertThat(found)
                .get()
                .satisfies(field -> assertSoftly(softly -> {
                    softly.assertThat(field.response()).isSameAs(loaded);
                    softly.assertThat(field.project()).isSameAs(sut);
                }));
    }

    @Test
    void field_shouldBeEmpty_whenItDoesNotExist() throws IOException {
        when(github.projects().fields().getFieldForUser(LOGIN, NUMBER, ProjectFixtures.FIELD_ID))
                .thenReturn(Optional.empty());

        final Optional<ProjectField> found = sut.field(ProjectFixtures.FIELD_ID);

        assertThat(found).isEmpty();
    }

    @Test
    void addTextField_shouldSendTheMatchingDataType_whenCalled() throws IOException {
        final GitHubProjectField created = ProjectFixtures.field();
        when(github.projects().fields().addFieldForUser(eq(LOGIN), eq(NUMBER), any(GitHubAddProjectFieldBasic.class)))
                .thenReturn(created);
        final ArgumentCaptor<GitHubAddProjectFieldBasic> payload =
                ArgumentCaptor.forClass(GitHubAddProjectFieldBasic.class);

        final ProjectField result = sut.addTextField("Notes");

        verify(github.projects().fields()).addFieldForUser(eq(LOGIN), eq(NUMBER), payload.capture());
        assertSoftly(softly -> {
            softly.assertThat(result.response()).isSameAs(created);
            softly.assertThat(payload.getValue().name()).isEqualTo("Notes");
            softly.assertThat(payload.getValue().dataType()).isEqualTo(GitHubAddProjectFieldBasicDataType.TEXT);
        });
    }

    @Test
    void addNumberField_shouldSendTheMatchingDataType_whenCalled() throws IOException {
        final GitHubProjectField created = ProjectFixtures.field();
        when(github.projects().fields().addFieldForUser(eq(LOGIN), eq(NUMBER), any(GitHubAddProjectFieldBasic.class)))
                .thenReturn(created);
        final ArgumentCaptor<GitHubAddProjectFieldBasic> payload =
                ArgumentCaptor.forClass(GitHubAddProjectFieldBasic.class);

        final ProjectField result = sut.addNumberField("Points");

        verify(github.projects().fields()).addFieldForUser(eq(LOGIN), eq(NUMBER), payload.capture());
        assertSoftly(softly -> {
            softly.assertThat(result.response()).isSameAs(created);
            softly.assertThat(payload.getValue().name()).isEqualTo("Points");
            softly.assertThat(payload.getValue().dataType()).isEqualTo(GitHubAddProjectFieldBasicDataType.NUMBER);
        });
    }

    @Test
    void addDateField_shouldSendTheMatchingDataType_whenCalled() throws IOException {
        final GitHubProjectField created = ProjectFixtures.field();
        when(github.projects().fields().addFieldForUser(eq(LOGIN), eq(NUMBER), any(GitHubAddProjectFieldBasic.class)))
                .thenReturn(created);
        final ArgumentCaptor<GitHubAddProjectFieldBasic> payload =
                ArgumentCaptor.forClass(GitHubAddProjectFieldBasic.class);

        final ProjectField result = sut.addDateField("Due");

        verify(github.projects().fields()).addFieldForUser(eq(LOGIN), eq(NUMBER), payload.capture());
        assertSoftly(softly -> {
            softly.assertThat(result.response()).isSameAs(created);
            softly.assertThat(payload.getValue().name()).isEqualTo("Due");
            softly.assertThat(payload.getValue().dataType()).isEqualTo(GitHubAddProjectFieldBasicDataType.DATE);
        });
    }

    @Test
    void addTextField_shouldThrowIllegalArgumentException_whenNameIsBlank() {
        final Throwable thrown = catchThrowable(() -> sut.addTextField(" "));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("name");
    }

    @Test
    void addSingleSelectField_shouldSendTheOptions_whenCalled() throws IOException {
        final GitHubProjectField created = ProjectFixtures.field();
        when(github.projects()
                        .fields()
                        .addFieldForUser(eq(LOGIN), eq(NUMBER), any(GitHubAddProjectFieldSingleSelect.class)))
                .thenReturn(created);
        final ArgumentCaptor<GitHubAddProjectFieldSingleSelect> payload =
                ArgumentCaptor.forClass(GitHubAddProjectFieldSingleSelect.class);

        final ProjectField result = sut.addSingleSelectField("Status", List.of("Todo", "Done"));

        verify(github.projects().fields()).addFieldForUser(eq(LOGIN), eq(NUMBER), payload.capture());
        assertSoftly(softly -> {
            softly.assertThat(result.response()).isSameAs(created);
            softly.assertThat(payload.getValue().name()).isEqualTo("Status");
            softly.assertThat(payload.getValue().singleSelectOptions())
                    .extracting(GitHubProjectFieldSingleSelectOption::name)
                    .containsExactly("Todo", "Done");
        });
    }

    @Test
    void addSingleSelectField_shouldThrowNullPointerException_whenOptionsAreNull() {
        final Throwable thrown = catchThrowable(() -> sut.addSingleSelectField("Status", null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("options");
    }

    @Test
    void createView_shouldSendNameAndLayout_whenCalled() throws IOException {
        final GitHubProjectView created = ProjectFixtures.view();
        when(github.projects().views().createViewForUser(eq(LOGIN), eq(NUMBER), any()))
                .thenReturn(created);
        final ArgumentCaptor<GitHubCreateProjectViewPayload> payload =
                ArgumentCaptor.forClass(GitHubCreateProjectViewPayload.class);

        final ProjectView result = sut.createView("Board", GitHubProjectViewLayout.BOARD);

        verify(github.projects().views()).createViewForUser(eq(LOGIN), eq(NUMBER), payload.capture());
        assertSoftly(softly -> {
            softly.assertThat(result.response()).isSameAs(created);
            softly.assertThat(payload.getValue().name()).isEqualTo("Board");
            softly.assertThat(payload.getValue().layout()).isEqualTo(GitHubProjectViewLayout.BOARD);
            softly.assertThat(payload.getValue().filter()).isNull();
        });
    }

    @Test
    void createView_shouldThrowIllegalArgumentException_whenNameIsBlank() {
        final Throwable thrown = catchThrowable(() -> sut.createView(" ", GitHubProjectViewLayout.BOARD));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("name");
    }

    @Test
    void createView_shouldThrowNullPointerException_whenLayoutIsNull() {
        final Throwable thrown = catchThrowable(() -> sut.createView("Board", null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("layout");
    }

    @Test
    void addSingleSelectField_shouldThrowIllegalArgumentException_whenOptionsAreEmpty() {
        final List<String> options = List.of();

        final Throwable thrown = catchThrowable(() -> sut.addSingleSelectField("Status", options));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("options");
    }

    @Test
    void addSingleSelectField_shouldThrowIllegalArgumentException_whenAnOptionIsBlank() {
        final List<String> options = List.of("Todo", " ");

        final Throwable thrown = catchThrowable(() -> sut.addSingleSelectField("Status", options));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("options");
    }
}
