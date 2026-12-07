package io.github.piotr_janczukowicz.github.sdk.packages;

import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.delete;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.get;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.post;
import static org.assertj.core.api.Assertions.assertThatCode;

import io.github.piotr_janczukowicz.github.api.packages.GitHubPackageType;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.wire.WireCall;
import io.github.piotr_janczukowicz.github.sdk.wire.WireSweep;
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
                                sdk -> RegistryPackages.forOrganization(sdk.organization("acme"))),
                        rows("user", "/users/octocat/packages", sdk -> RegistryPackages.forUser(sdk, "octocat")),
                        rows("authenticated user", "/user/packages", RegistryPackages::forAuthenticatedUser))
                .flatMap(rows -> rows);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) {
        assertThatCode(() -> WireSweep.run(HTTP, call)).doesNotThrowAnyException();
    }

    private static Stream<WireCall> rows(
            final String scope, final String base, final Function<GitHubSdk, RegistryPackages> packages) {
        final String name = base + "/container/hello-image";
        final String version = name + "/versions/91";
        final Function<GitHubSdk, RegistryPackage> registryPackage =
                sdk -> new RegistryPackage(packages.apply(sdk), PackageFixtures.registryPackage());
        final Function<GitHubSdk, RegistryPackageVersion> packageVersion =
                sdk -> new RegistryPackageVersion(registryPackage.apply(sdk), PackageFixtures.version());
        return Stream.of(
                get(
                        "RegistryPackages.all(type) for " + scope,
                        base,
                        sdk -> packages.apply(sdk)
                                .all(GitHubPackageType.CONTAINER)
                                .toList()),
                get(
                        "RegistryPackages.find(type, name) for " + scope,
                        name,
                        sdk -> packages.apply(sdk).find(GitHubPackageType.CONTAINER, "hello-image")),
                get(
                        "RegistryPackage.refresh() for " + scope,
                        name,
                        sdk -> registryPackage.apply(sdk).refresh()),
                get(
                        "RegistryPackage.versions() for " + scope,
                        name + "/versions",
                        sdk -> registryPackage.apply(sdk).versions().toList()),
                get(
                        "RegistryPackage.version(id) for " + scope,
                        version,
                        sdk -> registryPackage.apply(sdk).version(91L)),
                delete(
                        "RegistryPackage.delete() for " + scope,
                        name,
                        sdk -> registryPackage.apply(sdk).delete()),
                post(
                        "RegistryPackage.restore() for " + scope,
                        name + "/restore",
                        sdk -> registryPackage.apply(sdk).restore()),
                get(
                        "RegistryPackageVersion.refresh() for " + scope,
                        version,
                        sdk -> packageVersion.apply(sdk).refresh()),
                delete(
                        "RegistryPackageVersion.delete() for " + scope,
                        version,
                        sdk -> packageVersion.apply(sdk).delete()),
                post(
                        "RegistryPackageVersion.restore() for " + scope,
                        version + "/restore",
                        sdk -> packageVersion.apply(sdk).restore()));
    }
}
