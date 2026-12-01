package io.github.piotr_janczukowicz.github.sdk.smoke;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.piotr_janczukowicz.github.client.exception.GitHubApiException;
import io.github.piotr_janczukowicz.github.client.exception.GitHubForbiddenException;
import io.github.piotr_janczukowicz.github.client.exception.GitHubNotFoundException;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import io.github.piotr_janczukowicz.github.sdk.actions.RepositoryActionsCache;
import io.github.piotr_janczukowicz.github.sdk.security.RepositoryCodeScanning;
import java.io.IOException;
import java.util.Objects;
import java.util.OptionalInt;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class ActionsCacheAndCodeScanningSmokeIT {

    private static final SmokeEnvironment ENV = SmokeEnvironment.fromEnv();
    private static final int PAYMENT_REQUIRED = 402;
    private static final String NO_ANALYSIS = "no analysis found";

    @BeforeAll
    static void requireToken() {
        ENV.requireConfigured();
    }

    @Test
    void actionsCache_shouldBeReadAndItsLimitRewritten_whenTheRepositoryAllowsIt() throws IOException {
        final Repository repository = ENV.sdk().repository(ENV.owner(), ENV.repo());
        final RepositoryActionsCache caches = repository.actionsCache();

        try {
            caches.caches().forEach(Objects::requireNonNull);
            caches.usage();
            final OptionalInt retention = caches.retentionDays();
            if (retention.isPresent()) {
                caches.updateRetentionDays(retention.getAsInt());
            }
            final OptionalInt retentionAfter = caches.retentionDays();

            assertThat(retentionAfter).isEqualTo(retention);
        } catch (final GitHubForbiddenException e) {
            Assumptions.abort("GitHub refuses the Actions cache here (" + e.getMessage() + ")");
        } catch (final GitHubApiException e) {
            if (e.statusCode() != PAYMENT_REQUIRED) {
                throw e;
            }
            Assumptions.abort("GitHub needs a payment method for the Actions cache settings (" + e.getMessage() + ")");
        }
    }

    @Test
    void codeScanning_shouldBeRead_whenTheRepositoryAllowsIt() throws IOException {
        final Repository repository = ENV.sdk().repository(ENV.owner(), ENV.repo());
        final RepositoryCodeScanning scanning = repository.codeScanning();

        try {
            scanning.analyses().forEach(Objects::requireNonNull);
            scanning.databases();
            final boolean hasSetup = scanning.defaultSetup().state() != null;

            assertThat(hasSetup).isTrue();
        } catch (final GitHubForbiddenException e) {
            Assumptions.abort("GitHub refuses code scanning here: no Code scanning alerts permission or the feature"
                    + " is not available (" + e.getMessage() + ")");
        } catch (final GitHubNotFoundException e) {
            if (!e.getMessage().contains(NO_ANALYSIS)) {
                throw e;
            }
            Assumptions.abort("The sandbox has no code scanning analysis");
        }
    }
}
