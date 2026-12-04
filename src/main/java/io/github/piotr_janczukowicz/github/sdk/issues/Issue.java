package io.github.piotr_janczukowicz.github.sdk.issues;

import static io.github.piotr_janczukowicz.github.sdk.internal.Resources.requirePresent;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonEmpty;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNotBlank;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNotBlankElements;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.common.GitHubIssue;
import io.github.piotr_janczukowicz.github.api.common.GitHubIssueLabel;
import io.github.piotr_janczukowicz.github.api.common.GitHubIssueState;
import io.github.piotr_janczukowicz.github.api.common.GitHubSimpleUser;
import io.github.piotr_janczukowicz.github.api.issues.GitHubAddAssigneesAssignee;
import io.github.piotr_janczukowicz.github.api.issues.GitHubAddAssigneesPayload;
import io.github.piotr_janczukowicz.github.api.issues.GitHubAddBlockedByDependencyPayload;
import io.github.piotr_janczukowicz.github.api.issues.GitHubAddLabelsLabel;
import io.github.piotr_janczukowicz.github.api.issues.GitHubAddLabelsPayload;
import io.github.piotr_janczukowicz.github.api.issues.GitHubAddSubIssuePayloadBuilder;
import io.github.piotr_janczukowicz.github.api.issues.GitHubCreateCommentPayload;
import io.github.piotr_janczukowicz.github.api.issues.GitHubIssueEventForIssue;
import io.github.piotr_janczukowicz.github.api.issues.GitHubRemoveAssigneesPayload;
import io.github.piotr_janczukowicz.github.api.issues.GitHubRemoveSubIssuePayload;
import io.github.piotr_janczukowicz.github.api.issues.GitHubReprioritizeSubIssuePayload;
import io.github.piotr_janczukowicz.github.api.issues.GitHubReprioritizeSubIssuePayloadBuilder;
import io.github.piotr_janczukowicz.github.api.issues.GitHubSetLabelsLabel;
import io.github.piotr_janczukowicz.github.api.issues.GitHubSetLabelsPayload;
import io.github.piotr_janczukowicz.github.api.issues.GitHubTimelineEvent;
import io.github.piotr_janczukowicz.github.api.issues.GitHubUpdateIssuePayload;
import io.github.piotr_janczukowicz.github.api.issues.GitHubUpdateIssuePayloadBuilder;
import io.github.piotr_janczukowicz.github.api.reactions.GitHubCreateReactionPayload;
import io.github.piotr_janczukowicz.github.api.reactions.GitHubReactionContent;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import io.github.piotr_janczukowicz.github.sdk.internal.Internals;
import io.github.piotr_janczukowicz.github.sdk.internal.RepositoryUrls;
import io.github.piotr_janczukowicz.github.sdk.reactions.Reaction;
import java.io.IOException;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * An issue of a {@link Repository}, as GitHub returned it. The object is immutable: it keeps the data of the moment it
 * was loaded, and {@link #response()} gives the complete response for every field the accessors here do not cover.
 */
public final class Issue {

    private final Repository repository;
    private final GitHubIssue response;

    /**
     * Wraps a response. Applications normally get this object from the object that owns it; call the constructor only
     * to wrap a response that was loaded some other way.
     *
     * @param repository the repository the object belongs to
     * @param response the response record the object is built from
     * @throws NullPointerException if an argument is {@code null}
     */
    public Issue(final Repository repository, final GitHubIssue response) {
        this.repository = requireNonNull(repository, "repository");
        this.response = requireNonNull(response, "response");
    }

    /**
     * Returns the repository the issue belongs to.
     *
     * @return the repository
     */
    public Repository repository() {
        return repository;
    }

    /**
     * Returns the issue number within its repository.
     *
     * @return the number
     */
    public int number() {
        return response.number();
    }

    /**
     * Returns the issue title.
     *
     * @return the title
     */
    public String title() {
        return response.title();
    }

    /**
     * Returns the issue state as the client decoded it. The client maps a state it does not know to its own
     * {@code UNRECOGNIZED} constant.
     *
     * @return the state
     */
    public GitHubIssueState state() {
        return response.state();
    }

    /**
     * Returns the labels of the issue as GitHub returned them.
     *
     * @return the labels, empty when there are none
     */
    public List<GitHubIssueLabel> labels() {
        return response.labels();
    }

    /**
     * Returns the milestone the issue belongs to.
     *
     * @return the milestone, or empty when the issue has none
     */
    public Optional<Milestone> milestone() {
        return Optional.ofNullable(response.milestone()).map(milestone -> new Milestone(repository, milestone));
    }

    /**
     * Returns the users the issue is assigned to.
     *
     * @return the assignees, empty when there are none
     */
    public List<GitHubSimpleUser> assignees() {
        return Optional.ofNullable(response.assignees()).orElse(List.of());
    }

    /**
     * Adds labels ({@code POST /repos/{owner}/{repo}/issues/{issue_number}/labels}) and loads the issue again. This
     * object is not changed.
     *
     * @param names the label names
     * @return the issue as GitHub holds it after the change
     * @throws IllegalArgumentException if no name is given or a name is blank
     * @throws NullPointerException if a name is {@code null}
     * @throws IOException if the transport fails
     * @throws IllegalStateException if the issue is gone after the change
     */
    public Issue addLabels(final String... names) throws IOException {
        final List<GitHubAddLabelsLabel> labels =
                requireNonEmpty(requireNotBlankElements(names, "names"), "names").stream()
                        .map(GitHubAddLabelsLabel::of)
                        .toList();
        github().issues()
                .labels()
                .addLabels(repository.owner(), repository.name(), number(), new GitHubAddLabelsPayload(labels));
        return refresh();
    }

    /**
     * Replaces the labels ({@code PUT /repos/{owner}/{repo}/issues/{issue_number}/labels}) and loads the issue again.
     * This object is not changed.
     *
     * @param names the label names; an empty list removes all labels
     * @return the issue as GitHub holds it after the change
     * @throws NullPointerException if {@code names} or a name is {@code null}
     * @throws IllegalArgumentException if a name is blank
     * @throws IOException if the transport fails
     * @throws IllegalStateException if the issue is gone after the change
     */
    public Issue replaceLabels(final Collection<String> names) throws IOException {
        final List<GitHubSetLabelsLabel> labels = requireNotBlankElements(names, "names").stream()
                .map(GitHubSetLabelsLabel::of)
                .toList();
        github().issues()
                .labels()
                .setLabels(repository.owner(), repository.name(), number(), new GitHubSetLabelsPayload(labels));
        return refresh();
    }

    /**
     * Removes a label ({@code DELETE /repos/{owner}/{repo}/issues/{issue_number}/labels/{name}}) and loads the issue
     * again. This object is not changed.
     *
     * @param name the label name
     * @return the issue as GitHub holds it after the change
     * @throws IllegalArgumentException if {@code name} is blank
     * @throws NullPointerException if {@code name} is {@code null}
     * @throws IOException if the transport fails
     * @throws IllegalStateException if the issue is gone after the change
     */
    public Issue removeLabel(final String name) throws IOException {
        github().issues()
                .labels()
                .removeLabel(repository.owner(), repository.name(), number(), requireNotBlank(name, "name"));
        return refresh();
    }

    /**
     * Assigns users ({@code POST /repos/{owner}/{repo}/issues/{issue_number}/assignees}). This object is not changed.
     *
     * @param logins the user logins
     * @return the issue as GitHub returned it after the change
     * @throws IllegalArgumentException if no login is given or a login is blank
     * @throws NullPointerException if a login is {@code null}
     * @throws IOException if the transport fails
     */
    public Issue assign(final String... logins) throws IOException {
        final List<GitHubAddAssigneesAssignee> assignees = requireLogins(logins).stream()
                .map(GitHubAddAssigneesAssignee::of)
                .toList();
        return new Issue(
                repository,
                github().issues()
                        .assignees()
                        .addAssignees(
                                repository.owner(),
                                repository.name(),
                                number(),
                                new GitHubAddAssigneesPayload(assignees)));
    }

    /**
     * Removes assigned users ({@code DELETE /repos/{owner}/{repo}/issues/{issue_number}/assignees}). This object is not
     * changed.
     *
     * @param logins the user logins
     * @return the issue as GitHub returned it after the change
     * @throws IllegalArgumentException if no login is given or a login is blank
     * @throws NullPointerException if a login is {@code null}
     * @throws IOException if the transport fails
     */
    public Issue unassign(final String... logins) throws IOException {
        final List<String> removed = requireLogins(logins);
        return new Issue(
                repository,
                github().issues()
                        .assignees()
                        .removeAssignees(
                                repository.owner(),
                                repository.name(),
                                number(),
                                new GitHubRemoveAssigneesPayload(removed)));
    }

    /**
     * Locks the conversation ({@code PUT /repos/{owner}/{repo}/issues/{issue_number}/lock}) and loads the issue again.
     * This object is not changed.
     *
     * @return the issue as GitHub holds it after the change
     * @throws IOException if the transport fails
     * @throws IllegalStateException if the issue is gone after the change
     */
    public Issue lock() throws IOException {
        github().issues().issue().lock(repository.owner(), repository.name(), number());
        return refresh();
    }

    /**
     * Unlocks the conversation ({@code DELETE /repos/{owner}/{repo}/issues/{issue_number}/lock}) and loads the issue
     * again. This object is not changed.
     *
     * @return the issue as GitHub holds it after the change
     * @throws IOException if the transport fails
     * @throws IllegalStateException if the issue is gone after the change
     */
    public Issue unlock() throws IOException {
        github().issues().issue().unlock(repository.owner(), repository.name(), number());
        return refresh();
    }

    /**
     * Returns the user who opened the issue.
     *
     * @return the author, or empty when GitHub does not return one
     */
    public Optional<GitHubSimpleUser> author() {
        return Optional.ofNullable(response.user());
    }

    /**
     * Closes the issue ({@code PATCH /repos/{owner}/{repo}/issues/{issue_number}}) and loads it again. This object is
     * not changed.
     *
     * @return the closed issue
     * @throws IOException if the transport fails
     * @throws IllegalStateException if the issue is gone after the update
     */
    public Issue close() throws IOException {
        return changeState(GitHubIssueState.CLOSED);
    }

    /**
     * Reopens the issue ({@code PATCH /repos/{owner}/{repo}/issues/{issue_number}}) and loads it again. This object is
     * not changed.
     *
     * @return the reopened issue
     * @throws IOException if the transport fails
     * @throws IllegalStateException if the issue is gone after the update
     */
    public Issue reopen() throws IOException {
        return changeState(GitHubIssueState.OPEN);
    }

    /**
     * Adds a comment ({@code POST /repos/{owner}/{repo}/issues/{issue_number}/comments}).
     *
     * @param body the comment text in Markdown
     * @return the new comment as GitHub returned it
     * @throws NullPointerException if {@code body} is {@code null}
     * @throws IllegalArgumentException if {@code body} is blank
     * @throws IOException if the transport fails
     */
    public IssueComment comment(final String body) throws IOException {
        final GitHubCreateCommentPayload payload = new GitHubCreateCommentPayload(requireNotBlank(body, "body"));
        return new IssueComment(
                this,
                github().issues().comments().createComment(repository.owner(), repository.name(), number(), payload));
    }

    /**
     * Lists the comments of the issue ({@code GET /repos/{owner}/{repo}/issues/{issue_number}/comments}). Pages are
     * fetched only as the stream is consumed, so {@code Stream.limit} on the result stops further requests. Transport
     * failures surface as {@link java.io.UncheckedIOException}.
     *
     * @return the comments, oldest first
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<IssueComment> comments() throws IOException {
        return github().issues().comments().listComments(repository.owner(), repository.name(), number()).stream()
                .map(comment -> new IssueComment(this, comment));
    }

    /**
     * Starts a change of several fields at once; nothing is sent until {@link IssueUpdate#send()}.
     *
     * @return a new update for this issue
     */
    public IssueUpdate update() {
        return new IssueUpdate(this);
    }

    /**
     * Loads the issue again ({@code GET /repos/{owner}/{repo}/issues/{issue_number}}). This object is not changed.
     *
     * @return the issue as GitHub holds it now
     * @throws IOException if the transport fails
     * @throws IllegalStateException if the issue is gone
     */
    public Issue refresh() throws IOException {
        return requirePresent(repository.issue(number()), "Issue " + number());
    }

    /**
     * Reacts to the issue ({@code POST /repos/{owner}/{repo}/issues/{issue_number}/reactions}). If the current user
     * already reacted with the same emoji, GitHub returns that reaction. This object is not changed.
     *
     * @param content the emoji
     * @return the reaction
     * @throws NullPointerException if {@code content} is {@code null}
     * @throws IOException if the transport fails
     */
    public Reaction react(final GitHubReactionContent content) throws IOException {
        final GitHubCreateReactionPayload payload = new GitHubCreateReactionPayload(requireNonNull(content, "content"));
        return new Reaction(
                this, github().reactions().createForIssue(repository.owner(), repository.name(), number(), payload));
    }

    /**
     * Lists the reactions to the issue ({@code GET /repos/{owner}/{repo}/issues/{issue_number}/reactions}). Pages are
     * fetched only as the stream is consumed; transport failures during iteration are
     * {@link java.io.UncheckedIOException}.
     *
     * @return the reactions
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<Reaction> reactions() throws IOException {
        return github().reactions().listForIssue(repository.owner(), repository.name(), number()).stream()
                .map(reaction -> new Reaction(this, reaction));
    }

    /**
     * Lists the events of the issue, such as labeled, assigned or closed ({@code GET
     * /repos/{owner}/{repo}/issues/{issue_number}/events}). The client's records are passed through. Pages are fetched
     * only as the stream is consumed; transport failures during iteration are {@link java.io.UncheckedIOException}.
     *
     * @return the events, oldest first
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<GitHubIssueEventForIssue> events() throws IOException {
        return github().issues().events().listEvents(repository.owner(), repository.name(), number()).stream();
    }

    /**
     * Lists the timeline of the issue: its events plus comments, commits and cross-references ({@code GET
     * /repos/{owner}/{repo}/issues/{issue_number}/timeline}). The client's records are passed through. Pages are
     * fetched only as the stream is consumed; transport failures during iteration are
     * {@link java.io.UncheckedIOException}.
     *
     * @return the timeline entries, oldest first
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<GitHubTimelineEvent> timeline() throws IOException {
        return github()
                .issues()
                .timeline()
                .listEventsForTimeline(repository.owner(), repository.name(), number())
                .stream();
    }

    /**
     * Loads the parent of this sub-issue ({@code GET /repos/{owner}/{repo}/issues/{issue_number}/parent}). Available on
     * GitHub.com and GitHub Enterprise Cloud only.
     *
     * @return the parent, bound to its own repository, or empty when the issue has none
     * @throws UnsupportedOperationException if the client is limited to another flavor of GitHub
     * @throws IOException if the transport fails
     */
    public Optional<Issue> parent() throws IOException {
        return github().issues()
                .subIssues()
                .getParent(repository.owner(), repository.name(), number())
                .map(this::bound);
    }

    /**
     * Lists the sub-issues ({@code GET /repos/{owner}/{repo}/issues/{issue_number}/sub_issues}), each bound to its own
     * repository. Pages are fetched only as the stream is consumed; transport failures during iteration are
     * {@link java.io.UncheckedIOException}. Available on GitHub.com and GitHub Enterprise Cloud only.
     *
     * @return the sub-issues
     * @throws UnsupportedOperationException if the client is limited to another flavor of GitHub
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<Issue> subIssues() throws IOException {
        return github().issues().subIssues().listSubIssues(repository.owner(), repository.name(), number()).stream()
                .map(this::bound);
    }

    /**
     * Makes an issue a sub-issue of this one ({@code POST /repos/{owner}/{repo}/issues/{issue_number}/sub_issues}).
     * GitHub refuses an issue that already has another parent; see {@link #addSubIssue(Issue, boolean)}. This object is
     * not changed. Available on GitHub.com and GitHub Enterprise Cloud only.
     *
     * @param child the issue to add, which may be in another repository
     * @return this issue as GitHub holds it afterwards
     * @throws NullPointerException if {@code child} is {@code null}
     * @throws UnsupportedOperationException if the client is limited to another flavor of GitHub
     * @throws IOException if the transport fails
     */
    public Issue addSubIssue(final Issue child) throws IOException {
        return addSubIssue(child, false);
    }

    /**
     * Makes an issue a sub-issue of this one and, with {@code isParentReplaced}, takes it from its current parent
     * ({@code POST /repos/{owner}/{repo}/issues/{issue_number}/sub_issues}). This object is not changed. Available on
     * GitHub.com and GitHub Enterprise Cloud only.
     *
     * @param child the issue to add, which may be in another repository
     * @param isParentReplaced {@code true} to move the issue when it already has a parent
     * @return this issue as GitHub holds it afterwards
     * @throws NullPointerException if {@code child} is {@code null}
     * @throws UnsupportedOperationException if the client is limited to another flavor of GitHub
     * @throws IOException if the transport fails
     */
    public Issue addSubIssue(final Issue child, final boolean isParentReplaced) throws IOException {
        return withResponse(github().issues()
                .subIssues()
                .addSubIssue(
                        repository.owner(),
                        repository.name(),
                        number(),
                        GitHubAddSubIssuePayloadBuilder.builder()
                                .subIssueId(idOf(child))
                                .replaceParent(isParentReplaced)
                                .build()));
    }

    /**
     * Takes a sub-issue away from this issue ({@code DELETE /repos/{owner}/{repo}/issues/{issue_number}/sub_issue}).
     * The sub-issue itself stays. This object is not changed. Available on GitHub.com and GitHub Enterprise Cloud only.
     *
     * @param child the sub-issue to remove
     * @return this issue as GitHub holds it afterwards
     * @throws NullPointerException if {@code child} is {@code null}
     * @throws UnsupportedOperationException if the client is limited to another flavor of GitHub
     * @throws IOException if the transport fails
     */
    public Issue removeSubIssue(final Issue child) throws IOException {
        return withResponse(github().issues()
                .subIssues()
                .removeSubIssue(
                        repository.owner(), repository.name(), number(), new GitHubRemoveSubIssuePayload(idOf(child))));
    }

    /**
     * Moves a sub-issue after another sub-issue of this issue ({@code PATCH
     * /repos/{owner}/{repo}/issues/{issue_number}/sub_issues/priority}). This object is not changed. Available on
     * GitHub.com and GitHub Enterprise Cloud only.
     *
     * @param child the sub-issue to move
     * @param other the sub-issue it goes after
     * @return this issue as GitHub holds it afterwards
     * @throws NullPointerException if an argument is {@code null}
     * @throws UnsupportedOperationException if the client is limited to another flavor of GitHub
     * @throws IOException if the transport fails
     */
    public Issue moveSubIssueAfter(final Issue child, final Issue other) throws IOException {
        return reprioritize(GitHubReprioritizeSubIssuePayloadBuilder.builder()
                .subIssueId(idOf(child))
                .afterId(idOf(other))
                .build());
    }

    /**
     * Moves a sub-issue before another sub-issue of this issue ({@code PATCH
     * /repos/{owner}/{repo}/issues/{issue_number}/sub_issues/priority}). This object is not changed. Available on
     * GitHub.com and GitHub Enterprise Cloud only.
     *
     * @param child the sub-issue to move
     * @param other the sub-issue it goes before
     * @return this issue as GitHub holds it afterwards
     * @throws NullPointerException if an argument is {@code null}
     * @throws UnsupportedOperationException if the client is limited to another flavor of GitHub
     * @throws IOException if the transport fails
     */
    public Issue moveSubIssueBefore(final Issue child, final Issue other) throws IOException {
        return reprioritize(GitHubReprioritizeSubIssuePayloadBuilder.builder()
                .subIssueId(idOf(child))
                .beforeId(idOf(other))
                .build());
    }

    /**
     * Lists the issues that block this one ({@code GET
     * /repos/{owner}/{repo}/issues/{issue_number}/dependencies/blocked_by}), each bound to its own repository. Pages
     * are fetched only as the stream is consumed; transport failures during iteration are
     * {@link java.io.UncheckedIOException}. Available on GitHub.com and GitHub Enterprise Cloud only.
     *
     * @return the blocking issues
     * @throws UnsupportedOperationException if the client is limited to another flavor of GitHub
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<Issue> blockedBy() throws IOException {
        return github()
                .issues()
                .issueDependencies()
                .listDependenciesBlockedBy(repository.owner(), repository.name(), number())
                .stream()
                .map(this::bound);
    }

    /**
     * Lists the issues that this one blocks ({@code GET
     * /repos/{owner}/{repo}/issues/{issue_number}/dependencies/blocking}), each bound to its own repository. Pages are
     * fetched only as the stream is consumed; transport failures during iteration are
     * {@link java.io.UncheckedIOException}. Available on GitHub.com and GitHub Enterprise Cloud only.
     *
     * @return the blocked issues
     * @throws UnsupportedOperationException if the client is limited to another flavor of GitHub
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<Issue> blocking() throws IOException {
        return github()
                .issues()
                .issueDependencies()
                .listDependenciesBlocking(repository.owner(), repository.name(), number())
                .stream()
                .map(this::bound);
    }

    /**
     * Records that another issue blocks this one ({@code POST
     * /repos/{owner}/{repo}/issues/{issue_number}/dependencies/blocked_by}). This object is not changed. Available on
     * GitHub.com and GitHub Enterprise Cloud only.
     *
     * @param blocker the issue that blocks this one, which may be in another repository
     * @return this issue as GitHub holds it afterwards
     * @throws NullPointerException if {@code blocker} is {@code null}
     * @throws UnsupportedOperationException if the client is limited to another flavor of GitHub
     * @throws IOException if the transport fails
     */
    public Issue addBlockedBy(final Issue blocker) throws IOException {
        return withResponse(github().issues()
                .issueDependencies()
                .addBlockedByDependency(
                        repository.owner(),
                        repository.name(),
                        number(),
                        new GitHubAddBlockedByDependencyPayload(idOf(blocker))));
    }

    /**
     * Removes a blocking issue ({@code DELETE
     * /repos/{owner}/{repo}/issues/{issue_number}/dependencies/blocked_by/{issue_id}}). This object is not changed.
     * Available on GitHub.com and GitHub Enterprise Cloud only.
     *
     * @param blocker the issue that no longer blocks this one
     * @return this issue as GitHub holds it afterwards
     * @throws NullPointerException if {@code blocker} is {@code null}
     * @throws UnsupportedOperationException if the client is limited to another flavor of GitHub
     * @throws IOException if the transport fails
     */
    public Issue removeBlockedBy(final Issue blocker) throws IOException {
        return withResponse(github().issues()
                .issueDependencies()
                .removeDependencyBlockedBy(repository.owner(), repository.name(), number(), idOf(blocker)));
    }

    /**
     * Returns the body.
     *
     * @return the body, or empty when the issue has none
     */
    public Optional<String> body() {
        return Optional.ofNullable(response.body());
    }

    /**
     * Returns the time the issue was created.
     *
     * @return the creation time
     */
    public Instant createdAt() {
        return response.createdAt();
    }

    /**
     * Returns the time the issue was last updated.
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
    public GitHubIssue response() {
        return response;
    }

    Issue apply(final GitHubUpdateIssuePayload payload) throws IOException {
        github().issues().issue().update(repository.owner(), repository.name(), number(), payload);
        return refresh();
    }

    private static long idOf(final Issue issue) {
        return requireNonNull(issue, "issue").response().id();
    }

    private Issue bound(final GitHubIssue related) {
        return new Issue(repositoryOf(related), related);
    }

    private Repository repositoryOf(final GitHubIssue related) {
        final RepositoryUrls.Coordinates coordinates = RepositoryUrls.parse(related.repositoryUrl());
        final boolean isSameRepository = coordinates.owner().equals(repository.owner())
                && coordinates.name().equals(repository.name());
        return isSameRepository
                ? repository
                : Internals.sdk(repository).repository(coordinates.owner(), coordinates.name());
    }

    private Issue withResponse(final GitHubIssue updated) {
        return new Issue(repository, updated);
    }

    private Issue reprioritize(final GitHubReprioritizeSubIssuePayload payload) throws IOException {
        return withResponse(github().issues()
                .subIssues()
                .reprioritizeSubIssue(repository.owner(), repository.name(), number(), payload));
    }

    private Issue changeState(final GitHubIssueState state) throws IOException {
        return apply(GitHubUpdateIssuePayloadBuilder.builder().state(state).build());
    }

    private GitHub github() {
        return Internals.github(repository);
    }

    private static List<String> requireLogins(final String... logins) {
        return requireNonEmpty(requireNotBlankElements(logins, "logins"), "logins");
    }
}
