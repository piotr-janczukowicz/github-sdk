package io.github.piotr_janczukowicz.github.sdk.packages;

import static io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall.call;
import static io.github.piotr_janczukowicz.http.HttpMethod.DELETE;
import static io.github.piotr_janczukowicz.http.HttpMethod.GET;
import static io.github.piotr_janczukowicz.http.HttpMethod.POST;

import io.github.piotr_janczukowicz.github.api.packages.GitHubPackageType;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.fixtures.PackageFixtures;
import io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall;
import io.github.piotr_janczukowicz.github.sdk.internal.Internals;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
import java.util.function.Function;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@IntegrationTest
class PackagesWireTest {

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                        rows(
                                "organization",
                                "/orgs/acme/packages",
                                sdk -> RegistryPackages.forOrganization(sdk.organization("acme")),
                                sdk -> new OrganizationPackageGateway(Internals.github(sdk), "acme")),
                        rows(
                                "user",
                                "/users/octocat/packages",
                                sdk -> RegistryPackages.forUser(sdk, "octocat"),
                                sdk -> new UserPackageGateway(Internals.github(sdk), "octocat")),
                        rows(
                                "authenticated user",
                                "/user/packages",
                                RegistryPackages::forAuthenticatedUser,
                                sdk -> new AuthenticatedPackageGateway(Internals.github(sdk))))
                .flatMap(rows -> rows);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheWire_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        call.reach(HTTP);
    }

    private static Stream<WireCall> rows(
            final String scope,
            final String base,
            final Function<GitHubSdk, RegistryPackages> packages,
            final Function<GitHubSdk, PackageGateway> gateway) {
        final String name = base + "/container/hello-image";
        final String version = name + "/versions/91";
        final Function<GitHubSdk, RegistryPackage> registryPackage =
                sdk -> new RegistryPackage(gateway.apply(sdk), PackageFixtures.registryPackage());
        final Function<GitHubSdk, RegistryPackageVersion> packageVersion =
                sdk -> new RegistryPackageVersion(registryPackage.apply(sdk), PackageFixtures.version());
        return Stream.of(
                call(
                        "RegistryPackages.all(type) for " + scope,
                        GET,
                        base,
                        sdk -> packages.apply(sdk)
                                .all(GitHubPackageType.CONTAINER)
                                .toList()),
                call(
                        "RegistryPackages.find(type, name) for " + scope,
                        GET,
                        name,
                        sdk -> packages.apply(sdk).find(GitHubPackageType.CONTAINER, "hello-image")),
                call(
                        "RegistryPackage.refresh() for " + scope,
                        GET,
                        name,
                        sdk -> registryPackage.apply(sdk).refresh()),
                call(
                        "RegistryPackage.versions() for " + scope,
                        GET,
                        name + "/versions",
                        sdk -> registryPackage.apply(sdk).versions().toList()),
                call(
                        "RegistryPackage.version(id) for " + scope,
                        GET,
                        version,
                        sdk -> registryPackage.apply(sdk).version(91L)),
                call(
                        "RegistryPackage.delete() for " + scope,
                        DELETE,
                        name,
                        sdk -> registryPackage.apply(sdk).delete()),
                call(
                        "RegistryPackage.restore() for " + scope,
                        POST,
                        name + "/restore",
                        sdk -> registryPackage.apply(sdk).restore()),
                call(
                        "RegistryPackageVersion.refresh() for " + scope,
                        GET,
                        version,
                        sdk -> packageVersion.apply(sdk).refresh()),
                call(
                        "RegistryPackageVersion.delete() for " + scope,
                        DELETE,
                        version,
                        sdk -> packageVersion.apply(sdk).delete()),
                call(
                        "RegistryPackageVersion.restore() for " + scope,
                        POST,
                        version + "/restore",
                        sdk -> packageVersion.apply(sdk).restore()));
    }
}
