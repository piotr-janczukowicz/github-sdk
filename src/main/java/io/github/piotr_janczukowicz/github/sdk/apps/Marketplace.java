package io.github.piotr_janczukowicz.github.sdk.apps;

import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.apps.GitHubListAccountsForPlanFilter;
import io.github.piotr_janczukowicz.github.api.apps.GitHubMarketplaceListingPlan;
import io.github.piotr_janczukowicz.github.api.apps.GitHubMarketplacePurchase;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.internal.Internals;
import java.io.IOException;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * The GitHub Marketplace listing of the app the SDK is authenticated as: its plans and who bought them. It works only
 * for an app with a published listing and an App JWT; otherwise GitHub answers HTTP 401 or 404. The records are
 * returned as GitHub sends them. Nothing is requested until a method is called.
 */
public final class Marketplace {

    private final GitHubSdk sdk;

    private Marketplace(final GitHubSdk sdk) {
        this.sdk = requireNonNull(sdk, "sdk");
    }

    /**
     * Returns the handle. Nothing is requested until a method is called.
     *
     * @param sdk the SDK that makes the calls
     * @return the handle
     * @throws NullPointerException if {@code sdk} is {@code null}
     */
    public static Marketplace forSdk(final GitHubSdk sdk) {
        return new Marketplace(sdk);
    }

    /**
     * Lists the pricing plans of the listing ({@code GET /marketplace_listing/plans}). The stream is lazy and can be
     * used once.
     *
     * @return the plans
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<GitHubMarketplaceListingPlan> plans() throws IOException {
        return github().apps().marketplace().listPlans().stream();
    }

    /**
     * Lists the accounts that bought a plan ({@code GET /marketplace_listing/plans/{plan_id}/accounts}). The stream is
     * lazy and can be used once.
     *
     * @param planId the plan id
     * @return the purchases, in GitHub's default order
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<GitHubMarketplacePurchase> accounts(final long planId) throws IOException {
        return github()
                .apps()
                .marketplace()
                .listAccountsForPlan(planId, new GitHubListAccountsForPlanFilter(null, null))
                .stream();
    }

    /**
     * Loads the purchase of one account ({@code GET /marketplace_listing/accounts/{account_id}}).
     *
     * @param accountId the id of the user or organization
     * @return the purchase, or empty when GitHub answers HTTP 404
     * @throws IOException if the transport fails
     */
    public Optional<GitHubMarketplacePurchase> purchase(final long accountId) throws IOException {
        return github().apps().marketplace().getSubscriptionPlanForAccount(accountId);
    }

    private GitHub github() {
        return Internals.github(sdk);
    }
}
