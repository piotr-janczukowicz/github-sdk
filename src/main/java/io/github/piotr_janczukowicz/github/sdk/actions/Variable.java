package io.github.piotr_janczukowicz.github.sdk.actions;

import static io.github.piotr_janczukowicz.github.sdk.internal.Resources.requirePresent;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.actions.GitHubUpdateRepoVariablePayloadBuilder;
import io.github.piotr_janczukowicz.github.api.common.GitHubActionsVariable;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import io.github.piotr_janczukowicz.github.sdk.internal.Internals;
import java.io.IOException;
import java.time.Instant;

/**
 * An Actions variable of a {@link Repository}, as GitHub returned it. The object is immutable, and {@link #response()}
 * gives the complete response.
 */
public final class Variable {

    private final Repository repository;
    private final GitHubActionsVariable response;

    /**
     * Wraps a response. Applications normally get this object from the object that owns it; call the constructor only
     * to wrap a response that was loaded some other way.
     *
     * @param repository the repository the object belongs to
     * @param response the response record the object is built from
     * @throws NullPointerException if an argument is {@code null}
     */
    public Variable(final Repository repository, final GitHubActionsVariable response) {
        this.repository = requireNonNull(repository, "repository");
        this.response = requireNonNull(response, "response");
    }

    /**
     * Returns the repository the variable belongs to.
     *
     * @return the repository
     */
    public Repository repository() {
        return repository;
    }

    /**
     * Returns the name of the variable.
     *
     * @return the name
     */
    public String name() {
        return response.name();
    }

    /**
     * Returns the value of the variable.
     *
     * @return the value
     */
    public String value() {
        return response.value();
    }

    /**
     * Loads the variable again ({@code GET /repos/{owner}/{repo}/actions/variables/{name}}). This object is not
     * changed.
     *
     * @return the variable as GitHub holds it now
     * @throws IllegalStateException if the variable is gone
     * @throws IOException if the transport fails
     */
    public Variable refresh() throws IOException {
        return requirePresent(
                github().actions()
                        .variables()
                        .getRepoVariable(repository.owner(), repository.name(), name())
                        .map(reloaded -> new Variable(repository, reloaded)),
                "Variable " + name());
    }

    /**
     * Changes the value ({@code PATCH /repos/{owner}/{repo}/actions/variables/{name}}). This object is not changed.
     *
     * @param value the new value
     * @return the variable as GitHub holds it afterwards
     * @throws NullPointerException if {@code value} is {@code null}
     * @throws IllegalStateException if the variable is gone
     * @throws IOException if the transport fails
     */
    public Variable update(final String value) throws IOException {
        github().actions()
                .variables()
                .updateRepoVariable(
                        repository.owner(),
                        repository.name(),
                        name(),
                        GitHubUpdateRepoVariablePayloadBuilder.builder()
                                .name(name())
                                .value(requireNonNull(value, "value"))
                                .build());
        return refresh();
    }

    /**
     * Deletes the variable ({@code DELETE /repos/{owner}/{repo}/actions/variables/{name}}).
     *
     * @throws IOException if the transport fails
     */
    public void delete() throws IOException {
        github().actions().variables().deleteRepoVariable(repository.owner(), repository.name(), name());
    }

    /**
     * Returns the time the variable was created.
     *
     * @return the creation time
     */
    public Instant createdAt() {
        return response.createdAt();
    }

    /**
     * Returns the time the variable was last updated.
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
    public GitHubActionsVariable response() {
        return response;
    }

    private GitHub github() {
        return Internals.github(repository);
    }
}
