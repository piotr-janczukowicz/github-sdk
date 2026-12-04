package io.github.piotr_janczukowicz.github.sdk.actions;

import static io.github.piotr_janczukowicz.github.sdk.internal.Resources.requirePresent;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.actions.GitHubArtifact;
import io.github.piotr_janczukowicz.github.api.actions.GitHubDownloadArtifactArchiveFormat;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import io.github.piotr_janczukowicz.github.sdk.internal.Internals;
import java.io.IOException;
import java.net.URI;
import java.time.Instant;
import java.util.Optional;

/**
 * A build artifact of a workflow run, as GitHub returned it. The object is immutable, and {@link #response()} gives the
 * complete response for every field the accessors here do not cover.
 */
public final class Artifact {

    private final Repository repository;
    private final GitHubArtifact response;

    /**
     * Wraps a response. Applications normally get this object from the object that owns it; call the constructor only
     * to wrap a response that was loaded some other way.
     *
     * @param repository the repository the object belongs to
     * @param response the response record the object is built from
     * @throws NullPointerException if an argument is {@code null}
     */
    public Artifact(final Repository repository, final GitHubArtifact response) {
        this.repository = requireNonNull(repository, "repository");
        this.response = requireNonNull(response, "response");
    }

    /**
     * Returns the repository the artifact belongs to.
     *
     * @return the repository
     */
    public Repository repository() {
        return repository;
    }

    /**
     * Returns the artifact id.
     *
     * @return the id
     */
    public long id() {
        return response.id();
    }

    /**
     * Returns the name of the artifact.
     *
     * @return the name
     */
    public String name() {
        return response.name();
    }

    /**
     * Returns the size of the artifact archive.
     *
     * @return the size in bytes
     */
    public long sizeInBytes() {
        return response.sizeInBytes();
    }

    /**
     * Tells whether GitHub has already removed the artifact contents because its retention ended.
     *
     * @return {@code true} when the artifact has expired
     */
    public boolean isExpired() {
        return response.expired();
    }

    /**
     * Loads the artifact again ({@code GET /repos/{owner}/{repo}/actions/artifacts/{artifact_id}}). This object is not
     * changed.
     *
     * @return the artifact as GitHub holds it now
     * @throws IOException if the transport fails
     * @throws IllegalStateException if the artifact is gone
     */
    public Artifact refresh() throws IOException {
        return requirePresent(
                github().actions()
                        .artifacts()
                        .getArtifact(repository.owner(), repository.name(), id())
                        .map(reloaded -> new Artifact(repository, reloaded)),
                "Artifact " + id());
    }

    /**
     * Asks for the link to the artifact as a zip archive ({@code GET
     * /repos/{owner}/{repo}/actions/artifacts/{artifact_id}/zip}). The link is short-lived and carries a signed token
     * that grants access without authentication, so treat it as a secret: do not log it or put it in a message, and
     * fetch it without the Authorization header of the client. This method downloads nothing.
     *
     * @return the link GitHub redirects to
     * @throws IOException if the transport fails
     */
    public URI requestDownloadUrl() throws IOException {
        return github().actions()
                .artifacts()
                .downloadArtifact(repository.owner(), repository.name(), id(), GitHubDownloadArtifactArchiveFormat.ZIP);
    }

    /**
     * Deletes the artifact ({@code DELETE /repos/{owner}/{repo}/actions/artifacts/{artifact_id}}).
     *
     * @throws IOException if the transport fails
     */
    public void delete() throws IOException {
        github().actions().artifacts().deleteArtifact(repository.owner(), repository.name(), id());
    }

    /**
     * Returns the time the artifact was created.
     *
     * @return the creation time, or empty when GitHub gives none
     */
    public Optional<Instant> createdAt() {
        return Optional.ofNullable(response.createdAt());
    }

    /**
     * Returns the time the artifact was last updated.
     *
     * @return the time of the last update, or empty when GitHub gives none
     */
    public Optional<Instant> updatedAt() {
        return Optional.ofNullable(response.updatedAt());
    }

    /**
     * Returns the complete response this object was built from.
     *
     * @return the response record
     */
    public GitHubArtifact response() {
        return response;
    }

    private GitHub github() {
        return Internals.github(repository);
    }
}
