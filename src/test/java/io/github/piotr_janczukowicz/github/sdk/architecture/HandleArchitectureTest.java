package io.github.piotr_janczukowicz.github.sdk.architecture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.Mockito.mock;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import io.github.piotr_janczukowicz.github.api.GitHub;
import io.github.piotr_janczukowicz.github.api.commits.GitHubSimpleCommitStatus;
import io.github.piotr_janczukowicz.github.api.common.GitHubIssueLabel;
import io.github.piotr_janczukowicz.github.api.common.GitHubSimpleUser;
import io.github.piotr_janczukowicz.github.api.common.GitHubTeam;
import io.github.piotr_janczukowicz.github.api.common.GitHubTeamSimple;
import io.github.piotr_janczukowicz.github.api.teams.GitHubTeamMember;
import io.github.piotr_janczukowicz.github.api.users.GitHubKeySimple;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.Organization;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import io.github.piotr_janczukowicz.github.sdk.Team;
import io.github.piotr_janczukowicz.github.sdk.User;
import io.github.piotr_janczukowicz.github.sdk.account.SshKey;
import io.github.piotr_janczukowicz.github.sdk.checks.CommitStatus;
import io.github.piotr_janczukowicz.github.sdk.internal.Internals;
import io.github.piotr_janczukowicz.github.sdk.issues.Label;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.WildcardType;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@UnitTest
class HandleArchitectureTest {

    private static final String SDK = "io.github.piotr_janczukowicz.github.sdk";
    private static final String CLIENT = "io.github.piotr_janczukowicz.github.api";
    private static final String RESPONSE = "response";
    private static final String INDEX = "/architecture/instance-operations.json";
    private static final String COVERAGE_START = "<!-- unmodelled:start -->";
    private static final String COVERAGE_END = "<!-- unmodelled:end -->";
    private static final Pattern COVERAGE_RECORD = Pattern.compile("^\\|[^|]*\\| `(\\w+)` \\|");
    private static final String KEYS =
            "another user's public keys; the key classes act on the signed-in account's own keys";

    private static final Map<Class<?>, Class<?>> SUMMARIES = Map.of(
            GitHubSimpleUser.class, User.class,
            GitHubTeamSimple.class, Team.class,
            GitHubTeam.class, Team.class,
            GitHubIssueLabel.class, Label.class,
            GitHubSimpleCommitStatus.class, CommitStatus.class,
            GitHubKeySimple.class, SshKey.class,
            GitHubTeamMember.class, User.class);

    private static final Map<String, String> VALUES = Map.ofEntries(
            Map.entry(
                    CLIENT + ".actions.GitHubActionsCacheUsageByRepository",
                    "value: usage statistic; no instance path"),
            Map.entry(
                    CLIENT + ".actions.GitHubActionsCacheUsageOrgEnterprise", "value: usage statistic (org singleton)"),
            Map.entry(
                    CLIENT + ".actions.GitHubAuthenticationToken",
                    "value: one-time registration or removal token, returned by a POST"),
            Map.entry(CLIENT + ".actions.GitHubJobStep", "relation: a step of a workflow job; the job carries it"),
            Map.entry(
                    CLIENT + ".actions.GitHubOidcCustomPropertyInclusion",
                    "relation: a member of the organization's included-property set; managed through Organization"),
            Map.entry(CLIENT + ".actions.GitHubOidcCustomSub", "singleton: org singleton, GET and PUT"),
            Map.entry(CLIENT + ".actions.GitHubOidcCustomSubRepo", "singleton: repo singleton, GET and PUT"),
            Map.entry(CLIENT + ".actions.GitHubRunnerApplication", "value: download descriptor; no instance path"),
            Map.entry(
                    CLIENT + ".actions.GitHubRunnerLabel", "relation: a label of a runner; managed through the runner"),
            Map.entry(
                    CLIENT + ".actions.GitHubRunnerLabels",
                    "value: wrapper of total_count and labels; an inline operation response"),
            Map.entry(CLIENT + ".activity.GitHubEvent", "value: feed entry; no instance path"),
            Map.entry(
                    CLIENT + ".activity.GitHubRepositorySubscription",
                    "singleton: repo singleton, GET, PUT and DELETE"),
            Map.entry(
                    CLIENT + ".activity.GitHubThreadSubscription", "singleton: thread singleton, GET, PUT and DELETE"),
            Map.entry(CLIENT + ".apps.GitHubInstallationToken", "value: short-lived token, returned by a POST"),
            Map.entry(CLIENT + ".apps.GitHubIntegrationInstallationRequest", "value: no instance path"),
            Map.entry(
                    CLIENT + ".apps.GitHubMarketplaceListingPlan",
                    "relation: a plan of the marketplace listing; its accounts are read through Marketplace"),
            Map.entry(
                    CLIENT + ".apps.GitHubMarketplacePurchase",
                    "lookup only: the only operation is the get that Marketplace.purchase makes"),
            Map.entry(CLIENT + ".apps.GitHubUserMarketplacePurchase", "value: no instance path"),
            Map.entry(
                    CLIENT + ".branches.GitHubBranchRestrictionPolicy",
                    "singleton: the restrictions of a protected branch"),
            Map.entry(
                    CLIENT + ".branches.GitHubProtectedBranchRequiredStatusCheck",
                    "singleton: the required status checks of a protected branch"),
            Map.entry(CLIENT + ".checks.GitHubCheckAnnotation", "value: no instance path"),
            Map.entry(CLIENT + ".checks.GitHubCheckRunOutput", "value: inline part of check-run"),
            Map.entry(CLIENT + ".checks.GitHubCheckSuitePreference", "singleton: repo singleton, PATCH only"),
            Map.entry(
                    CLIENT + ".codequality.GitHubCodeQualitySetup",
                    "singleton: the code quality setup of a repository"),
            Map.entry(CLIENT + ".codescanning.GitHubCodeScanningAlertInstanceList", "value: no instance path"),
            Map.entry(
                    CLIENT + ".codescanning.GitHubCodeScanningAnalysisDeletion",
                    "value: response of the DELETE (next analysis URLs)"),
            Map.entry(
                    CLIENT + ".codescanning.GitHubCodeScanningDefaultSetup",
                    "singleton: repo singleton, GET and PATCH"),
            Map.entry(
                    CLIENT + ".codescanning.GitHubCodeScanningDefaultSetupUpdateResponse",
                    "value: response of the PATCH (run id and URL)"),
            Map.entry(CLIENT + ".codescanning.GitHubCodeScanningSarifsReceipt", "value: response of the upload POST"),
            Map.entry(
                    CLIENT + ".codescanning.GitHubCodeScanningSarifsStatus",
                    "lookup only: the only operation is the status get of an asynchronous upload"),
            Map.entry(
                    CLIENT + ".collaborators.GitHubRepositoryCollaboratorPermission",
                    "relation: the permission of a collaborator on a repository; managed through Repository"),
            Map.entry(CLIENT + ".common.GitHubCvssSeverities", "value: embedded in an advisory"),
            Map.entry(CLIENT + ".common.GitHubDiffEntry", "value: a file in a diff; no instance path"),
            Map.entry(CLIENT + ".common.GitHubRepositoryRule", "value: embedded in a ruleset; also built by Rules.*"),
            Map.entry(CLIENT + ".common.GitHubRepositoryRulesetAnyOfConditions", "value: inline part of a ruleset"),
            Map.entry(CLIENT + ".common.GitHubRepositoryRulesetBypassActor", "value: embedded in a ruleset"),
            Map.entry(
                    CLIENT + ".common.GitHubRuleSuite",
                    "lookup only: the only operation is the get that Repository.ruleSuite makes"),
            Map.entry(
                    CLIENT + ".common.GitHubWebhookConfig",
                    "singleton: the delivery configuration of an app, organization or repository webhook"),
            Map.entry(
                    CLIENT + ".dependencygraph.GitHubCreateRepositorySnapshotResponse",
                    "value: response of the POST; there is no snapshot path"),
            Map.entry(CLIENT + ".dependencygraph.GitHubDependencyGraphDiffEntry", "value: inline diff item"),
            Map.entry(
                    CLIENT + ".dependencygraph.GitHubGenerateSbomReportResponse",
                    "value: response of the report request"),
            Map.entry(
                    CLIENT + ".deployments.GitHubEnvironmentProtectionRule",
                    "value: inline built-in rules of an environment"),
            Map.entry(CLIENT + ".gists.GitHubGistSimpleFile", "value: inline file of a gist; only raw_url"),
            Map.entry(
                    CLIENT + ".gitdatabase.GitHubBlob",
                    "lookup only: the only operation is the get that Repository.blob makes; git objects are immutable"),
            Map.entry(
                    CLIENT + ".gitdatabase.GitHubGitTag",
                    "lookup only: git tags are immutable; the SDK wraps get and create"),
            Map.entry(
                    CLIENT + ".gitdatabase.GitHubGitTree",
                    "lookup only: the only operation is the get that Repository.tree makes; git objects are immutable"),
            Map.entry(
                    CLIENT + ".gitignore.GitHubGitignoreTemplate",
                    "lookup only: the only operation is the get that Utilities.gitignoreTemplate makes"),
            Map.entry(
                    CLIENT + ".interactions.GitHubInteractionLimitResponse",
                    "singleton: repo singleton, GET, PUT and DELETE"),
            Map.entry(
                    CLIENT + ".issues.GitHubTimelineEvent",
                    "value: a sealed union of timeline events; no instance path of its own"),
            Map.entry(
                    CLIENT + ".licenses.GitHubLicense",
                    "lookup only: reference data; the only operation is the get that GitHubSdk.license makes"),
            Map.entry(CLIENT + ".licenses.GitHubLicenseContent", "singleton: repo singleton"),
            Map.entry(CLIENT + ".meta.GitHubApiOverview", "singleton: global singleton"),
            Map.entry(CLIENT + ".metrics.GitHubCloneTraffic", "value: statistic"),
            Map.entry(CLIENT + ".metrics.GitHubCommitActivity", "value: statistic"),
            Map.entry(CLIENT + ".metrics.GitHubCommunityProfile", "value: statistic"),
            Map.entry(CLIENT + ".metrics.GitHubContentTraffic", "value: statistic"),
            Map.entry(CLIENT + ".metrics.GitHubContributorActivity", "value: statistic"),
            Map.entry(CLIENT + ".metrics.GitHubParticipationStats", "value: statistic"),
            Map.entry(CLIENT + ".metrics.GitHubReferrerTraffic", "value: statistic"),
            Map.entry(CLIENT + ".metrics.GitHubViewTraffic", "value: statistic"),
            Map.entry(
                    CLIENT + ".organizations.GitHubOrgMembership",
                    "relation: a membership of a user, managed through Organization"),
            Map.entry(
                    CLIENT + ".pages.GitHubPageBuildStatus",
                    "value: response of POST pages/builds (URL and status, no id)"),
            Map.entry(CLIENT + ".pages.GitHubPagesSource", "value: inline part of page"),
            Map.entry(
                    CLIENT + ".pullrequests.GitHubPullRequestBranchUpdateResult",
                    "value: 202 response of update-branch"),
            Map.entry(
                    CLIENT + ".pullrequests.GitHubPullRequestMergeAsyncResult",
                    "lookup only: the status of an asynchronous merge; the only operation is the get that PullRequest.mergeAsyncResult makes"),
            Map.entry(
                    CLIENT + ".pullrequests.GitHubPullRequestReviewRequest",
                    "relation: a reviewer requested on a pull request; managed through PullRequest"),
            Map.entry(CLIENT + ".releases.GitHubReleaseNotesContent", "value: response of generate-notes"),
            Map.entry(CLIENT + ".repositories.GitHubCodeownersErrors", "singleton: repo singleton, read-only"),
            Map.entry(
                    CLIENT + ".repositories.GitHubContributor",
                    "value: a contributor of a repository; no instance path"),
            Map.entry(CLIENT + ".repositories.GitHubRepositoryActivity", "value: activity entry; no instance path"),
            Map.entry(
                    CLIENT + ".repositories.GitHubRepositoryRuleDetailed",
                    "value: a rule in force on a branch; rules have no path of their own"),
            Map.entry(CLIENT + ".secretscanning.GitHubSecretScanningLocation", "value: no instance path"),
            Map.entry(
                    CLIENT + ".securityadvisories.GitHubRepositoryAdvisoryCreditSummary",
                    "value: inline credit of an advisory"),
            Map.entry(
                    CLIENT + ".securityadvisories.GitHubRepositoryAdvisoryVulnerability",
                    "value: embedded in an advisory"),
            Map.entry(
                    CLIENT + ".teams.GitHubTeamMembership",
                    "relation: a membership of a user in a team, managed through Team"),
            Map.entry(
                    CLIENT + ".users.GitHubEmail",
                    "relation: an address of the signed-in account; managed through the account"),
            Map.entry(
                    CLIENT + ".users.GitHubSocialAccount",
                    "relation: a social account of the signed-in account; managed through the account"));

    private static final Map<String, Unmodelled> UNMODELLED = Map.ofEntries(
            Map.entry(
                    CLIENT + ".codequality.GitHubCodeQualityFinding",
                    new Unmodelled(Set.of("code-quality/get-finding"), null)),
            Map.entry(
                    CLIENT + ".codescanning.GitHubCodeScanningAnalysis",
                    new Unmodelled(Set.of("code-scanning/delete-analysis", "code-scanning/get-analysis"), null)),
            Map.entry(
                    CLIENT + ".codescanning.GitHubCodeScanningCodeqlDatabase",
                    new Unmodelled(
                            Set.of("code-scanning/delete-codeql-database", "code-scanning/get-codeql-database"), null)),
            Map.entry(
                    CLIENT + ".common.GitHubActionsSecret",
                    new Unmodelled(
                            Set.of(
                                    "actions/create-or-update-environment-secret",
                                    "actions/create-or-update-repo-secret",
                                    "actions/delete-environment-secret",
                                    "actions/delete-repo-secret",
                                    "actions/get-environment-secret",
                                    "actions/get-repo-secret",
                                    "agents/create-or-update-repo-secret",
                                    "agents/delete-repo-secret",
                                    "agents/get-repo-secret"),
                            null)),
            Map.entry(
                    CLIENT + ".common.GitHubHookDelivery",
                    new Unmodelled(
                            Set.of(
                                    "apps/get-webhook-delivery",
                                    "apps/redeliver-webhook-delivery",
                                    "orgs/get-webhook-delivery",
                                    "orgs/redeliver-webhook-delivery",
                                    "repos/get-webhook-delivery",
                                    "repos/redeliver-webhook-delivery"),
                            null)),
            Map.entry(
                    CLIENT + ".common.GitHubHookDeliveryItem",
                    new Unmodelled(
                            Set.of(
                                    "apps/get-webhook-delivery",
                                    "apps/redeliver-webhook-delivery",
                                    "orgs/get-webhook-delivery",
                                    "orgs/redeliver-webhook-delivery",
                                    "repos/get-webhook-delivery",
                                    "repos/redeliver-webhook-delivery"),
                            null)),
            Map.entry(CLIENT + ".common.GitHubLicenseSimple", new Unmodelled(Set.of("licenses/get"), null)),
            Map.entry(
                    CLIENT + ".common.GitHubOrganizationActionsSecret",
                    new Unmodelled(
                            Set.of(
                                    "actions/add-selected-repo-to-org-secret",
                                    "actions/create-or-update-org-secret",
                                    "actions/delete-org-secret",
                                    "actions/get-org-secret",
                                    "actions/list-selected-repos-for-org-secret",
                                    "actions/remove-selected-repo-from-org-secret",
                                    "actions/set-selected-repos-for-org-secret",
                                    "agents/add-selected-repo-to-org-secret",
                                    "agents/create-or-update-org-secret",
                                    "agents/delete-org-secret",
                                    "agents/get-org-secret",
                                    "agents/list-selected-repos-for-org-secret",
                                    "agents/remove-selected-repo-from-org-secret",
                                    "agents/set-selected-repos-for-org-secret"),
                            null)),
            Map.entry(
                    CLIENT + ".common.GitHubRuleSuiteListItem",
                    new Unmodelled(Set.of("repos/get-org-rule-suite", "repos/get-repo-rule-suite"), null)),
            Map.entry(
                    CLIENT + ".common.GitHubRulesetVersion",
                    new Unmodelled(Set.of("orgs/get-org-ruleset-version", "repos/get-repo-ruleset-version"), null)),
            Map.entry(
                    CLIENT + ".deployments.GitHubDeploymentStatus",
                    new Unmodelled(Set.of("repos/get-deployment-status"), null)),
            Map.entry(CLIENT + ".gists.GitHubGistCommit", new Unmodelled(Set.of(), "Gist")),
            Map.entry(CLIENT + ".issues.GitHubIssueEventForIssue", new Unmodelled(Set.of("issues/get-event"), null)),
            Map.entry(CLIENT + ".pages.GitHubPageBuild", new Unmodelled(Set.of("repos/get-pages-build"), null)),
            Map.entry(CLIENT + ".repositories.GitHubRepositoryTag", new Unmodelled(Set.of(), "Ref")),
            Map.entry(CLIENT + ".search.GitHubCodeSearchResultItem", new Unmodelled(Set.of(), "RepositoryFile")),
            Map.entry(CLIENT + ".search.GitHubCommitSearchResultItem", new Unmodelled(Set.of(), "Commit")),
            Map.entry(
                    CLIENT + ".securityadvisories.GitHubGlobalAdvisory",
                    new Unmodelled(Set.of("security-advisories/get-global-advisory"), null)),
            Map.entry(
                    CLIENT + ".securityadvisories.GitHubRepositoryAdvisoryComment",
                    new Unmodelled(
                            Set.of(
                                    "security-advisories/get-repository-advisory-comment",
                                    "security-advisories/update-repository-advisory-comment"),
                            null)));

    private static final Map<String, String> EXCEPTIONS = Map.of(
            "CombinedStatus.statuses", "GitHub has no lookup of one status, so the summary is all there is",
            "Organization.advisories", "GitHub's organization list does not name the repository an Advisory needs",
            "User.gpgKeys", KEYS,
            "User.signingKeys", KEYS,
            "User.sshKeys", KEYS);

    private static final Pattern KIND = Pattern.compile("(value|lookup only|relation|singleton|deprecated): .+");

    private static List<Class<?>> sdkClasses;
    private static Map<Class<?>, Class<?>> entities;
    private static Map<String, Set<String>> indexOperations;
    private static Map<String, Set<String>> nonGetOperations;

    @BeforeAll
    static void importClasses() throws IOException {
        indexOperations = readIndex(false);
        nonGetOperations = readIndex(true);
        final JavaClasses production = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages(SDK);
        sdkClasses = production.stream()
                .filter(type -> !type.getPackageName().startsWith(SDK + ".internal"))
                .map(JavaClass::reflect)
                .filter(type -> Modifier.isPublic(type.getModifiers()))
                .toList();
        entities = new HashMap<>(SUMMARIES);
        for (final Class<?> type : sdkClasses) {
            responseType(type).ifPresent(response -> {
                entities.putIfAbsent(response, type);
                if (response.isSealed()) {
                    Arrays.stream(response.getPermittedSubclasses())
                            .forEach(permitted -> entities.putIfAbsent(permitted, type));
                }
            });
        }
    }

    @Test
    void publicMethods_shouldNotReturnEntityRecords_whenNotAnException() {
        final List<String> leaks = new ArrayList<>();
        returnedRecords((method, recordType) -> {
            final Class<?> handle = entities.get(recordType);
            if (handle != null && !EXCEPTIONS.containsKey(key(method))) {
                leaks.add(key(method) + "() returns " + recordType.getSimpleName() + "; return "
                        + handle.getSimpleName());
            }
        });

        assertThat(leaks).isEmpty();
    }

    @Test
    void publicMethods_shouldReturnOnlyClassifiedRecords() {
        final Set<String> unclassified = new TreeSet<>();
        returnedRecords((method, recordType) -> {
            if (!entities.containsKey(recordType)
                    && !VALUES.containsKey(recordType.getName())
                    && !UNMODELLED.containsKey(recordType.getName())) {
                unclassified.add("classify " + recordType.getName() + " as an entity, a value or UNMODELLED");
            }
        });

        assertThat(unclassified).isEmpty();
    }

    @Test
    void exceptions_shouldListOnlyMethodsThatReturnEntities() {
        final Set<String> leaking = leakingMethods();

        assertThat(EXCEPTIONS.keySet()).allSatisfy(entry -> assertThat(leaking).contains(entry));
    }

    @Test
    void values_shouldListOnlyReturnedRecords() {
        final Set<String> returned = new TreeSet<>();
        returnedRecords((method, recordType) -> returned.add(recordType.getName()));

        assertThat(VALUES.keySet()).allSatisfy(value -> assertThat(returned).contains(value));
    }

    @Test
    void values_shouldBeInIndex() {
        final List<String> missing = VALUES.keySet().stream()
                .filter(value -> !indexOperations.containsKey(value))
                .sorted()
                .map(value -> value + " is not in the instance-operation index; run "
                        + "`python scripts/javagen_cli.py instance-index write` in github-api-internal")
                .toList();

        assertThat(missing).isEmpty();
    }

    @Test
    void values_shouldStateKind() {
        final List<String> unstated = VALUES.entrySet().stream()
                .filter(value -> !KIND.matcher(value.getValue()).matches())
                .map(Map.Entry::getKey)
                .sorted()
                .toList();

        assertThat(unstated).isEmpty();
    }

    @Test
    void values_shouldHaveOnlyOperationsTheirKindAllows() {
        final List<String> hidden = VALUES.entrySet().stream()
                .filter(value ->
                        !operationsBeyondKind(value.getKey(), value.getValue()).isEmpty())
                .map(value -> value.getKey() + " has operations "
                        + operationsBeyondKind(value.getKey(), value.getValue())
                        + "; move it to UNMODELLED or state its kind")
                .sorted()
                .toList();

        assertThat(hidden).isEmpty();
    }

    @Test
    void unmodelled_shouldBeInIndex() {
        final List<String> missing = UNMODELLED.keySet().stream()
                .filter(value -> !indexOperations.containsKey(value))
                .sorted()
                .map(value -> value + " is not in the instance-operation index; run "
                        + "`python scripts/javagen_cli.py instance-index write` in github-api-internal")
                .toList();

        assertThat(missing).isEmpty();
    }

    @Test
    void unmodelled_shouldMatchIndexOperations() {
        final List<String> mismatched = UNMODELLED.entrySet().stream()
                .filter(entry -> indexOperations.containsKey(entry.getKey()))
                .filter(entry -> !entry.getValue().operations().equals(indexOperations.get(entry.getKey())))
                .map(entry -> entry.getKey() + " lists "
                        + new TreeSet<>(entry.getValue().operations()) + " but the index has "
                        + indexOperations.get(entry.getKey()))
                .sorted()
                .toList();

        assertThat(mismatched).isEmpty();
    }

    @Test
    void unmodelled_shouldHaveOperations_whenNotSummary() {
        final List<String> empty = UNMODELLED.entrySet().stream()
                .filter(entry -> entry.getValue().summaryOf() == null)
                .filter(entry -> entry.getValue().operations().isEmpty())
                .map(Map.Entry::getKey)
                .sorted()
                .toList();

        assertThat(empty).isEmpty();
    }

    @Test
    void unmodelled_shouldNameSdkClasses_whenSummary() {
        final Set<String> names = sdkClasses.stream().map(Class::getSimpleName).collect(Collectors.toSet());

        final List<String> unknown = UNMODELLED.entrySet().stream()
                .filter(entry -> entry.getValue().summaryOf() != null)
                .filter(entry ->
                        !Arrays.stream(entry.getValue().summaryOf().split(", ")).allMatch(names::contains))
                .map(Map.Entry::getKey)
                .sorted()
                .toList();

        assertThat(unknown).isEmpty();
    }

    @Test
    void unmodelled_shouldNotBeEntities() {
        final Set<String> modelled =
                entities.keySet().stream().map(Class::getName).collect(Collectors.toSet());

        final List<String> stale = UNMODELLED.keySet().stream()
                .filter(modelled::contains)
                .sorted()
                .map(recordType -> "remove " + recordType + " from UNMODELLED")
                .toList();

        assertThat(stale).isEmpty();
    }

    @Test
    void unmodelled_shouldListOnlyReturnedRecords() {
        final Set<String> returned = new TreeSet<>();
        returnedRecords((method, recordType) -> returned.add(recordType.getName()));

        assertThat(UNMODELLED.keySet()).allSatisfy(value -> assertThat(returned).contains(value));
    }

    @Test
    void unmodelled_shouldNotOverlapValues() {
        final Set<String> overlap = new TreeSet<>(UNMODELLED.keySet());
        overlap.retainAll(VALUES.keySet());

        assertThat(overlap).isEmpty();
    }

    @Test
    void coverage_shouldListExactlyUnmodelledRecords() throws IOException {
        final String guide = Files.readString(Path.of("docs", "guide", "coverage.md"));
        final int start = guide.indexOf(COVERAGE_START);
        final int end = guide.indexOf(COVERAGE_END);
        assertThat(start).as("coverage marker %s", COVERAGE_START).isNotNegative();
        assertThat(end).as("coverage marker %s", COVERAGE_END).isNotNegative();
        final String listed = guide.substring(start + COVERAGE_START.length(), end);

        final List<String> records = listed.lines()
                .map(COVERAGE_RECORD::matcher)
                .filter(Matcher::find)
                .map(matcher -> matcher.group(1))
                .toList();

        final List<String> expected = UNMODELLED.keySet().stream()
                .map(name -> name.substring(name.lastIndexOf('.') + 1))
                .toList();
        assertThat(records).containsExactlyInAnyOrderElementsOf(expected);
    }

    @ParameterizedTest
    @MethodSource("handles")
    void handles_shouldThrowIllegalStateException_whenNotLoaded(final Object handle, final Set<String> identity) {
        final List<Method> accessors = loadedOnlyAccessors(handle.getClass(), identity);

        final List<String> notThrowing = accessors.stream()
                .filter(method -> !(invoke(method, handle) instanceof IllegalStateException))
                .map(Method::getName)
                .toList();

        assertSoftly(softly -> {
            softly.assertThat(accessors).isNotEmpty();
            softly.assertThat(Arrays.stream(handle.getClass().getMethods()).map(Method::getName))
                    .contains("find");
            softly.assertThat(notThrowing).isEmpty();
        });
    }

    static Stream<Arguments> handles() {
        final GitHubSdk sdk = GitHubSdk.of(mock(GitHub.class));
        final Repository repository = sdk.repository("octocat", "hello-world");
        final Organization organization = sdk.organization("octo-org");
        return Stream.of(
                Arguments.of(Internals.userHandle(sdk, "octocat"), Set.of("login")),
                Arguments.of(Internals.teamHandle(organization, "core"), Set.of("slug")),
                Arguments.of(Internals.labelHandle(repository, "bug"), Set.of("name")),
                Arguments.of(Internals.commitHandle(repository, "abc123"), Set.of("sha")),
                Arguments.of(Internals.jobHandle(repository, 4L), Set.of("id")),
                Arguments.of(repository, Set.of("owner", "name")),
                Arguments.of(organization, Set.of("login")));
    }

    private static Set<String> operationsBeyondKind(final String recordName, final String kind) {
        if (kind.startsWith("relation: ")) {
            return Set.of();
        }
        final Map<String, Set<String>> source = kind.startsWith("lookup only: ") ? nonGetOperations : indexOperations;
        return source.getOrDefault(recordName, Set.of());
    }

    private static Map<String, Set<String>> readIndex(final boolean nonGetOnly) throws IOException {
        final Map<String, Set<String>> operations = new HashMap<>();
        try (InputStream stream = HandleArchitectureTest.class.getResourceAsStream(INDEX)) {
            final JsonNode records = new ObjectMapper().readTree(stream).get("records");
            records.fields().forEachRemaining(entry -> {
                final Set<String> ids = new TreeSet<>();
                final JsonNode listed = entry.getValue().get("operations");
                listed.forEach(operation -> {
                    if (!nonGetOnly || !"GET".equals(operation.get("method").asText())) {
                        ids.add(operation.get("id").asText());
                    }
                });
                operations.put(entry.getKey(), ids);
            });
        }
        return operations;
    }

    private static void returnedRecords(final RecordVisitor visitor) {
        for (final Class<?> type : sdkClasses) {
            for (final Method method : type.getDeclaredMethods()) {
                if (isScanned(method)) {
                    clientRecords(method.getGenericReturnType())
                            .forEach(recordType -> visitor.visit(method, recordType));
                }
            }
        }
    }

    private static Set<String> leakingMethods() {
        final Set<String> leaking = new TreeSet<>();
        returnedRecords((method, recordType) -> {
            if (entities.containsKey(recordType)) {
                leaking.add(key(method));
            }
        });
        return leaking;
    }

    private static boolean isScanned(final Method method) {
        return Modifier.isPublic(method.getModifiers())
                && !method.isSynthetic()
                && !method.isBridge()
                && !(RESPONSE.equals(method.getName()) && method.getParameterCount() == 0);
    }

    private static Stream<Class<?>> clientRecords(final Type type) {
        return switch (type) {
            case final Class<?> plain when plain.isArray() -> clientRecords(plain.getComponentType());
            case final Class<?> plain -> isClientRecord(plain) ? Stream.of(plain) : Stream.empty();
            case final ParameterizedType generic ->
                Stream.concat(
                        clientRecords(generic.getRawType()),
                        Arrays.stream(generic.getActualTypeArguments()).flatMap(HandleArchitectureTest::clientRecords));
            case final GenericArrayType array -> clientRecords(array.getGenericComponentType());
            case final WildcardType wildcard ->
                Arrays.stream(wildcard.getUpperBounds()).flatMap(HandleArchitectureTest::clientRecords);
            default -> Stream.empty();
        };
    }

    private static boolean isClientRecord(final Class<?> type) {
        final String name = type.getSimpleName();
        return type.getPackageName().startsWith(CLIENT)
                && (type.isRecord() || type.isSealed())
                && !name.endsWith("Filter")
                && !name.endsWith("Payload");
    }

    private static Optional<Class<?>> responseType(final Class<?> type) {
        try {
            final Class<?> returned = type.getMethod(RESPONSE).getReturnType();
            return isClientRecord(returned) ? Optional.of(returned) : Optional.empty();
        } catch (final NoSuchMethodException e) {
            return Optional.empty();
        }
    }

    private static List<Method> loadedOnlyAccessors(final Class<?> type, final Set<String> identity) {
        return Arrays.stream(type.getDeclaredMethods())
                .filter(method -> Modifier.isPublic(method.getModifiers()) && !Modifier.isStatic(method.getModifiers()))
                .filter(method -> method.getParameterCount() == 0)
                .filter(method -> !Arrays.asList(method.getExceptionTypes()).contains(IOException.class))
                .filter(method -> !identity.contains(method.getName()))
                .filter(method -> !method.getReturnType().getPackageName().startsWith(SDK))
                .toList();
    }

    private static Throwable invoke(final Method method, final Object target) {
        try {
            method.invoke(target);
            return new AssertionError(method.getName() + " returned");
        } catch (final InvocationTargetException e) {
            return e.getCause();
        } catch (final IllegalAccessException e) {
            return e;
        }
    }

    private static String key(final Method method) {
        return method.getDeclaringClass().getSimpleName() + "." + method.getName();
    }

    private record Unmodelled(Set<String> operations, String summaryOf) {}

    @FunctionalInterface
    private interface RecordVisitor {

        void visit(Method method, Class<?> recordType);
    }
}
