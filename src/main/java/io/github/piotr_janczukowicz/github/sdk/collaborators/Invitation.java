package io.github.piotr_janczukowicz.github.sdk.collaborators;

import static io.github.piotr_janczukowicz.github.sdk.internal.Resources.requirePresent;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.collaborators.GitHubRepositoryInvitation;
import io.github.piotr_janczukowicz.github.api.collaborators.GitHubRepositoryInvitationPermission;
import io.github.piotr_janczukowicz.github.api.collaborators.GitHubUpdateRepositoryInvitationPayload;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import io.github.piotr_janczukowicz.github.sdk.User;
import io.github.piotr_janczukowicz.github.sdk.internal.Handles;
import io.github.piotr_janczukowicz.github.sdk.internal.Internals;
import java.io.IOException;
import java.time.Instant;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * A pending invitation to collaborate on a {@link Repository}, as GitHub returned it. The object is immutable, and
 * {@link #response()} gives the complete response for every field the accessors here do not cover.
 */
public final class Invitation {

    private final Repository repository;
    private final GitHubRepositoryInvitation response;

    /**
     * Wraps a response. Applications normally get this object from the object that owns it; call the constructor only
     * to wrap a response that was loaded some other way.
     *
     * @param repository the repository the object belongs to
     * @param response the response record the object is built from
     * @throws NullPointerException if an argument is {@code null}
     */
    public Invitation(final Repository repository, final GitHubRepositoryInvitation response) {
        this.repository = requireNonNull(repository, "repository");
        this.response = requireNonNull(response, "response");
    }

    /**
     * Returns the repository the invitation is for.
     *
     * @return the repository
     */
    public Repository repository() {
        return repository;
    }

    /**
     * Returns the invitation id.
     *
     * @return the id
     */
    public long id() {
        return response.id();
    }

    /**
     * Returns the invited user.
     *
     * @return a handle of the invitee, or empty when GitHub does not return one
     */
    public Optional<User> invitee() {
        return Handles.user(Internals.sdk(repository), response.invitee());
    }

    /**
     * Returns the user who sent the invitation.
     *
     * @return a handle of the inviter, or empty when GitHub does not return one
     */
    public Optional<User> inviter() {
        return Handles.user(Internals.sdk(repository), response.inviter());
    }

    /**
     * Returns the access the invitation grants, as the client decoded it. The client maps a value it does not know to
     * its own {@code UNRECOGNIZED} constant.
     *
     * @return the permission
     */
    public GitHubRepositoryInvitationPermission permission() {
        return response.permissions();
    }

    /**
     * Tells whether the invitation has expired.
     *
     * @return {@code true} when GitHub reports it as expired
     */
    public boolean isExpired() {
        return Boolean.TRUE.equals(response.expired());
    }

    /**
     * Loads the invitation again, from the pending invitations of the repository ({@code GET
     * /repos/{owner}/{repo}/invitations}), because GitHub has no endpoint for one invitation. A transport failure after
     * the first page surfaces as {@link java.io.UncheckedIOException}. This object is not changed.
     *
     * @return the invitation as GitHub holds it now
     * @throws IllegalStateException if the invitation is no longer pending
     * @throws IOException if the transport fails
     */
    public Invitation refresh() throws IOException {
        try (Stream<Invitation> pending = repository.invitations()) {
            return requirePresent(pending.filter(listed -> listed.id() == id()).findFirst(), "Invitation " + id());
        }
    }

    /**
     * Changes the access the invitation grants ({@code PATCH /repos/{owner}/{repo}/invitations/{invitation_id}}). This
     * object is not changed.
     *
     * @param permission the new access level
     * @return the invitation as GitHub returned it after the change
     * @throws NullPointerException if {@code permission} is {@code null}
     * @throws IOException if the transport fails
     */
    public Invitation updatePermission(final GitHubRepositoryInvitationPermission permission) throws IOException {
        final GitHubUpdateRepositoryInvitationPayload payload =
                new GitHubUpdateRepositoryInvitationPayload(requireNonNull(permission, "permission"));
        final GitHub github = Internals.github(repository);
        return new Invitation(
                repository,
                github.collaborators()
                        .invitations()
                        .updateInvitation(repository.owner(), repository.name(), id(), payload));
    }

    /**
     * Withdraws the invitation ({@code DELETE /repos/{owner}/{repo}/invitations/{invitation_id}}).
     *
     * @throws IOException if the transport fails
     */
    public void cancel() throws IOException {
        final GitHub github = Internals.github(repository);
        github.collaborators().invitations().deleteInvitation(repository.owner(), repository.name(), id());
    }

    /**
     * Returns the time the invitation was created.
     *
     * @return the creation time
     */
    public Instant createdAt() {
        return response.createdAt();
    }

    /**
     * Returns the complete response this object was built from.
     *
     * @return the response record
     */
    public GitHubRepositoryInvitation response() {
        return response;
    }
}
