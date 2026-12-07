package io.github.piotr_janczukowicz.github.sdk.deployments;

import static io.github.piotr_janczukowicz.github.sdk.internal.Resources.requirePresent;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.deployments.GitHubEnvironment;
import io.github.piotr_janczukowicz.github.api.deployments.GitHubEnvironmentProtectionRule;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import io.github.piotr_janczukowicz.github.sdk.internal.Internals;
import io.github.piotr_janczukowicz.util.ListUtils;
import java.io.IOException;
import java.time.Instant;
import java.util.List;

/**
 * A deployment environment of a {@link Repository}, as GitHub returned it. The object is immutable, and
 * {@link #response()} gives the complete response for every field the accessors here do not cover.
 */
public final class Environment {

    private final Repository repository;
    private final GitHubEnvironment response;

    /**
     * Wraps a response. Applications normally get this object from the object that owns it; call the constructor only
     * to wrap a response that was loaded some other way.
     *
     * @param repository the repository the object belongs to
     * @param response the response record the object is built from
     * @throws NullPointerException if an argument is {@code null}
     */
    public Environment(final Repository repository, final GitHubEnvironment response) {
        this.repository = requireNonNull(repository, "repository");
        this.response = requireNonNull(response, "response");
    }

    /**
     * Returns the repository the environment belongs to.
     *
     * @return the repository
     */
    public Repository repository() {
        return repository;
    }

    /**
     * Returns the name of the environment.
     *
     * @return the name
     */
    public String name() {
        return response.name();
    }

    /**
     * Returns the link to the environment on GitHub.
     *
     * @return the URL
     */
    public String htmlUrl() {
        return response.htmlUrl();
    }

    /**
     * Returns the protection rules of the environment as GitHub returns them.
     *
     * @return the rules, empty when GitHub reports none
     */
    public List<GitHubEnvironmentProtectionRule> protectionRules() {
        final List<GitHubEnvironmentProtectionRule> rules = response.protectionRules();
        return ListUtils.orEmpty(rules);
    }

    /**
     * Loads the environment again ({@code GET /repos/{owner}/{repo}/environments/{environment_name}}). This object is
     * not changed.
     *
     * @return the environment as GitHub holds it now
     * @throws IllegalStateException if the environment is gone
     * @throws IOException if the transport fails
     */
    public Environment refresh() throws IOException {
        return requirePresent(repository.environment(name()), "Environment " + name());
    }

    /**
     * Deletes the environment ({@code DELETE /repos/{owner}/{repo}/environments/{environment_name}}), together with its
     * secrets and variables.
     *
     * @throws IOException if the transport fails
     */
    public void delete() throws IOException {
        final GitHub github = Internals.github(repository);
        github.deployments().environments().deleteAnEnvironment(repository.owner(), repository.name(), name());
    }

    /**
     * Returns the time the environment was created.
     *
     * @return the creation time
     */
    public Instant createdAt() {
        return response.createdAt();
    }

    /**
     * Returns the time the environment was last updated.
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
    public GitHubEnvironment response() {
        return response;
    }
}
