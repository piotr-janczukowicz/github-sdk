package io.github.piotr_janczukowicz.github.sdk.advisories;

import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNotBlank;

import io.github.piotr_janczukowicz.github.api.securityadvisories.GitHubRepositoryAdvisoryCreditPayload;
import io.github.piotr_janczukowicz.github.api.securityadvisories.GitHubRepositoryAdvisorySeverity;
import io.github.piotr_janczukowicz.github.api.securityadvisories.GitHubRepositoryAdvisoryUpdateState;
import io.github.piotr_janczukowicz.github.api.securityadvisories.GitHubRepositoryAdvisoryVulnerabilityPayload;
import io.github.piotr_janczukowicz.github.api.securityadvisories.GitHubUpdateRepositoryAdvisoryPayloadBuilder;
import io.github.piotr_janczukowicz.github.sdk.internal.UpdateState;
import io.github.piotr_janczukowicz.json.OptionalNull;
import io.github.piotr_janczukowicz.util.ValidationUtils;
import java.io.IOException;
import java.util.Collection;
import java.util.List;

/**
 * Collects changes to an {@link Advisory} and sends them in one request. Only the fields that were set are sent, and
 * nothing is sent until {@link #send()}. A list replaces the whole list GitHub holds; an empty one clears it.
 */
public final class AdvisoryUpdate {

    private final Advisory advisory;
    private final GitHubUpdateRepositoryAdvisoryPayloadBuilder payload =
            GitHubUpdateRepositoryAdvisoryPayloadBuilder.builder();
    private final UpdateState state = new UpdateState();

    /**
     * Starts a change of one object. Nothing is sent until {@code send()}.
     *
     * @param advisory the advisory
     * @throws NullPointerException if {@code advisory} is {@code null}
     */
    AdvisoryUpdate(final Advisory advisory) {
        this.advisory = requireNonNull(advisory, "advisory");
    }

    /**
     * Sets the summary.
     *
     * @param summary the summary, at most 1024 characters
     * @return this update
     * @throws NullPointerException if {@code summary} is {@code null}
     * @throws IllegalArgumentException if {@code summary} is blank
     */
    public AdvisoryUpdate summary(final String summary) {
        payload.summary(requireNotBlank(summary, "summary"));
        return changed();
    }

    /**
     * Sets the description of what the advisory affects.
     *
     * @param description the description, at most 65535 characters
     * @return this update
     * @throws NullPointerException if {@code description} is {@code null}
     */
    public AdvisoryUpdate description(final String description) {
        payload.description(requireNonNull(description, "description"));
        return changed();
    }

    /**
     * Sets the CVE id.
     *
     * @param cveId the CVE id, for example {@code CVE-2026-0001}
     * @return this update
     * @throws NullPointerException if {@code cveId} is {@code null}
     * @throws IllegalArgumentException if {@code cveId} is blank
     */
    public AdvisoryUpdate cveId(final String cveId) {
        payload.cveId(OptionalNull.of(requireNotBlank(cveId, "cveId")));
        return changed();
    }

    /**
     * Removes the CVE id.
     *
     * @return this update
     */
    public AdvisoryUpdate clearCveId() {
        payload.cveId(OptionalNull.ofNull());
        return changed();
    }

    /**
     * Replaces the affected products.
     *
     * @param vulnerabilities the affected products, as the client defines them
     * @return this update
     * @throws NullPointerException if {@code vulnerabilities} is {@code null}
     * @throws IllegalArgumentException if an element is {@code null}
     */
    public AdvisoryUpdate vulnerabilities(
            final Collection<GitHubRepositoryAdvisoryVulnerabilityPayload> vulnerabilities) {
        payload.vulnerabilities(List.copyOf(ValidationUtils.requireNoNullElements(vulnerabilities, "vulnerabilities")));
        return changed();
    }

    /**
     * Replaces the Common Weakness Enumeration ids.
     *
     * @param cweIds the ids, for example {@code CWE-79}
     * @return this update
     * @throws NullPointerException if {@code cweIds} or an id is {@code null}
     * @throws IllegalArgumentException if an id is blank
     */
    public AdvisoryUpdate cweIds(final Collection<String> cweIds) {
        payload.cweIds(OptionalNull.of(ValidationUtils.requireNotBlankElements(cweIds, "cweIds")));
        return changed();
    }

    /**
     * Replaces the users credited for the advisory.
     *
     * @param credits the credits, as the client defines them
     * @return this update
     * @throws NullPointerException if {@code credits} is {@code null}
     * @throws IllegalArgumentException if an element is {@code null}
     */
    public AdvisoryUpdate credits(final Collection<GitHubRepositoryAdvisoryCreditPayload> credits) {
        payload.credits(OptionalNull.of(List.copyOf(ValidationUtils.requireNoNullElements(credits, "credits"))));
        return changed();
    }

    /**
     * Sets the severity. GitHub takes either a severity or a CVSS vector: of {@code severity} and
     * {@code cvssVectorString}, the last call wins.
     *
     * @param severity the severity
     * @return this update
     * @throws NullPointerException if {@code severity} is {@code null}
     */
    public AdvisoryUpdate severity(final GitHubRepositoryAdvisorySeverity severity) {
        payload.severity(OptionalNull.of(requireNonNull(severity, "severity"))).cvssVectorString(null);
        return changed();
    }

    /**
     * Sets the CVSS vector GitHub calculates the severity from. GitHub takes either a severity or a CVSS vector: of
     * {@code severity} and {@code cvssVectorString}, the last call wins.
     *
     * @param cvssVectorString the CVSS vector
     * @return this update
     * @throws NullPointerException if {@code cvssVectorString} is {@code null}
     * @throws IllegalArgumentException if {@code cvssVectorString} is blank
     */
    public AdvisoryUpdate cvssVectorString(final String cvssVectorString) {
        payload.cvssVectorString(OptionalNull.of(requireNotBlank(cvssVectorString, "cvssVectorString")))
                .severity(null);
        return changed();
    }

    /**
     * Sets the state, for example to publish or close the advisory.
     *
     * @param state the state
     * @return this update
     * @throws NullPointerException if {@code state} is {@code null}
     */
    public AdvisoryUpdate state(final GitHubRepositoryAdvisoryUpdateState state) {
        payload.state(requireNonNull(state, "state"));
        return changed();
    }

    /**
     * Replaces the users who have write access to the advisory.
     *
     * @param logins the user logins
     * @return this update
     * @throws NullPointerException if {@code logins} or a login is {@code null}
     * @throws IllegalArgumentException if a login is blank
     */
    public AdvisoryUpdate collaboratingUsers(final Collection<String> logins) {
        payload.collaboratingUsers(OptionalNull.of(ValidationUtils.requireNotBlankElements(logins, "logins")));
        return changed();
    }

    /**
     * Replaces the teams that have write access to the advisory.
     *
     * @param slugs the team slugs
     * @return this update
     * @throws NullPointerException if {@code slugs} or a slug is {@code null}
     * @throws IllegalArgumentException if a slug is blank
     */
    public AdvisoryUpdate collaboratingTeams(final Collection<String> slugs) {
        payload.collaboratingTeams(OptionalNull.of(ValidationUtils.requireNotBlankElements(slugs, "slugs")));
        return changed();
    }

    /**
     * Sends the changes ({@code PATCH /repos/{owner}/{repo}/security-advisories/{ghsa_id}}). The advisory this update
     * was made from is not changed.
     *
     * @return the advisory as GitHub returned it after the update
     * @throws IllegalStateException if nothing was set
     * @throws IllegalArgumentException if the summary is longer than 1024 or the description longer than 65535
     *     characters
     * @throws IOException if the transport fails
     */
    public Advisory send() throws IOException {
        state.requireChange();
        return advisory.apply(payload.build());
    }

    private AdvisoryUpdate changed() {
        state.mark();
        return this;
    }
}
