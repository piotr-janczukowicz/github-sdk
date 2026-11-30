package io.github.piotr_janczukowicz.github.sdk;

import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.delete;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.get;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.patch;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.post;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.put;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireTarget.REPO;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireTarget.repository;
import static org.assertj.core.api.Assertions.assertThatCode;

import io.github.piotr_janczukowicz.github.api.actions.GitHubListActionsCachesFilter;
import io.github.piotr_janczukowicz.github.api.codequality.GitHubListFindingsForRepoState;
import io.github.piotr_janczukowicz.github.api.codescanning.GitHubCodeScanningDefaultSetupUpdateBuilder;
import io.github.piotr_janczukowicz.github.api.codescanning.GitHubListRecentAnalysesFilter;
import io.github.piotr_janczukowicz.github.api.codescanning.GitHubUploadSarifPayloadBuilder;
import io.github.piotr_janczukowicz.github.api.dependencygraph.GitHubCreateRepositorySnapshotPayloadBuilder;
import io.github.piotr_janczukowicz.github.api.dependencygraph.GitHubSnapshotDetector;
import io.github.piotr_janczukowicz.github.api.dependencygraph.GitHubSnapshotJob;
import io.github.piotr_janczukowicz.github.api.interactions.GitHubInteractionExpiry;
import io.github.piotr_janczukowicz.github.api.interactions.GitHubInteractionGroup;
import io.github.piotr_janczukowicz.github.api.metrics.GitHubTrafficPer;
import io.github.piotr_janczukowicz.github.api.securityadvisories.GitHubCreatePrivateVulnerabilityReportPayloadBuilder;
import io.github.piotr_janczukowicz.github.api.securityadvisories.GitHubCreateRepositoryAdvisoryPayloadBuilder;
import io.github.piotr_janczukowicz.github.sdk.wire.WireCall;
import io.github.piotr_janczukowicz.github.sdk.wire.WireSweep;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
import java.io.ByteArrayOutputStream;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@IntegrationTest
class RepositoryHandlersWireTest {

    private static final String SHA = "a".repeat(40);
    private static final String ANALYSES = REPO + "/code-scanning/analyses";
    private static final String DATABASES = REPO + "/code-scanning/codeql/databases";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                get(
                        "RepositoryInteractions.limit()",
                        REPO + "/interaction-limits",
                        sdk -> repository(sdk).interactions().limit()),
                put(
                        "RepositoryInteractions.restrict(group)",
                        REPO + "/interaction-limits",
                        sdk -> repository(sdk).interactions().restrict(GitHubInteractionGroup.COLLABORATORS_ONLY)),
                put(
                        "RepositoryInteractions.restrict(group, expiry)",
                        REPO + "/interaction-limits",
                        sdk -> repository(sdk)
                                .interactions()
                                .restrict(GitHubInteractionGroup.CONTRIBUTORS_ONLY, GitHubInteractionExpiry.ONE_WEEK)),
                delete(
                        "RepositoryInteractions.removeLimit()",
                        REPO + "/interaction-limits",
                        sdk -> repository(sdk).interactions().removeLimit()),
                get(
                        "RepositoryCodeQuality.findings()",
                        REPO + "/code-quality/findings",
                        sdk -> repository(sdk).codeQuality().findings().toList()),
                get(
                        "RepositoryCodeQuality.findings(state)",
                        REPO + "/code-quality/findings",
                        sdk -> repository(sdk)
                                .codeQuality()
                                .findings(GitHubListFindingsForRepoState.OPEN)
                                .toList()),
                get(
                        "RepositoryCodeQuality.finding(number)",
                        REPO + "/code-quality/findings/4",
                        sdk -> repository(sdk).codeQuality().finding(4)),
                get(
                        "RepositoryCodeQuality.setup()",
                        REPO + "/code-quality/setup",
                        sdk -> repository(sdk).codeQuality().setup()),
                get(
                        "RepositoryAdvisories.all()",
                        REPO + "/security-advisories",
                        sdk -> repository(sdk).advisories().all().toList()),
                get(
                        "RepositoryAdvisories.find(ghsaId)",
                        REPO + "/security-advisories/GHSA-aaaa-bbbb-cccc",
                        sdk -> repository(sdk).advisories().find("GHSA-aaaa-bbbb-cccc")),
                post(
                        "RepositoryAdvisories.create(payload)",
                        REPO + "/security-advisories",
                        sdk -> repository(sdk)
                                .advisories()
                                .create(GitHubCreateRepositoryAdvisoryPayloadBuilder.builder()
                                        .summary("Summary")
                                        .description("Description")
                                        .vulnerabilities(List.of())
                                        .build())),
                post(
                        "RepositoryAdvisories.report(payload)",
                        REPO + "/security-advisories/reports",
                        sdk -> repository(sdk)
                                .advisories()
                                .report(GitHubCreatePrivateVulnerabilityReportPayloadBuilder.builder()
                                        .summary("Summary")
                                        .description("Description")
                                        .build())),
                get(
                        "RepositoryDependencies.requestSbomReport()",
                        REPO + "/dependency-graph/sbom/generate-report",
                        sdk -> repository(sdk).dependencies().requestSbomReport()),
                get(
                        "RepositoryDependencies.sbomReportUrl(reportId)",
                        REPO + "/dependency-graph/sbom/fetch-report/abc",
                        sdk -> repository(sdk).dependencies().sbomReportUrl("abc")),
                get(
                        "RepositoryDependencies.diff(base, head)",
                        REPO + "/dependency-graph/compare/main...feature",
                        sdk -> repository(sdk).dependencies().diff("main", "feature")),
                post(
                        "RepositoryDependencies.submitSnapshot(snapshot)",
                        REPO + "/dependency-graph/snapshots",
                        sdk -> repository(sdk)
                                .dependencies()
                                .submitSnapshot(GitHubCreateRepositorySnapshotPayloadBuilder.builder()
                                        .version(1)
                                        .job(new GitHubSnapshotJob("1", "build", null))
                                        .sha(SHA)
                                        .ref("refs/heads/main")
                                        .detector(new GitHubSnapshotDetector("detector", "1.0", "https://example.com"))
                                        .scanned(Instant.parse("2026-01-01T00:00:00Z"))
                                        .build())),
                get(
                        "RepositoryCodeScanning.analyses()",
                        ANALYSES,
                        sdk -> repository(sdk).codeScanning().analyses().toList()),
                get(
                        "RepositoryCodeScanning.analyses(filter)",
                        ANALYSES,
                        sdk -> repository(sdk)
                                .codeScanning()
                                .analyses(GitHubListRecentAnalysesFilter.empty())
                                .toList()),
                get(
                        "RepositoryCodeScanning.analysis(id)",
                        ANALYSES + "/9",
                        sdk -> repository(sdk).codeScanning().analysis(9L)),
                get(
                        "RepositoryCodeScanning.sarif(id)",
                        ANALYSES + "/9",
                        sdk -> repository(sdk).codeScanning().sarif(9L)),
                delete(
                        "RepositoryCodeScanning.deleteAnalysis(id)",
                        ANALYSES + "/9",
                        sdk -> repository(sdk).codeScanning().deleteAnalysis(9L)),
                post(
                        "RepositoryCodeScanning.uploadSarif(payload)",
                        REPO + "/code-scanning/sarifs",
                        sdk -> repository(sdk)
                                .codeScanning()
                                .uploadSarif(GitHubUploadSarifPayloadBuilder.builder()
                                        .commitSha(SHA)
                                        .ref("refs/heads/main")
                                        .sarif("H4sI")
                                        .build())),
                get(
                        "RepositoryCodeScanning.sarifStatus(sarifId)",
                        REPO + "/code-scanning/sarifs/abc",
                        sdk -> repository(sdk).codeScanning().sarifStatus("abc")),
                get(
                        "RepositoryCodeScanning.databases()",
                        DATABASES,
                        sdk -> repository(sdk).codeScanning().databases()),
                get(
                        "RepositoryCodeScanning.database(language)",
                        DATABASES + "/java",
                        sdk -> repository(sdk).codeScanning().database("java")),
                get(
                        "RepositoryCodeScanning.downloadDatabase(language, target)",
                        DATABASES + "/java",
                        sdk -> repository(sdk)
                                .codeScanning()
                                .downloadDatabase(
                                        "java",
                                        Path.of(System.getProperty("java.io.tmpdir"), "github-sdk-wire-java.zip"))),
                get(
                        "RepositoryCodeScanning.downloadDatabase(language, out)",
                        DATABASES + "/java",
                        sdk -> repository(sdk).codeScanning().downloadDatabase("java", new ByteArrayOutputStream())),
                delete(
                        "RepositoryCodeScanning.deleteDatabase(language)",
                        DATABASES + "/java",
                        sdk -> repository(sdk).codeScanning().deleteDatabase("java")),
                get(
                        "RepositoryCodeScanning.defaultSetup()",
                        REPO + "/code-scanning/default-setup",
                        sdk -> repository(sdk).codeScanning().defaultSetup()),
                patch(
                        "RepositoryCodeScanning.updateDefaultSetup(update)",
                        REPO + "/code-scanning/default-setup",
                        sdk -> repository(sdk)
                                .codeScanning()
                                .updateDefaultSetup(GitHubCodeScanningDefaultSetupUpdateBuilder.builder()
                                        .build())),
                get(
                        "RepositorySecurity.isVulnerabilityAlertsEnabled()",
                        REPO + "/vulnerability-alerts",
                        sdk -> repository(sdk).security().isVulnerabilityAlertsEnabled()),
                put(
                        "RepositorySecurity.enableVulnerabilityAlerts()",
                        REPO + "/vulnerability-alerts",
                        sdk -> repository(sdk).security().enableVulnerabilityAlerts()),
                delete(
                        "RepositorySecurity.disableVulnerabilityAlerts()",
                        REPO + "/vulnerability-alerts",
                        sdk -> repository(sdk).security().disableVulnerabilityAlerts()),
                get(
                        "RepositorySecurity.isAutomatedSecurityFixesEnabled()",
                        REPO + "/automated-security-fixes",
                        sdk -> repository(sdk).security().isAutomatedSecurityFixesEnabled()),
                put(
                        "RepositorySecurity.enableAutomatedSecurityFixes()",
                        REPO + "/automated-security-fixes",
                        sdk -> repository(sdk).security().enableAutomatedSecurityFixes()),
                delete(
                        "RepositorySecurity.disableAutomatedSecurityFixes()",
                        REPO + "/automated-security-fixes",
                        sdk -> repository(sdk).security().disableAutomatedSecurityFixes()),
                get(
                        "RepositorySecurity.isPrivateVulnerabilityReportingEnabled()",
                        REPO + "/private-vulnerability-reporting",
                        sdk -> repository(sdk).security().isPrivateVulnerabilityReportingEnabled()),
                put(
                        "RepositorySecurity.enablePrivateVulnerabilityReporting()",
                        REPO + "/private-vulnerability-reporting",
                        sdk -> repository(sdk).security().enablePrivateVulnerabilityReporting()),
                delete(
                        "RepositorySecurity.disablePrivateVulnerabilityReporting()",
                        REPO + "/private-vulnerability-reporting",
                        sdk -> repository(sdk).security().disablePrivateVulnerabilityReporting()),
                get(
                        "RepositorySecurity.isImmutableReleasesEnabled()",
                        REPO + "/immutable-releases",
                        sdk -> repository(sdk).security().isImmutableReleasesEnabled()),
                put(
                        "RepositorySecurity.enableImmutableReleases()",
                        REPO + "/immutable-releases",
                        sdk -> repository(sdk).security().enableImmutableReleases()),
                delete(
                        "RepositorySecurity.disableImmutableReleases()",
                        REPO + "/immutable-releases",
                        sdk -> repository(sdk).security().disableImmutableReleases()),
                get(
                        "RepositoryTraffic.views()",
                        REPO + "/traffic/views",
                        sdk -> repository(sdk).traffic().views()),
                get(
                        "RepositoryTraffic.views(per)",
                        REPO + "/traffic/views",
                        sdk -> repository(sdk).traffic().views(GitHubTrafficPer.WEEK)),
                get(
                        "RepositoryTraffic.clones()",
                        REPO + "/traffic/clones",
                        sdk -> repository(sdk).traffic().clones()),
                get(
                        "RepositoryTraffic.clones(per)",
                        REPO + "/traffic/clones",
                        sdk -> repository(sdk).traffic().clones(GitHubTrafficPer.DAY)),
                get(
                        "RepositoryTraffic.topPaths()",
                        REPO + "/traffic/popular/paths",
                        sdk -> repository(sdk).traffic().topPaths()),
                get(
                        "RepositoryTraffic.topReferrers()",
                        REPO + "/traffic/popular/referrers",
                        sdk -> repository(sdk).traffic().topReferrers()),
                get(
                        "RepositoryStatistics.contributors()",
                        REPO + "/stats/contributors",
                        sdk -> repository(sdk).statistics().contributors()),
                get(
                        "RepositoryStatistics.commitActivity()",
                        REPO + "/stats/commit_activity",
                        sdk -> repository(sdk).statistics().commitActivity()),
                get(
                        "RepositoryStatistics.codeFrequency()",
                        REPO + "/stats/code_frequency",
                        sdk -> repository(sdk).statistics().codeFrequency()),
                get(
                        "RepositoryStatistics.participation()",
                        REPO + "/stats/participation",
                        sdk -> repository(sdk).statistics().participation()),
                get(
                        "RepositoryStatistics.punchCard()",
                        REPO + "/stats/punch_card",
                        sdk -> repository(sdk).statistics().punchCard()),
                get(
                        "RepositoryActionsCache.caches()",
                        REPO + "/actions/caches",
                        sdk -> repository(sdk).actionsCache().caches().toList()),
                get(
                        "RepositoryActionsCache.caches(filter)",
                        REPO + "/actions/caches",
                        sdk -> repository(sdk)
                                .actionsCache()
                                .caches(GitHubListActionsCachesFilter.empty())
                                .toList()),
                delete(
                        "RepositoryActionsCache.deleteByKey(key)",
                        REPO + "/actions/caches",
                        sdk -> repository(sdk).actionsCache().deleteByKey("npm-cache")),
                get(
                        "RepositoryActionsCache.usage()",
                        REPO + "/actions/cache/usage",
                        sdk -> repository(sdk).actionsCache().usage()),
                get(
                        "RepositoryActionsCache.retentionDays()",
                        REPO + "/actions/cache/retention-limit",
                        sdk -> repository(sdk).actionsCache().retentionDays()),
                put(
                        "RepositoryActionsCache.updateRetentionDays(days)",
                        REPO + "/actions/cache/retention-limit",
                        sdk -> repository(sdk).actionsCache().updateRetentionDays(7)),
                get(
                        "RepositoryActionsCache.storageGigabytes()",
                        REPO + "/actions/cache/storage-limit",
                        sdk -> repository(sdk).actionsCache().storageGigabytes()),
                put(
                        "RepositoryActionsCache.updateStorageGigabytes(gigabytes)",
                        REPO + "/actions/cache/storage-limit",
                        sdk -> repository(sdk).actionsCache().updateStorageGigabytes(5)));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) {
        assertThatCode(() -> WireSweep.run(HTTP, call)).doesNotThrowAnyException();
    }
}
