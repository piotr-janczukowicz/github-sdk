package io.github.piotr_janczukowicz.github.sdk.internal;

import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.common.GitHubRepositoryRuleEnforcement;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubRepositoryRulesetPayloadTarget;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.Organization;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import io.github.piotr_janczukowicz.github.sdk.Team;
import io.github.piotr_janczukowicz.github.sdk.User;
import io.github.piotr_janczukowicz.github.sdk.actions.WorkflowJob;
import io.github.piotr_janczukowicz.github.sdk.content.Commit;
import io.github.piotr_janczukowicz.github.sdk.gists.GistDraft;
import io.github.piotr_janczukowicz.github.sdk.git.CommitDraft;
import io.github.piotr_janczukowicz.github.sdk.issues.Label;
import io.github.piotr_janczukowicz.github.sdk.rulesets.RulesetDraft;
import java.lang.invoke.MethodHandles;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.jspecify.annotations.Nullable;

/**
 * Gives the object packages of the SDK access to the wrapped {@link GitHub} client, and to the SDK that made a
 * repository or an organization, and lets the SDK roots create the drafts, without exposing any of it in the public
 * API. This package is not exported by the module, so applications cannot name it. {@link GitHubSdk},
 * {@link Repository} and {@link Organization} each register their access when their class is initialized, which always
 * happens before an instance exists. The draft classes, {@link User}, {@link Team}, {@link Label}, {@link Commit} and
 * {@link WorkflowJob} register their factories the same way, and the method that uses a factory initializes its class
 * first, because no instance exists yet when the factory is needed. Only the first registration of each access or
 * factory counts, so code that registers later cannot redirect the objects. A handle to another repository of the same
 * SDK is made through {@code sdk(repository).repository(owner, name)}. The package is hidden only when the module runs
 * on the module path; on the classpath the accessors are public, so the encapsulation is a convention and not a
 * security boundary, and code in the same JVM is trusted.
 */
public final class Internals {

    private static final AtomicReference<@Nullable Function<Repository, GitHubSdk>> REPOSITORY_ACCESS =
            new AtomicReference<>();
    private static final AtomicReference<@Nullable Function<Organization, GitHubSdk>> ORGANIZATION_ACCESS =
            new AtomicReference<>();
    private static final AtomicReference<@Nullable Function<GitHubSdk, GitHub>> SDK_ACCESS = new AtomicReference<>();
    private static final AtomicReference<@Nullable Function<GitHubSdk, GistDraft>> GIST_DRAFTS =
            new AtomicReference<>();
    private static final AtomicReference<@Nullable CommitDraftFactory> COMMIT_DRAFTS = new AtomicReference<>();
    private static final AtomicReference<@Nullable RulesetDraftFactory> RULESET_DRAFTS = new AtomicReference<>();
    private static final AtomicReference<@Nullable BiFunction<GitHubSdk, String, User>> USERS = new AtomicReference<>();
    private static final AtomicReference<@Nullable BiFunction<Organization, String, Team>> TEAMS =
            new AtomicReference<>();
    private static final AtomicReference<@Nullable BiFunction<Repository, String, Label>> LABELS =
            new AtomicReference<>();
    private static final AtomicReference<@Nullable BiFunction<Repository, String, Commit>> COMMITS =
            new AtomicReference<>();
    private static final AtomicReference<@Nullable JobFactory> JOBS = new AtomicReference<>();

    private Internals() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Registers how to reach the SDK of a repository. Called by {@link Repository} when it is initialized. Only the
     * first registration counts, so code that calls this later cannot redirect the objects to another SDK.
     *
     * @param access the function that returns the SDK a repository was made by
     */
    public static void registerRepositoryAccess(final Function<Repository, GitHubSdk> access) {
        REPOSITORY_ACCESS.compareAndSet(null, access);
    }

    /**
     * Registers how to reach the SDK of an organization. Called by {@link Organization} when it is initialized. Only
     * the first registration counts, so code that calls this later cannot redirect the objects to another SDK.
     *
     * @param access the function that returns the SDK an organization was made by
     */
    public static void registerOrganizationAccess(final Function<Organization, GitHubSdk> access) {
        ORGANIZATION_ACCESS.compareAndSet(null, access);
    }

    /**
     * Registers how to reach the client of an SDK. Called by {@link GitHubSdk} when it is initialized. Only the first
     * registration counts, so code that calls this later cannot redirect the objects to another client.
     *
     * @param access the function that returns the client of an SDK
     */
    public static void registerSdkAccess(final Function<GitHubSdk, GitHub> access) {
        SDK_ACCESS.compareAndSet(null, access);
    }

    /**
     * Returns the SDK a repository was made by, for example to make a handle to the repository of a related issue with
     * {@code sdk(repository).repository(owner, name)}. No request is made.
     *
     * @param repository the repository
     * @return the SDK of the repository
     * @throws NullPointerException if the repository access was never registered
     */
    public static GitHubSdk sdk(final Repository repository) {
        return requireNonNull(REPOSITORY_ACCESS.get(), "repositoryAccess").apply(repository);
    }

    /**
     * Returns the SDK an organization was made by. No request is made.
     *
     * @param organization the organization
     * @return the SDK of the organization
     * @throws NullPointerException if the organization access was never registered
     */
    public static GitHubSdk sdk(final Organization organization) {
        return requireNonNull(ORGANIZATION_ACCESS.get(), "organizationAccess").apply(organization);
    }

    /**
     * Returns the client behind an SDK.
     *
     * @param sdk the SDK
     * @return the wrapped client
     * @throws NullPointerException if the SDK access was never registered
     */
    public static GitHub github(final GitHubSdk sdk) {
        return requireNonNull(SDK_ACCESS.get(), "sdkAccess").apply(sdk);
    }

    /**
     * Returns the client behind a repository: the client of its SDK.
     *
     * @param repository the repository
     * @return the wrapped client
     * @throws NullPointerException if the repository or SDK access was never registered
     */
    public static GitHub github(final Repository repository) {
        return github(sdk(repository));
    }

    /**
     * Returns the client behind an organization: the client of its SDK.
     *
     * @param organization the organization
     * @return the wrapped client
     * @throws NullPointerException if the organization or SDK access was never registered
     */
    public static GitHub github(final Organization organization) {
        return github(sdk(organization));
    }

    /**
     * Registers how to create a gist draft. Called by {@link GistDraft} when it is initialized. Only the first
     * registration counts.
     *
     * @param factory the function that returns a draft bound to an SDK
     */
    public static void registerGistDraftFactory(final Function<GitHubSdk, GistDraft> factory) {
        GIST_DRAFTS.compareAndSet(null, factory);
    }

    /**
     * Registers how to create a commit draft. Called by {@link CommitDraft} when it is initialized. Only the first
     * registration counts.
     *
     * @param factory the factory of commit drafts
     */
    public static void registerCommitDraftFactory(final CommitDraftFactory factory) {
        COMMIT_DRAFTS.compareAndSet(null, factory);
    }

    /**
     * Registers how to create a ruleset draft. Called by {@link RulesetDraft} when it is initialized. Only the first
     * registration counts.
     *
     * @param factory the factory of ruleset drafts
     */
    public static void registerRulesetDraftFactory(final RulesetDraftFactory factory) {
        RULESET_DRAFTS.compareAndSet(null, factory);
    }

    /**
     * Registers how to create a user handle. Called by {@link User} when it is initialized. Only the first registration
     * counts.
     *
     * @param factory the function that returns a handle of the user with a login, bound to an SDK
     */
    public static void registerUserFactory(final BiFunction<GitHubSdk, String, User> factory) {
        USERS.compareAndSet(null, factory);
    }

    /**
     * Creates a handle of a user: it holds the login only, and loads nothing until one of its methods asks GitHub. No
     * request is made.
     *
     * @param sdk the SDK that makes the calls
     * @param login the login of the user
     * @return the handle
     * @throws NullPointerException if an argument is {@code null}
     * @throws IllegalArgumentException if {@code login} is blank
     */
    public static User userHandle(final GitHubSdk sdk, final String login) {
        initialize(User.class);
        return requireNonNull(USERS.get(), "userFactory").apply(sdk, login);
    }

    /**
     * Registers how to create a team handle. Called by {@link Team} when it is initialized. Only the first registration
     * counts.
     *
     * @param factory the function that returns a handle of the team with a slug in an organization
     */
    public static void registerTeamFactory(final BiFunction<Organization, String, Team> factory) {
        TEAMS.compareAndSet(null, factory);
    }

    /**
     * Creates a handle of a team: it holds the organization and the slug only, and loads nothing until one of its
     * methods asks GitHub. No request is made.
     *
     * @param organization the organization the team belongs to
     * @param slug the slug of the team
     * @return the handle
     * @throws NullPointerException if an argument is {@code null}
     * @throws IllegalArgumentException if {@code slug} is blank
     */
    public static Team teamHandle(final Organization organization, final String slug) {
        initialize(Team.class);
        return requireNonNull(TEAMS.get(), "teamFactory").apply(organization, slug);
    }

    /**
     * Registers how to create a label handle. Called by {@link Label} when it is initialized. Only the first
     * registration counts.
     *
     * @param factory the function that returns a handle of the label with a name in a repository
     */
    public static void registerLabelFactory(final BiFunction<Repository, String, Label> factory) {
        LABELS.compareAndSet(null, factory);
    }

    /**
     * Creates a handle of a label: it holds the repository and the name only, and loads nothing until one of its
     * methods asks GitHub. No request is made.
     *
     * @param repository the repository the label belongs to
     * @param name the name of the label
     * @return the handle
     * @throws NullPointerException if an argument is {@code null}
     * @throws IllegalArgumentException if {@code name} is blank
     */
    public static Label labelHandle(final Repository repository, final String name) {
        initialize(Label.class);
        return requireNonNull(LABELS.get(), "labelFactory").apply(repository, name);
    }

    /**
     * Registers how to create a commit handle. Called by {@link Commit} when it is initialized. Only the first
     * registration counts.
     *
     * @param factory the function that returns a handle of the commit with a SHA in a repository
     */
    public static void registerCommitFactory(final BiFunction<Repository, String, Commit> factory) {
        COMMITS.compareAndSet(null, factory);
    }

    /**
     * Creates a handle of a commit: it holds the repository and the SHA only, and loads nothing until one of its
     * methods asks GitHub. No request is made.
     *
     * @param repository the repository the commit belongs to
     * @param sha the SHA of the commit
     * @return the handle
     * @throws NullPointerException if an argument is {@code null}
     * @throws IllegalArgumentException if {@code sha} is blank
     */
    public static Commit commitHandle(final Repository repository, final String sha) {
        initialize(Commit.class);
        return requireNonNull(COMMITS.get(), "commitFactory").apply(repository, sha);
    }

    /**
     * Registers how to create a workflow job handle. Called by {@link WorkflowJob} when it is initialized. Only the
     * first registration counts.
     *
     * @param factory the factory of workflow job handles
     */
    public static void registerJobFactory(final JobFactory factory) {
        JOBS.compareAndSet(null, factory);
    }

    /**
     * Creates a handle of a workflow job: it holds the repository and the id only, and loads nothing until one of its
     * methods asks GitHub. No request is made.
     *
     * @param repository the repository the job belongs to
     * @param id the id of the job
     * @return the handle
     * @throws NullPointerException if {@code repository} is {@code null}
     */
    public static WorkflowJob jobHandle(final Repository repository, final long id) {
        initialize(WorkflowJob.class);
        return requireNonNull(JOBS.get(), "jobFactory").create(repository, id);
    }

    /**
     * Creates a gist draft bound to an SDK. No request is made.
     *
     * @param sdk the SDK that makes the calls
     * @return the draft
     * @throws NullPointerException if {@code sdk} is {@code null}
     */
    public static GistDraft newGistDraft(final GitHubSdk sdk) {
        initialize(GistDraft.class);
        return requireNonNull(GIST_DRAFTS.get(), "gistDraftFactory").apply(sdk);
    }

    /**
     * Creates a commit draft for a branch of a repository. No request is made.
     *
     * @param repository the repository to commit to
     * @param branch the branch to commit to
     * @param message the commit message
     * @return the draft
     * @throws NullPointerException if an argument is {@code null}
     * @throws IllegalArgumentException if {@code branch} or {@code message} is blank
     */
    public static CommitDraft newCommitDraft(final Repository repository, final String branch, final String message) {
        initialize(CommitDraft.class);
        return requireNonNull(COMMIT_DRAFTS.get(), "commitDraftFactory").create(repository, branch, message);
    }

    /**
     * Creates a ruleset draft for a repository. No request is made.
     *
     * @param repository the repository the ruleset belongs to
     * @param name the name of the ruleset
     * @param target the target of the ruleset
     * @param enforcement the enforcement of the ruleset
     * @return the draft
     * @throws NullPointerException if an argument is {@code null}
     * @throws IllegalArgumentException if {@code name} is blank
     */
    public static RulesetDraft newRulesetDraft(
            final Repository repository,
            final String name,
            final GitHubRepositoryRulesetPayloadTarget target,
            final GitHubRepositoryRuleEnforcement enforcement) {
        initialize(RulesetDraft.class);
        return requireNonNull(RULESET_DRAFTS.get(), "rulesetDraftFactory")
                .create(repository, name, target, enforcement);
    }

    static void initialize(final Class<?> type) {
        try {
            MethodHandles.lookup().ensureInitialized(type);
        } catch (final IllegalAccessException e) {
            throw new IllegalStateException("Cannot initialize " + type.getName(), e);
        }
    }

    /** Creates a {@link CommitDraft}. */
    @FunctionalInterface
    public interface CommitDraftFactory {

        /**
         * Creates a commit draft.
         *
         * @param repository the repository the draft commits to
         * @param branch the branch to commit to
         * @param message the commit message
         * @return the draft
         */
        CommitDraft create(Repository repository, String branch, String message);
    }

    /** Creates a handle of a {@link WorkflowJob}. */
    @FunctionalInterface
    public interface JobFactory {

        /**
         * Creates a workflow job handle.
         *
         * @param repository the repository the job belongs to
         * @param id the id of the job
         * @return the handle
         */
        WorkflowJob create(Repository repository, long id);
    }

    /** Creates a {@link RulesetDraft}. */
    @FunctionalInterface
    public interface RulesetDraftFactory {

        /**
         * Creates a ruleset draft.
         *
         * @param repository the repository the ruleset belongs to
         * @param name the name of the ruleset
         * @param target the target of the ruleset
         * @param enforcement the enforcement of the ruleset
         * @return the draft
         */
        RulesetDraft create(
                Repository repository,
                String name,
                GitHubRepositoryRulesetPayloadTarget target,
                GitHubRepositoryRuleEnforcement enforcement);
    }
}
