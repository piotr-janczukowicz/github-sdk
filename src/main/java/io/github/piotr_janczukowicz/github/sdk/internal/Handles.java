package io.github.piotr_janczukowicz.github.sdk.internal;

import io.github.piotr_janczukowicz.github.api.common.GitHubSimpleUser;
import io.github.piotr_janczukowicz.github.api.common.GitHubTeam;
import io.github.piotr_janczukowicz.github.api.teams.GitHubTeamMember;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.Organization;
import io.github.piotr_janczukowicz.github.sdk.Team;
import io.github.piotr_janczukowicz.github.sdk.User;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;

/**
 * Turns the user and team summaries of GitHub's responses into handles of the SDK. No request is made: a handle holds
 * what the summary names it by, and loads the rest when asked. A summary that lacks what a handle needs is left out.
 */
public final class Handles {

    private Handles() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Returns a handle of the user a summary names.
     *
     * @param sdk the SDK the handle calls through
     * @param summary the summary, or {@code null} when GitHub sent none
     * @return the handle, or empty when the summary is {@code null} or has no login
     */
    public static Optional<User> user(final GitHubSdk sdk, final @Nullable GitHubSimpleUser summary) {
        return summary == null ? Optional.empty() : userHandle(sdk, summary.login());
    }

    /**
     * Returns handles of the users a list of summaries names, in order.
     *
     * @param sdk the SDK the handles call through
     * @param summaries the summaries, or {@code null} when GitHub sent none
     * @return an unmodifiable list without the summaries {@link #user(GitHubSdk, GitHubSimpleUser)} leaves out
     */
    public static List<User> users(final GitHubSdk sdk, final @Nullable List<GitHubSimpleUser> summaries) {
        return summaries == null ? List.of() : users(sdk, summaries.stream()).toList();
    }

    /**
     * Returns handles of the users a stream of summaries names, in order. The stream is lazy.
     *
     * @param sdk the SDK the handles call through
     * @param summaries the summaries
     * @return the handles, without the summaries {@link #user(GitHubSdk, GitHubSimpleUser)} leaves out
     */
    public static Stream<User> users(final GitHubSdk sdk, final Stream<GitHubSimpleUser> summaries) {
        return summaries.flatMap(summary -> user(sdk, summary).stream());
    }

    /**
     * Returns handles of the users a stream of team members names, in order. The stream is lazy.
     *
     * @param sdk the SDK the handles call through
     * @param members the team members
     * @return the handles, without the members that are {@code null} or have no login
     */
    public static Stream<User> members(final GitHubSdk sdk, final Stream<GitHubTeamMember> members) {
        return members.filter(Objects::nonNull).flatMap(member -> userHandle(sdk, member.login()).stream());
    }

    /**
     * Returns handles of the teams of an organization a list of summaries names, in order.
     *
     * @param organization the organization the teams belong to
     * @param summaries the summaries, or {@code null} when GitHub sent none
     * @return an unmodifiable list without the summaries {@link #teams(Organization, Stream)} leaves out
     */
    public static List<Team> teams(final Organization organization, final @Nullable List<GitHubTeam> summaries) {
        return summaries == null
                ? List.of()
                : teams(organization, summaries.stream()).toList();
    }

    /**
     * Returns handles of the teams of an organization a stream of summaries names, in order. The stream is lazy.
     *
     * @param organization the organization the teams belong to
     * @param summaries the summaries
     * @return the handles, without the summaries that are {@code null} or have no slug
     */
    public static Stream<Team> teams(final Organization organization, final Stream<GitHubTeam> summaries) {
        return summaries
                .filter(summary -> summary != null && isPresent(summary.slug()))
                .map(summary -> Internals.teamHandle(organization, summary.slug()));
    }

    private static Optional<User> userHandle(final GitHubSdk sdk, final @Nullable String login) {
        return Optional.ofNullable(login).filter(Handles::isPresent).map(present -> Internals.userHandle(sdk, present));
    }

    private static boolean isPresent(final @Nullable String identity) {
        return identity != null && !identity.isBlank();
    }
}
