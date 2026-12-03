package io.github.piotr_janczukowicz.github.sdk;

import static io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall.REPO;
import static io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall.call;
import static io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall.repository;
import static io.github.piotr_janczukowicz.http.HttpMethod.DELETE;
import static io.github.piotr_janczukowicz.http.HttpMethod.GET;
import static io.github.piotr_janczukowicz.http.HttpMethod.PATCH;
import static io.github.piotr_janczukowicz.http.HttpMethod.POST;
import static io.github.piotr_janczukowicz.http.HttpMethod.PUT;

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
import io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall;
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
                call(
                        "RepositoryInteractions.limit()",
                        GET,
                        REPO + "/interaction-limits",
                        sdk -> repository(sdk).interactions().limit()),
                call(
                        "RepositoryInteractions.restrict(group)",
                        PUT,
                        REPO + "/interaction-limits",
                        sdk -> repository(sdk).interactions().restrict(GitHubInteractionGroup.COLLABORATORS_ONLY)),
                call(
                        "RepositoryInteractions.restrict(group, expiry)",
                        PUT,
                        REPO + "/interaction-limits",
                        sdk -> repository(sdk)
                                .interactions()
                                .restrict(GitHubInteractionGroup.CONTRIBUTORS_ONLY, GitHubInteractionExpiry.ONE_WEEK)),
                call(
                        "RepositoryInteractions.removeLimit()",
                        DELETE,
                        REPO + "/interaction-limits",
                        sdk -> repository(sdk).interactions().removeLimit()),
                call(
                        "RepositoryCodeQuality.findings()",
                        GET,
                        REPO + "/code-quality/findings",
                        sdk -> repository(sdk).codeQuality().findings().toList()),
                call(
                        "RepositoryCodeQuality.findings(state)",
                        GET,
                        REPO + "/code-quality/findings",
                        sdk -> repository(sdk)
                                .codeQuality()
                                .findings(GitHubListFindingsForRepoState.OPEN)
                                .toList()),
                call(
                        "RepositoryCodeQuality.finding(number)",
                        GET,
                        REPO + "/code-quality/findings/4",
                        sdk -> repository(sdk).codeQuality().finding(4)),
                call(
                        "RepositoryCodeQuality.setup()",
                        GET,
                        REPO + "/code-quality/setup",
                        sdk -> repository(sdk).codeQuality().setup()),
                call(
                        "RepositoryAdvisories.all()",
                        GET,
                        REPO + "/security-advisories",
                        sdk -> repository(sdk).advisories().all().toList()),
                call(
                        "RepositoryAdvisories.find(ghsaId)",
                        GET,
                        REPO + "/security-advisories/GHSA-aaaa-bbbb-cccc",
                        sdk -> repository(sdk).advisories().find("GHSA-aaaa-bbbb-cccc")),
                call(
                        "RepositoryAdvisories.create(payload)",
                        POST,
                        REPO + "/security-advisories",
                        sdk -> repository(sdk)
                                .advisories()
                                .create(GitHubCreateRepositoryAdvisoryPayloadBuilder.builder()
                                        .summary("Summary")
                                        .description("Description")
                                        .vulnerabilities(List.of())
                                        .build())),
                call(
                        "RepositoryAdvisories.report(payload)",
                        POST,
                        REPO + "/security-advisories/reports",
                        sdk -> repository(sdk)
                                .advisories()
                                .report(GitHubCreatePrivateVulnerabilityReportPayloadBuilder.builder()
                                        .summary("Summary")
                                        .description("Description")
                                        .build())),
                call(
                        "RepositoryDependencies.requestSbomReport()",
                        GET,
                        REPO + "/dependency-graph/sbom/generate-report",
                        sdk -> repository(sdk).dependencies().requestSbomReport()),
                call(
                        "RepositoryDependencies.sbomReportUrl(reportId)",
                        GET,
                        REPO + "/dependency-graph/sbom/fetch-report/abc",
                        sdk -> repository(sdk).dependencies().sbomReportUrl("abc")),
                call(
                        "RepositoryDependencies.diff(base, head)",
                        GET,
                        REPO + "/dependency-graph/compare/main...feature",
                        sdk -> repository(sdk).dependencies().diff("main", "feature")),
                call(
                        "RepositoryDependencies.submitSnapshot(snapshot)",
                        POST,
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
                call(
                        "RepositoryCodeScanning.analyses()",
                        GET,
                        ANALYSES,
                        sdk -> repository(sdk).codeScanning().analyses().toList()),
                call(
                        "RepositoryCodeScanning.analyses(filter)",
                        GET,
                        ANALYSES,
                        sdk -> repository(sdk)
                                .codeScanning()
                                .analyses(GitHubListRecentAnalysesFilter.empty())
                                .toList()),
                call(
                        "RepositoryCodeScanning.analysis(id)",
                        GET,
                        ANALYSES + "/9",
                        sdk -> repository(sdk).codeScanning().analysis(9L)),
                call(
                        "RepositoryCodeScanning.sarif(id)",
                        GET,
                        ANALYSES + "/9",
                        sdk -> repository(sdk).codeScanning().sarif(9L)),
                call(
                        "RepositoryCodeScanning.deleteAnalysis(id)",
                        DELETE,
                        ANALYSES + "/9",
                        sdk -> repository(sdk).codeScanning().deleteAnalysis(9L)),
                call(
                        "RepositoryCodeScanning.uploadSarif(payload)",
                        POST,
                        REPO + "/code-scanning/sarifs",
                        sdk -> repository(sdk)
                                .codeScanning()
                                .uploadSarif(GitHubUploadSarifPayloadBuilder.builder()
                                        .commitSha(SHA)
                                        .ref("refs/heads/main")
                                        .sarif("H4sI")
                                        .build())),
                call(
                        "RepositoryCodeScanning.sarifStatus(sarifId)",
                        GET,
                        REPO + "/code-scanning/sarifs/abc",
                        sdk -> repository(sdk).codeScanning().sarifStatus("abc")),
                call(
                        "RepositoryCodeScanning.databases()",
                        GET,
                        DATABASES,
                        sdk -> repository(sdk).codeScanning().databases()),
                call(
                        "RepositoryCodeScanning.database(language)",
                        GET,
                        DATABASES + "/java",
                        sdk -> repository(sdk).codeScanning().database("java")),
                call(
                        "RepositoryCodeScanning.downloadDatabase(language, target)",
                        GET,
                        DATABASES + "/java",
                        sdk -> repository(sdk)
                                .codeScanning()
                                .downloadDatabase(
                                        "java",
                                        Path.of(System.getProperty("java.io.tmpdir"), "github-sdk-wire-java.zip"))),
                call(
                        "RepositoryCodeScanning.downloadDatabase(language, out)",
                        GET,
                        DATABASES + "/java",
                        sdk -> repository(sdk).codeScanning().downloadDatabase("java", new ByteArrayOutputStream())),
                call(
                        "RepositoryCodeScanning.deleteDatabase(language)",
                        DELETE,
                        DATABASES + "/java",
                        sdk -> repository(sdk).codeScanning().deleteDatabase("java")),
                call(
                        "RepositoryCodeScanning.defaultSetup()",
                        GET,
                        REPO + "/code-scanning/default-setup",
                        sdk -> repository(sdk).codeScanning().defaultSetup()),
                call(
                        "RepositoryCodeScanning.updateDefaultSetup(update)",
                        PATCH,
                        REPO + "/code-scanning/default-setup",
                        sdk -> repository(sdk)
                                .codeScanning()
                                .updateDefaultSetup(GitHubCodeScanningDefaultSetupUpdateBuilder.builder()
                                        .build())),
                call(
                        "RepositorySecurity.isVulnerabilityAlertsEnabled()",
                        GET,
                        REPO + "/vulnerability-alerts",
                        sdk -> repository(sdk).security().isVulnerabilityAlertsEnabled()),
                call(
                        "RepositorySecurity.enableVulnerabilityAlerts()",
                        PUT,
                        REPO + "/vulnerability-alerts",
                        sdk -> repository(sdk).security().enableVulnerabilityAlerts()),
                call(
                        "RepositorySecurity.disableVulnerabilityAlerts()",
                        DELETE,
                        REPO + "/vulnerability-alerts",
                        sdk -> repository(sdk).security().disableVulnerabilityAlerts()),
                call(
                        "RepositorySecurity.isAutomatedSecurityFixesEnabled()",
                        GET,
                        REPO + "/automated-security-fixes",
                        sdk -> repository(sdk).security().isAutomatedSecurityFixesEnabled()),
                call(
                        "RepositorySecurity.enableAutomatedSecurityFixes()",
                        PUT,
                        REPO + "/automated-security-fixes",
                        sdk -> repository(sdk).security().enableAutomatedSecurityFixes()),
                call(
                        "RepositorySecurity.disableAutomatedSecurityFixes()",
                        DELETE,
                        REPO + "/automated-security-fixes",
                        sdk -> repository(sdk).security().disableAutomatedSecurityFixes()),
                call(
                        "RepositorySecurity.isPrivateVulnerabilityReportingEnabled()",
                        GET,
                        REPO + "/private-vulnerability-reporting",
                        sdk -> repository(sdk).security().isPrivateVulnerabilityReportingEnabled()),
                call(
                        "RepositorySecurity.enablePrivateVulnerabilityReporting()",
                        PUT,
                        REPO + "/private-vulnerability-reporting",
                        sdk -> repository(sdk).security().enablePrivateVulnerabilityReporting()),
                call(
                        "RepositorySecurity.disablePrivateVulnerabilityReporting()",
                        DELETE,
                        REPO + "/private-vulnerability-reporting",
                        sdk -> repository(sdk).security().disablePrivateVulnerabilityReporting()),
                call(
                        "RepositorySecurity.isImmutableReleasesEnabled()",
                        GET,
                        REPO + "/immutable-releases",
                        sdk -> repository(sdk).security().isImmutableReleasesEnabled()),
                call(
                        "RepositorySecurity.enableImmutableReleases()",
                        PUT,
                        REPO + "/immutable-releases",
                        sdk -> repository(sdk).security().enableImmutableReleases()),
                call(
                        "RepositorySecurity.disableImmutableReleases()",
                        DELETE,
                        REPO + "/immutable-releases",
                        sdk -> repository(sdk).security().disableImmutableReleases()),
                call(
                        "RepositoryTraffic.views()",
                        GET,
                        REPO + "/traffic/views",
                        sdk -> repository(sdk).traffic().views()),
                call(
                        "RepositoryTraffic.views(per)",
                        GET,
                        REPO + "/traffic/views",
                        sdk -> repository(sdk).traffic().views(GitHubTrafficPer.WEEK)),
                call(
                        "RepositoryTraffic.clones()",
                        GET,
                        REPO + "/traffic/clones",
                        sdk -> repository(sdk).traffic().clones()),
                call(
                        "RepositoryTraffic.clones(per)",
                        GET,
                        REPO + "/traffic/clones",
                        sdk -> repository(sdk).traffic().clones(GitHubTrafficPer.DAY)),
                call(
                        "RepositoryTraffic.topPaths()",
                        GET,
                        REPO + "/traffic/popular/paths",
                        sdk -> repository(sdk).traffic().topPaths()),
                call(
                        "RepositoryTraffic.topReferrers()",
                        GET,
                        REPO + "/traffic/popular/referrers",
                        sdk -> repository(sdk).traffic().topReferrers()),
                call(
                        "RepositoryStatistics.contributors()",
                        GET,
                        REPO + "/stats/contributors",
                        sdk -> repository(sdk).statistics().contributors()),
                call(
                        "RepositoryStatistics.commitActivity()",
                        GET,
                        REPO + "/stats/commit_activity",
                        sdk -> repository(sdk).statistics().commitActivity()),
                call(
                        "RepositoryStatistics.codeFrequency()",
                        GET,
                        REPO + "/stats/code_frequency",
                        sdk -> repository(sdk).statistics().codeFrequency()),
                call(
                        "RepositoryStatistics.participation()",
                        GET,
                        REPO + "/stats/participation",
                        sdk -> repository(sdk).statistics().participation()),
                call(
                        "RepositoryStatistics.punchCard()",
                        GET,
                        REPO + "/stats/punch_card",
                        sdk -> repository(sdk).statistics().punchCard()),
                call(
                        "RepositoryActionsCache.caches()",
                        GET,
                        REPO + "/actions/caches",
                        sdk -> repository(sdk).actionsCache().caches().toList()),
                call(
                        "RepositoryActionsCache.caches(filter)",
                        GET,
                        REPO + "/actions/caches",
                        sdk -> repository(sdk)
                                .actionsCache()
                                .caches(GitHubListActionsCachesFilter.empty())
                                .toList()),
                call(
                        "RepositoryActionsCache.deleteByKey(key)",
                        DELETE,
                        REPO + "/actions/caches",
                        sdk -> repository(sdk).actionsCache().deleteByKey("npm-cache")),
                call(
                        "RepositoryActionsCache.usage()",
                        GET,
                        REPO + "/actions/cache/usage",
                        sdk -> repository(sdk).actionsCache().usage()),
                call(
                        "RepositoryActionsCache.retentionDays()",
                        GET,
                        REPO + "/actions/cache/retention-limit",
                        sdk -> repository(sdk).actionsCache().retentionDays()),
                call(
                        "RepositoryActionsCache.updateRetentionDays(days)",
                        PUT,
                        REPO + "/actions/cache/retention-limit",
                        sdk -> repository(sdk).actionsCache().updateRetentionDays(7)),
                call(
                        "RepositoryActionsCache.storageGigabytes()",
                        GET,
                        REPO + "/actions/cache/storage-limit",
                        sdk -> repository(sdk).actionsCache().storageGigabytes()),
                call(
                        "RepositoryActionsCache.updateStorageGigabytes(gigabytes)",
                        PUT,
                        REPO + "/actions/cache/storage-limit",
                        sdk -> repository(sdk).actionsCache().updateStorageGigabytes(5)));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheWire_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        call.reach(HTTP);
    }
}
