package io.github.piotr_janczukowicz.github.sdk.projects;

import static io.github.piotr_janczukowicz.github.sdk.internal.Resources.requirePresent;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonEmpty;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNotBlank;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNotBlankElements;

import io.github.piotr_janczukowicz.github.api.projects.GitHubAddProjectFieldBasic;
import io.github.piotr_janczukowicz.github.api.projects.GitHubAddProjectFieldBasicDataType;
import io.github.piotr_janczukowicz.github.api.projects.GitHubAddProjectFieldSingleSelect;
import io.github.piotr_janczukowicz.github.api.projects.GitHubAddProjectFieldSingleSelectDataType;
import io.github.piotr_janczukowicz.github.api.projects.GitHubAddProjectItemPayload;
import io.github.piotr_janczukowicz.github.api.projects.GitHubAddProjectItemPayloadBuilder;
import io.github.piotr_janczukowicz.github.api.projects.GitHubCreateDraftItemPayloadBuilder;
import io.github.piotr_janczukowicz.github.api.projects.GitHubCreateProjectViewPayloadBuilder;
import io.github.piotr_janczukowicz.github.api.projects.GitHubListProjectItemsFilter;
import io.github.piotr_janczukowicz.github.api.projects.GitHubProject;
import io.github.piotr_janczukowicz.github.api.projects.GitHubProjectFieldSingleSelectColor;
import io.github.piotr_janczukowicz.github.api.projects.GitHubProjectFieldSingleSelectOption;
import io.github.piotr_janczukowicz.github.api.projects.GitHubProjectItemContentType;
import io.github.piotr_janczukowicz.github.api.projects.GitHubProjectState;
import io.github.piotr_janczukowicz.github.api.projects.GitHubProjectViewLayout;
import io.github.piotr_janczukowicz.github.sdk.issues.Issue;
import io.github.piotr_janczukowicz.github.sdk.pulls.PullRequest;
import java.io.IOException;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;

/**
 * A project (Projects v2) of an organization or user. The object is immutable, and {@link #response()} gives the
 * complete response for every field the accessors here do not cover. The REST API cannot create, change or delete a
 * project, so there are no such methods; items, fields and views can be managed.
 */
public final class Project {

    private final Projects projects;
    private final ProjectGateway gateway;
    private final GitHubProject response;

    /**
     * Wraps a response. Applications normally get this object from {@link Projects}; call the constructor only to wrap
     * a response that was loaded some other way.
     *
     * @param projects the projects handle the project belongs to
     * @param response the response record the object is built from
     * @throws NullPointerException if an argument is {@code null}
     */
    public Project(final Projects projects, final GitHubProject response) {
        this.projects = requireNonNull(projects, "projects");
        this.gateway = projects.gateway();
        this.response = requireNonNull(response, "response");
    }

    /**
     * Returns the projects handle this project was listed from.
     *
     * @return the projects handle
     */
    public Projects projects() {
        return projects;
    }

    /**
     * Returns the project number, which is the key in the URLs and in every call.
     *
     * @return the number
     */
    public long number() {
        return response.number();
    }

    /**
     * Returns the node id, which GraphQL uses to address the project.
     *
     * @return the node id
     */
    public String nodeId() {
        return response.nodeId();
    }

    /**
     * Returns the login of the organization or user that owns the project.
     *
     * @return the owner login
     */
    public String ownerLogin() {
        return response.owner().login();
    }

    /**
     * Returns the project title.
     *
     * @return the title
     */
    public String title() {
        return response.title();
    }

    /**
     * Returns whether the project is open or closed.
     *
     * @return the state, or empty when the response has none
     */
    public Optional<GitHubProjectState> state() {
        return Optional.ofNullable(response.state());
    }

    /**
     * Tells whether everyone can see the project.
     *
     * @return {@code true} when public
     */
    public boolean isPublic() {
        return response.isPublic();
    }

    /**
     * Loads the project again ({@code GET /orgs/{org}/projectsV2/{project_number}} or the user variant). This object is
     * not changed.
     *
     * @return the project as GitHub holds it now
     * @throws IllegalStateException if the project is gone
     * @throws IOException if the transport fails
     */
    public Project refresh() throws IOException {
        return requirePresent(
                gateway.project(number()).map(loaded -> new Project(projects, loaded)), "Project " + number());
    }

    /**
     * Lists the items of the project ({@code GET /orgs/{org}/projectsV2/{project_number}/items} or the user variant).
     * The stream is lazy and can be used once.
     *
     * @return the items
     * @throws IOException if the transport fails
     */
    public Stream<ProjectItem> items() throws IOException {
        return itemsMatching(GitHubListProjectItemsFilter.empty());
    }

    /**
     * Lists the items that match a search query, in the syntax of the project filter bar, for example {@code is:issue
     * label:bug}. The stream is lazy and can be used once.
     *
     * @param query the query
     * @return the matching items
     * @throws NullPointerException if {@code query} is {@code null}
     * @throws IllegalArgumentException if {@code query} is blank
     * @throws IOException if the transport fails
     */
    public Stream<ProjectItem> items(final String query) throws IOException {
        return itemsMatching(new GitHubListProjectItemsFilter(requireNotBlank(query, "query"), null));
    }

    /**
     * Loads one item ({@code GET /orgs/{org}/projectsV2/{project_number}/items/{item_id}} or the user variant).
     *
     * @param id the item id
     * @return the item, or empty when GitHub answers HTTP 404
     * @throws IOException if the transport fails
     */
    public Optional<ProjectItem> item(final long id) throws IOException {
        return gateway.item(number(), id).map(loaded -> new ProjectItem(this, loaded));
    }

    /**
     * Adds an issue to the project ({@code POST /orgs/{org}/projectsV2/{project_number}/items} or the user variant).
     *
     * @param issue the issue
     * @return the new item as GitHub holds it
     * @throws NullPointerException if {@code issue} is {@code null}
     * @throws IllegalStateException if GitHub does not report the item it just added
     * @throws IOException if the transport fails
     */
    public ProjectItem addIssue(final Issue issue) throws IOException {
        requireNonNull(issue, "issue");
        return add(GitHubAddProjectItemPayloadBuilder.builder()
                .type(GitHubProjectItemContentType.ISSUE)
                .owner(issue.repository().owner())
                .repo(issue.repository().name())
                .number(issue.number())
                .build());
    }

    /**
     * Adds a pull request to the project.
     *
     * @param pullRequest the pull request
     * @return the new item as GitHub holds it
     * @throws NullPointerException if {@code pullRequest} is {@code null}
     * @throws IllegalStateException if GitHub does not report the item it just added
     * @throws IOException if the transport fails
     */
    public ProjectItem addPullRequest(final PullRequest pullRequest) throws IOException {
        requireNonNull(pullRequest, "pullRequest");
        return add(GitHubAddProjectItemPayloadBuilder.builder()
                .type(GitHubProjectItemContentType.PULL_REQUEST)
                .owner(pullRequest.repository().owner())
                .repo(pullRequest.repository().name())
                .number(pullRequest.number())
                .build());
    }

    /**
     * Adds a draft issue to the project ({@code POST /orgs/{org}/projectsV2/{project_number}/drafts}). For a user
     * project, GitHub accepts it only for the authenticated user.
     *
     * @param title the title of the draft
     * @param body the body of the draft, or {@code null} for none
     * @return the new item as GitHub holds it
     * @throws NullPointerException if {@code title} is {@code null}
     * @throws IllegalArgumentException if {@code title} is blank
     * @throws IllegalStateException if GitHub does not report the item it just added
     * @throws IOException if the transport fails
     */
    public ProjectItem addDraft(final String title, final @Nullable String body) throws IOException {
        final long id = gateway.addDraft(
                        response,
                        GitHubCreateDraftItemPayloadBuilder.builder()
                                .title(requireNotBlank(title, "title"))
                                .body(body)
                                .build())
                .id();
        return loadItem(id);
    }

    /**
     * Lists the fields of the project ({@code GET /orgs/{org}/projectsV2/{project_number}/fields} or the user variant).
     * The stream is lazy and can be used once.
     *
     * @return the fields
     * @throws IOException if the transport fails
     */
    public Stream<ProjectField> fields() throws IOException {
        return gateway.fields(number()).map(listed -> new ProjectField(this, listed));
    }

    /**
     * Loads one field.
     *
     * @param id the field id
     * @return the field, or empty when GitHub answers HTTP 404
     * @throws IOException if the transport fails
     */
    public Optional<ProjectField> field(final long id) throws IOException {
        return gateway.field(number(), id).map(loaded -> new ProjectField(this, loaded));
    }

    /**
     * Adds a text field.
     *
     * @param name the field name
     * @return the new field
     * @throws NullPointerException if {@code name} is {@code null}
     * @throws IllegalArgumentException if {@code name} is blank
     * @throws IOException if the transport fails
     */
    public ProjectField addTextField(final String name) throws IOException {
        return addBasicField(name, GitHubAddProjectFieldBasicDataType.TEXT);
    }

    /**
     * Adds a number field.
     *
     * @param name the field name
     * @return the new field
     * @throws NullPointerException if {@code name} is {@code null}
     * @throws IllegalArgumentException if {@code name} is blank
     * @throws IOException if the transport fails
     */
    public ProjectField addNumberField(final String name) throws IOException {
        return addBasicField(name, GitHubAddProjectFieldBasicDataType.NUMBER);
    }

    /**
     * Adds a date field.
     *
     * @param name the field name
     * @return the new field
     * @throws NullPointerException if {@code name} is {@code null}
     * @throws IllegalArgumentException if {@code name} is blank
     * @throws IOException if the transport fails
     */
    public ProjectField addDateField(final String name) throws IOException {
        return addBasicField(name, GitHubAddProjectFieldBasicDataType.DATE);
    }

    /**
     * Adds a single select field whose options are gray and have no description; GitHub's UI can change that later.
     *
     * @param name the field name
     * @param options the option names, at least one
     * @return the new field
     * @throws NullPointerException if {@code name}, {@code options} or an option is {@code null}
     * @throws IllegalArgumentException if {@code name} or an option is blank, or {@code options} is empty
     * @throws IOException if the transport fails
     */
    public ProjectField addSingleSelectField(final String name, final Collection<String> options) throws IOException {
        final List<GitHubProjectFieldSingleSelectOption> choices =
                requireNonEmpty(requireNotBlankElements(options, "options"), "options").stream()
                        .map(option -> new GitHubProjectFieldSingleSelectOption(
                                option, GitHubProjectFieldSingleSelectColor.GRAY, ""))
                        .toList();
        return new ProjectField(
                this,
                gateway.addSingleSelectField(
                        number(),
                        new GitHubAddProjectFieldSingleSelect(
                                requireNotBlank(name, "name"),
                                GitHubAddProjectFieldSingleSelectDataType.SINGLE_SELECT,
                                choices)));
    }

    /**
     * Creates a view ({@code POST /orgs/{org}/projectsV2/{project_number}/views} or the user variant) with the default
     * filter, sorting and grouping.
     *
     * @param name the view name
     * @param layout the layout
     * @return the new view
     * @throws NullPointerException if {@code name} or {@code layout} is {@code null}
     * @throws IllegalArgumentException if {@code name} is blank
     * @throws IOException if the transport fails
     */
    public ProjectView createView(final String name, final GitHubProjectViewLayout layout) throws IOException {
        return new ProjectView(
                this,
                gateway.createView(
                        number(),
                        GitHubCreateProjectViewPayloadBuilder.builder()
                                .name(requireNotBlank(name, "name"))
                                .layout(requireNonNull(layout, "layout"))
                                .build()));
    }

    /**
     * Returns the time the project was created.
     *
     * @return the creation time
     */
    public Instant createdAt() {
        return response.createdAt();
    }

    /**
     * Returns the time the project was last updated.
     *
     * @return the time of the last update
     */
    public Instant updatedAt() {
        return response.updatedAt();
    }

    /**
     * Returns the complete response this object was built from.
     *
     * @return the response record
     */
    public GitHubProject response() {
        return response;
    }

    ProjectGateway gateway() {
        return gateway;
    }

    private Stream<ProjectItem> itemsMatching(final GitHubListProjectItemsFilter filter) throws IOException {
        return gateway.items(number(), filter).map(listed -> new ProjectItem(this, listed));
    }

    private ProjectItem add(final GitHubAddProjectItemPayload payload) throws IOException {
        return loadItem(gateway.addItem(number(), payload).id());
    }

    private ProjectItem loadItem(final long id) throws IOException {
        return item(id).orElseThrow(() -> new IllegalStateException("Item " + id + " was added but is not found"));
    }

    private ProjectField addBasicField(final String name, final GitHubAddProjectFieldBasicDataType type)
            throws IOException {
        return new ProjectField(
                this,
                gateway.addBasicField(number(), new GitHubAddProjectFieldBasic(requireNotBlank(name, "name"), type)));
    }
}
