package io.github.piotr_janczukowicz.github.sdk.internal;

import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;

import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.Organization;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import org.jspecify.annotations.Nullable;

/**
 * Gives the object packages of the SDK access to the wrapped {@link GitHub} client, and to the SDK that made a
 * repository or an organization, without exposing either in the public API. This package is not exported by the module,
 * so applications cannot name it. {@link GitHubSdk}, {@link Repository} and {@link Organization} each register their
 * access when their class is initialized, which always happens before an instance exists. Only the first registration
 * of each access counts, so code that registers later cannot redirect the objects. A handle to another repository of
 * the same SDK is made through {@code sdk(repository).repository(owner, name)}. The package is hidden only when the
 * module runs on the module path; on the classpath the accessors are public, so the encapsulation is a convention and
 * not a security boundary, and code in the same JVM is trusted.
 */
public final class Internals {

    private static final AtomicReference<@Nullable Function<Repository, GitHubSdk>> REPOSITORY_ACCESS =
            new AtomicReference<>();
    private static final AtomicReference<@Nullable Function<Organization, GitHubSdk>> ORGANIZATION_ACCESS =
            new AtomicReference<>();
    private static final AtomicReference<@Nullable Function<GitHubSdk, GitHub>> SDK_ACCESS = new AtomicReference<>();

    private Internals() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Registers how to reach the SDK of a repository. Called by {@link Repository} when it is initialized. Only the
     * first registration counts, so code that calls this later cannot redirect the objects to another SDK.
     *
     * @param access the function that returns the SDK a repository was made by
     */
    public static void registerRepositoryAccess(final Function<Repository, GitHubSdk> access) {
        REPOSITORY_ACCESS.compareAndSet(null, access);
    }

    /**
     * Registers how to reach the SDK of an organization. Called by {@link Organization} when it is initialized. Only
     * the first registration counts, so code that calls this later cannot redirect the objects to another SDK.
     *
     * @param access the function that returns the SDK an organization was made by
     */
    public static void registerOrganizationAccess(final Function<Organization, GitHubSdk> access) {
        ORGANIZATION_ACCESS.compareAndSet(null, access);
    }

    /**
     * Registers how to reach the client of an SDK. Called by {@link GitHubSdk} when it is initialized. Only the first
     * registration counts, so code that calls this later cannot redirect the objects to another client.
     *
     * @param access the function that returns the client of an SDK
     */
    public static void registerSdkAccess(final Function<GitHubSdk, GitHub> access) {
        SDK_ACCESS.compareAndSet(null, access);
    }

    /**
     * Returns the SDK a repository was made by, for example to make a handle to the repository of a related issue with
     * {@code sdk(repository).repository(owner, name)}. No request is made.
     *
     * @param repository the repository
     * @return the SDK of the repository
     * @throws NullPointerException if the repository access was never registered
     */
    public static GitHubSdk sdk(final Repository repository) {
        return requireNonNull(REPOSITORY_ACCESS.get(), "repositoryAccess").apply(repository);
    }

    /**
     * Returns the SDK an organization was made by. No request is made.
     *
     * @param organization the organization
     * @return the SDK of the organization
     * @throws NullPointerException if the organization access was never registered
     */
    public static GitHubSdk sdk(final Organization organization) {
        return requireNonNull(ORGANIZATION_ACCESS.get(), "organizationAccess").apply(organization);
    }

    /**
     * Returns the client behind an SDK.
     *
     * @param sdk the SDK
     * @return the wrapped client
     * @throws NullPointerException if the SDK access was never registered
     */
    public static GitHub github(final GitHubSdk sdk) {
        return requireNonNull(SDK_ACCESS.get(), "sdkAccess").apply(sdk);
    }

    /**
     * Returns the client behind a repository: the client of its SDK.
     *
     * @param repository the repository
     * @return the wrapped client
     * @throws NullPointerException if the repository or SDK access was never registered
     */
    public static GitHub github(final Repository repository) {
        return github(sdk(repository));
    }

    /**
     * Returns the client behind an organization: the client of its SDK.
     *
     * @param organization the organization
     * @return the wrapped client
     * @throws NullPointerException if the organization or SDK access was never registered
     */
    public static GitHub github(final Organization organization) {
        return github(sdk(organization));
    }
}
