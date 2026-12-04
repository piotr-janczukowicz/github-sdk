package io.github.piotr_janczukowicz.github.sdk;

import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNotBlank;

import io.github.piotr_janczukowicz.github.api.teams.GitHubTeamNotificationSetting;
import io.github.piotr_janczukowicz.github.api.teams.GitHubTeamPrivacy;
import io.github.piotr_janczukowicz.github.api.teams.GitHubUpdateTeamPayloadBuilder;
import io.github.piotr_janczukowicz.github.sdk.internal.UpdateState;
import io.github.piotr_janczukowicz.json.OptionalNull;
import java.io.IOException;

/**
 * Collects changes to a {@link Team} and sends them in one request. Only the fields that were set are sent, and nothing
 * is sent until {@link #send()}. The default repository permission is not offered, because GitHub is closing it down.
 */
public final class TeamUpdate {

    private final Team team;
    private final GitHubUpdateTeamPayloadBuilder payload = GitHubUpdateTeamPayloadBuilder.builder();
    private final UpdateState state = new UpdateState();

    /**
     * Starts a change of one object. Nothing is sent until {@code send()}.
     *
     * @param team the team
     * @throws NullPointerException if {@code team} is {@code null}
     */
    TeamUpdate(final Team team) {
        this.team = requireNonNull(team, "team");
    }

    /**
     * Sets the name.
     *
     * @param name the name
     * @return this update
     * @throws NullPointerException if {@code name} is {@code null}
     * @throws IllegalArgumentException if {@code name} is blank
     */
    public TeamUpdate name(final String name) {
        payload.name(requireNotBlank(name, "name"));
        return changed();
    }

    /**
     * Sets the description.
     *
     * @param description the description
     * @return this update
     * @throws NullPointerException if {@code description} is {@code null}
     */
    public TeamUpdate description(final String description) {
        payload.description(requireNonNull(description, "description"));
        return changed();
    }

    /**
     * Sets who can see the team. A nested team and its parents cannot be secret.
     *
     * @param privacy the privacy level
     * @return this update
     * @throws NullPointerException if {@code privacy} is {@code null}
     */
    public TeamUpdate privacy(final GitHubTeamPrivacy privacy) {
        payload.privacy(requireNonNull(privacy, "privacy"));
        return changed();
    }

    /**
     * Sets whether members are notified when the team is mentioned.
     *
     * @param notificationSetting the notification setting
     * @return this update
     * @throws NullPointerException if {@code notificationSetting} is {@code null}
     */
    public TeamUpdate notificationSetting(final GitHubTeamNotificationSetting notificationSetting) {
        payload.notificationSetting(requireNonNull(notificationSetting, "notificationSetting"));
        return changed();
    }

    /**
     * Sets the parent team by its id. Of {@code parentTeamId}, {@code parentTeamSlug} and {@code clearParentTeam}, the
     * last call wins.
     *
     * @param parentTeamId the id of the parent team
     * @return this update
     */
    public TeamUpdate parentTeamId(final long parentTeamId) {
        payload.parentTeamId(OptionalNull.of(parentTeamId)).parentTeamSlug(null);
        return changed();
    }

    /**
     * Sets the parent team by its slug. Of {@code parentTeamId}, {@code parentTeamSlug} and {@code clearParentTeam},
     * the last call wins.
     *
     * @param parentTeamSlug the slug of the parent team
     * @return this update
     * @throws NullPointerException if {@code parentTeamSlug} is {@code null}
     * @throws IllegalArgumentException if {@code parentTeamSlug} is blank
     */
    public TeamUpdate parentTeamSlug(final String parentTeamSlug) {
        payload.parentTeamId(null).parentTeamSlug(OptionalNull.of(requireNotBlank(parentTeamSlug, "parentTeamSlug")));
        return changed();
    }

    /**
     * Removes the parent team, so the team is no longer nested. Of {@code parentTeamId}, {@code parentTeamSlug} and
     * {@code clearParentTeam}, the last call wins.
     *
     * @return this update
     */
    public TeamUpdate clearParentTeam() {
        payload.parentTeamId(OptionalNull.ofNull()).parentTeamSlug(null);
        return changed();
    }

    /**
     * Sends the changes ({@code PATCH /orgs/{org}/teams/{team_slug}}). The team this update was made from is not
     * changed.
     *
     * @return the team as GitHub returned it after the update
     * @throws IllegalStateException if nothing was set
     * @throws IOException if the transport fails
     */
    public Team send() throws IOException {
        state.requireChange();
        return team.apply(payload.build());
    }

    private TeamUpdate changed() {
        state.mark();
        return this;
    }
}
