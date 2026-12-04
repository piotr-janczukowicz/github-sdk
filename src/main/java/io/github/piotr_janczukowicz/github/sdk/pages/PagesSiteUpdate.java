package io.github.piotr_janczukowicz.github.sdk.pages;

import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNotBlank;

import io.github.piotr_janczukowicz.github.api.pages.GitHubPagesBuildType;
import io.github.piotr_janczukowicz.github.api.pages.GitHubPagesSourceBranchAndPath;
import io.github.piotr_janczukowicz.github.api.pages.GitHubPagesSourcePath;
import io.github.piotr_janczukowicz.github.api.pages.GitHubUpdatePagesSitePayloadBuilder;
import io.github.piotr_janczukowicz.github.sdk.internal.UpdateState;
import io.github.piotr_janczukowicz.json.OptionalNull;
import io.github.piotr_janczukowicz.util.ValidationUtils;
import java.io.IOException;

/**
 * Collects changes to a {@link PagesSite} and sends them in one request. Only the fields that were set are sent, and
 * nothing is sent until {@link #send()}.
 */
public final class PagesSiteUpdate {

    private final PagesSite site;
    private final GitHubUpdatePagesSitePayloadBuilder payload = GitHubUpdatePagesSitePayloadBuilder.builder();
    private final UpdateState state = new UpdateState();

    /**
     * Starts a change of one object. Nothing is sent until {@code send()}.
     *
     * @param site the site
     * @throws NullPointerException if {@code site} is {@code null}
     */
    PagesSiteUpdate(final PagesSite site) {
        this.site = requireNonNull(site, "site");
    }

    /**
     * Sets the custom domain.
     *
     * @param cname the domain
     * @return this update
     * @throws NullPointerException if {@code cname} is {@code null}
     * @throws IllegalArgumentException if {@code cname} is blank
     */
    public PagesSiteUpdate cname(final String cname) {
        payload.cname(OptionalNull.of(requireNotBlank(cname, "cname")));
        return changed();
    }

    /**
     * Removes the custom domain, so the site is served at its default address.
     *
     * @return this update
     */
    public PagesSiteUpdate clearCname() {
        payload.cname(OptionalNull.ofNull());
        return changed();
    }

    /**
     * Sets whether the site is only served over HTTPS.
     *
     * @param isHttpsEnforced {@code true} to enforce HTTPS
     * @return this update
     */
    public PagesSiteUpdate httpsEnforced(final boolean isHttpsEnforced) {
        payload.httpsEnforced(isHttpsEnforced);
        return changed();
    }

    /**
     * Sets how the site is built, from a branch or by a workflow.
     *
     * @param buildType the build type
     * @return this update
     * @throws NullPointerException if {@code buildType} is {@code null}
     */
    public PagesSiteUpdate buildType(final GitHubPagesBuildType buildType) {
        payload.buildType(requireNonNull(buildType, "buildType"));
        return changed();
    }

    /**
     * Sets the branch and folder a branch-built site is published from.
     *
     * @param branch the branch
     * @param path the folder in the branch
     * @return this update
     * @throws NullPointerException if {@code branch} or {@code path} is {@code null}
     * @throws IllegalArgumentException if {@code branch} is blank, has a control character or has a {@code .} or
     *     {@code ..} segment
     */
    public PagesSiteUpdate source(final String branch, final GitHubPagesSourcePath path) {
        payload.source(new GitHubPagesSourceBranchAndPath(
                ValidationUtils.requireSafePath(branch, "branch"), requireNonNull(path, "path")));
        return changed();
    }

    /**
     * Sets whether everyone can read the site, or only people with access to the repository. Only organizations on
     * GitHub Enterprise Cloud can make a site private.
     *
     * @param isPublic {@code true} for a public site
     * @return this update
     */
    @SuppressWarnings("PMD.LinguisticNaming")
    public PagesSiteUpdate isPublic(final boolean isPublic) {
        payload.isPublic(isPublic);
        return changed();
    }

    /**
     * Sends the changes ({@code PUT /repos/{owner}/{repo}/pages}) and loads the site again. The site this update was
     * made from is not changed.
     *
     * @return the site as GitHub holds it afterwards
     * @throws IllegalStateException if nothing was set, or the repository has no Pages site any more
     * @throws IOException if the transport fails
     */
    public PagesSite send() throws IOException {
        state.requireChange();
        return site.apply(payload.build());
    }

    private PagesSiteUpdate changed() {
        state.mark();
        return this;
    }
}
