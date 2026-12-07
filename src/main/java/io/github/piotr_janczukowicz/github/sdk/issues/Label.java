package io.github.piotr_janczukowicz.github.sdk.issues;

import static io.github.piotr_janczukowicz.github.sdk.internal.Resources.requirePresent;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNotBlank;

import io.github.piotr_janczukowicz.github.api.common.GitHubLabel;
import io.github.piotr_janczukowicz.github.api.issues.GitHubUpdateLabelPayload;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import io.github.piotr_janczukowicz.github.sdk.internal.Internals;
import java.io.IOException;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/**
 * A label of a {@link Repository}. The object is immutable and is either loaded or a handle. A loaded label holds
 * GitHub's response, and {@link #response()} gives it complete for every field the accessors here do not cover. A
 * handle, such as a label of an issue, holds only the repository and the name: {@link #repository()}, {@link #name()},
 * {@link #delete()}, {@link #update()} and {@link #find()} work on it, and the other accessors and {@link #response()}
 * throw {@link IllegalStateException} until {@link #find()} loads the label.
 */
public final class Label {

    static {
        Internals.registerLabelFactory(
                (repository, name) -> new Label(repository, requireNotBlank(name, "name"), null));
    }

    private final Repository repository;
    private final String name;
    private final @Nullable GitHubLabel response;

    /**
     * Wraps a response. Applications normally get this object from the object that owns it; call the constructor only
     * to wrap a response that was loaded some other way.
     *
     * @param repository the repository the object belongs to
     * @param response the response record the object is built from
     * @throws NullPointerException if an argument is {@code null}
     */
    public Label(final Repository repository, final GitHubLabel response) {
        this(repository, requireNonNull(response, "response").name(), response);
    }

    private Label(final Repository repository, final String name, final @Nullable GitHubLabel response) {
        this.repository = requireNonNull(repository, "repository");
        this.name = name;
        this.response = response;
    }

    /**
     * Returns the repository the label belongs to.
     *
     * @return the repository
     */
    public Repository repository() {
        return repository;
    }

    /**
     * Returns the label name.
     *
     * @return the name
     */
    public String name() {
        return name;
    }

    /**
     * Loads the label ({@code GET /repos/{owner}/{repo}/labels/{name}}). This object is not changed.
     *
     * @return the loaded label, or empty when GitHub answers HTTP 404
     * @throws IOException if the transport fails
     */
    public Optional<Label> find() throws IOException {
        return repository.label(name);
    }

    /**
     * Returns the label color as a hexadecimal value without the leading {@code #}.
     *
     * @return the color
     * @throws IllegalStateException if this is a handle that was not loaded with {@link #find()}
     */
    public String color() {
        return loaded().color();
    }

    /**
     * Returns the label description.
     *
     * @return the description, or empty when the label has none
     * @throws IllegalStateException if this is a handle that was not loaded with {@link #find()}
     */
    public Optional<String> description() {
        return Optional.ofNullable(loaded().description());
    }

    /**
     * Tells whether the label is one of GitHub's default labels.
     *
     * @return {@code true} for a default label
     * @throws IllegalStateException if this is a handle that was not loaded with {@link #find()}
     */
    public boolean isDefault() {
        return loaded().isDefault();
    }

    /**
     * Deletes the label ({@code DELETE /repos/{owner}/{repo}/labels/{name}}). GitHub removes it from every issue.
     *
     * @throws IOException if the transport fails
     */
    public void delete() throws IOException {
        Internals.github(repository).issues().labels().deleteLabel(repository.owner(), repository.name(), name());
    }

    /**
     * Starts a change of several fields at once; nothing is sent until {@link LabelUpdate#send()}.
     *
     * @return a new update for this label
     */
    public LabelUpdate update() {
        return new LabelUpdate(this);
    }

    /**
     * Loads the label ({@code GET /repos/{owner}/{repo}/labels/{name}}), whether this object is loaded or a handle.
     * This object is not changed.
     *
     * @return the label as GitHub holds it now
     * @throws IllegalStateException if the label is gone
     * @throws IOException if the transport fails
     */
    public Label refresh() throws IOException {
        return requirePresent(find(), "Label " + name);
    }

    /**
     * Returns the complete response this object was built from.
     *
     * @return the response record
     * @throws IllegalStateException if this is a handle that was not loaded with {@link #find()}
     */
    public GitHubLabel response() {
        return loaded();
    }

    Label apply(final GitHubUpdateLabelPayload payload) throws IOException {
        return new Label(
                repository,
                Internals.github(repository)
                        .issues()
                        .labels()
                        .updateLabel(repository.owner(), repository.name(), name(), payload));
    }

    private GitHubLabel loaded() {
        if (response == null) {
            throw new IllegalStateException("Label " + name + " is not loaded; call find()");
        }
        return response;
    }
}
