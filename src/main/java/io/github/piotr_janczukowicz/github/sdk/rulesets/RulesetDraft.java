package io.github.piotr_janczukowicz.github.sdk.rulesets;

import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNotBlank;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.common.GitHubRepositoryRule;
import io.github.piotr_janczukowicz.github.api.common.GitHubRepositoryRuleEnforcement;
import io.github.piotr_janczukowicz.github.api.common.GitHubRepositoryRulesetBypassActor;
import io.github.piotr_janczukowicz.github.api.common.GitHubRepositoryRulesetBypassActorType;
import io.github.piotr_janczukowicz.github.api.common.GitHubRepositoryRulesetBypassMode;
import io.github.piotr_janczukowicz.github.api.common.GitHubRepositoryRulesetConditions;
import io.github.piotr_janczukowicz.github.api.common.GitHubRepositoryRulesetConditionsRefName;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubCreateRepoRulesetPayload;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubCreateRepoRulesetPayloadBuilder;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubRepositoryRulesetPayloadTarget;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import io.github.piotr_janczukowicz.github.sdk.internal.Internals;
import io.github.piotr_janczukowicz.json.OptionalNull;
import io.github.piotr_janczukowicz.util.ValidationUtils;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * Collects a new ruleset for a {@link Repository} and creates it in one request. Nothing is sent until {@link #send()}.
 * A branch or tag ruleset needs at least one {@link #includeRefs(String...)} pattern, otherwise {@link #send()} fails
 * before sending anything.
 */
public final class RulesetDraft {

    static {
        Internals.registerRulesetDraftFactory(RulesetDraft::new);
    }

    private static final String PATTERNS = "patterns";

    private final Repository repository;
    private final String name;
    private final GitHubRepositoryRulesetPayloadTarget target;
    private final GitHubRepositoryRuleEnforcement enforcement;
    private final List<String> includedRefs = new ArrayList<>();
    private final List<String> excludedRefs = new ArrayList<>();
    private final List<GitHubRepositoryRule> rules = new ArrayList<>();
    private final List<GitHubRepositoryRulesetBypassActor> bypassActors = new ArrayList<>();

    /**
     * Starts a new ruleset. Applications normally get it from {@code Repository.newRuleset(...)}. Nothing is sent until
     * {@link #send()}.
     *
     * @param repository the repository the object belongs to
     * @param name the name
     * @param target the target
     * @param enforcement the enforcement
     * @throws NullPointerException if an argument is {@code null}
     * @throws IllegalArgumentException if a text argument is blank
     */
    RulesetDraft(
            final Repository repository,
            final String name,
            final GitHubRepositoryRulesetPayloadTarget target,
            final GitHubRepositoryRuleEnforcement enforcement) {
        this.repository = requireNonNull(repository, "repository");
        this.name = requireNotBlank(name, "name");
        this.target = requireNonNull(target, "target");
        this.enforcement = requireNonNull(enforcement, "enforcement");
    }

    /**
     * Applies the ruleset to the refs that match these patterns. A pattern is a {@code fnmatch} pattern such as
     * {@code refs/heads/release/*}, or {@code ~DEFAULT_BRANCH} for the default branch, or {@code ~ALL} for every ref.
     *
     * @param patterns the patterns to include
     * @return this draft
     * @throws NullPointerException if {@code patterns} or a pattern is {@code null}
     * @throws IllegalArgumentException if a pattern is blank
     */
    public RulesetDraft includeRefs(final String... patterns) {
        includedRefs.addAll(
                ValidationUtils.requireNotBlankElements(Arrays.asList(requireNonNull(patterns, PATTERNS)), PATTERNS));
        return this;
    }

    /**
     * Leaves out the refs that match these patterns, which takes precedence over {@link #includeRefs(String...)}.
     *
     * @param patterns the patterns to exclude
     * @return this draft
     * @throws NullPointerException if {@code patterns} or a pattern is {@code null}
     * @throws IllegalArgumentException if a pattern is blank
     */
    public RulesetDraft excludeRefs(final String... patterns) {
        excludedRefs.addAll(
                ValidationUtils.requireNotBlankElements(Arrays.asList(requireNonNull(patterns, PATTERNS)), PATTERNS));
        return this;
    }

    /**
     * Adds a rule. Build the common ones with {@link Rules}, or pass any client rule record.
     *
     * @param rule the rule
     * @return this draft
     * @throws NullPointerException if {@code rule} is {@code null}
     */
    public RulesetDraft rule(final GitHubRepositoryRule rule) {
        rules.add(requireNonNull(rule, "rule"));
        return this;
    }

    /**
     * Lets an actor bypass the ruleset.
     *
     * @param type the kind of actor
     * @param actorId the id of the actor: the app id, the team id, the user id, the repository role id (for example 5
     *     for admin) or 1 for the administrators of the organization
     * @param mode how the actor may bypass
     * @return this draft
     * @throws NullPointerException if {@code type} or {@code mode} is {@code null}
     * @throws IllegalArgumentException if {@code type} is {@link GitHubRepositoryRulesetBypassActorType#DEPLOY_KEY},
     *     which has no actor id; use {@link #bypassDeployKeys(GitHubRepositoryRulesetBypassMode)}
     */
    public RulesetDraft bypass(
            final GitHubRepositoryRulesetBypassActorType type,
            final long actorId,
            final GitHubRepositoryRulesetBypassMode mode) {
        if (requireNonNull(type, "type") == GitHubRepositoryRulesetBypassActorType.DEPLOY_KEY) {
            throw new IllegalArgumentException("A deploy key has no actor id; use bypassDeployKeys(mode)");
        }
        bypassActors.add(
                new GitHubRepositoryRulesetBypassActor(OptionalNull.of(actorId), type, requireNonNull(mode, "mode")));
        return this;
    }

    /**
     * Lets deploy keys bypass the ruleset; a deploy key has no actor id.
     *
     * @param mode how deploy keys may bypass
     * @return this draft
     * @throws NullPointerException if {@code mode} is {@code null}
     */
    public RulesetDraft bypassDeployKeys(final GitHubRepositoryRulesetBypassMode mode) {
        bypassActors.add(new GitHubRepositoryRulesetBypassActor(
                null, GitHubRepositoryRulesetBypassActorType.DEPLOY_KEY, requireNonNull(mode, "mode")));
        return this;
    }

    /**
     * Creates the ruleset ({@code POST /repos/{owner}/{repo}/rulesets}). This draft is not changed.
     *
     * @return the ruleset as GitHub holds it
     * @throws IllegalStateException if a branch or tag ruleset has no included ref pattern
     * @throws IOException if the transport fails
     */
    public Ruleset send() throws IOException {
        if (target != GitHubRepositoryRulesetPayloadTarget.PUSH && includedRefs.isEmpty()) {
            throw new IllegalStateException("A " + target + " ruleset needs at least one included ref pattern");
        }
        return new Ruleset(
                repository,
                github().repositories().rules().createRepoRuleset(repository.owner(), repository.name(), payload()));
    }

    private GitHubCreateRepoRulesetPayload payload() {
        return GitHubCreateRepoRulesetPayloadBuilder.builder()
                .name(name)
                .target(target)
                .enforcement(enforcement)
                .bypassActors(bypassActors.isEmpty() ? null : List.copyOf(bypassActors))
                .conditions(conditions())
                .rules(List.copyOf(rules))
                .build();
    }

    private @Nullable GitHubRepositoryRulesetConditions conditions() {
        if (includedRefs.isEmpty() && excludedRefs.isEmpty()) {
            return null;
        }
        return new GitHubRepositoryRulesetConditions(
                new GitHubRepositoryRulesetConditionsRefName(List.copyOf(includedRefs), List.copyOf(excludedRefs)));
    }

    private GitHub github() {
        return Internals.github(repository);
    }
}
