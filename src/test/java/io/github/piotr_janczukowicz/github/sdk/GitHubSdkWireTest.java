package io.github.piotr_janczukowicz.github.sdk;

import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.delete;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.get;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.patch;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.post;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.put;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireTarget.REPO;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireTarget.repository;
import static org.assertj.core.api.Assertions.assertThatCode;

import io.github.piotr_janczukowicz.github.api.activity.GitHubListNotificationsForAuthenticatedUserFilter;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubCreateRepositoryForAuthenticatedUserPayloadBuilder;
import io.github.piotr_janczukowicz.github.api.securityadvisories.GitHubListGlobalAdvisoriesFilter;
import io.github.piotr_janczukowicz.github.sdk.apps.App;
import io.github.piotr_janczukowicz.github.sdk.apps.Installation;
import io.github.piotr_janczukowicz.github.sdk.notifications.Notification;
import io.github.piotr_janczukowicz.github.sdk.wire.WireCall;
import io.github.piotr_janczukowicz.github.sdk.wire.WireSweep;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@IntegrationTest
class GitHubSdkWireTest {

    private static final String INSTALLATION = "/app/installations/81";
    private static final String THREAD = "/notifications/threads/5005";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                post(
                        "GitHubSdk.createRepository(payload)",
                        "/user/repos",
                        sdk -> sdk.createRepository(GitHubCreateRepositoryForAuthenticatedUserPayloadBuilder.builder()
                                .name("new-repo")
                                .build())),
                get("GitHubSdk.user(login)", "/users/octocat", sdk -> sdk.user("octocat")),
                get("GitHubSdk.gist(id)", "/gists/aa5a315d", sdk -> sdk.gist("aa5a315d")),
                get("GitHubSdk.gists()", "/gists", sdk -> sdk.gists().toList()),
                get(
                        "GitHubSdk.publicGists()",
                        "/gists/public",
                        sdk -> sdk.publicGists().toList()),
                get(
                        "GitHubSdk.starredGists()",
                        "/gists/starred",
                        sdk -> sdk.starredGists().toList()),
                post(
                        "GitHubSdk.newGist().send()",
                        "/gists",
                        sdk -> sdk.newGist().file("a.txt", "text").send()),
                get(
                        "GitHubSdk.notifications()",
                        "/notifications",
                        sdk -> sdk.notifications().toList()),
                get(
                        "GitHubSdk.notifications(filter)",
                        "/notifications",
                        sdk -> sdk.notifications(GitHubListNotificationsForAuthenticatedUserFilter.empty())
                                .toList()),
                get("GitHubSdk.notification(id)", THREAD, sdk -> sdk.notification("5005")),
                put("GitHubSdk.markNotificationsRead()", "/notifications", GitHubSdk::markNotificationsRead),
                get("GitHubSdk.licenses()", "/licenses", sdk -> sdk.licenses().toList()),
                get("GitHubSdk.license(key)", "/licenses/mit", sdk -> sdk.license("mit")),
                get(
                        "GitHubSdk.publicEvents()",
                        "/events",
                        sdk -> sdk.publicEvents().toList()),
                get(
                        "GitHubSdk.globalAdvisories()",
                        "/advisories",
                        sdk -> sdk.globalAdvisories().toList()),
                get(
                        "GitHubSdk.globalAdvisories(filter)",
                        "/advisories",
                        sdk -> sdk.globalAdvisories(GitHubListGlobalAdvisoriesFilter.empty())
                                .toList()),
                get(
                        "GitHubSdk.globalAdvisory(ghsaId)",
                        "/advisories/GHSA-aaaa-bbbb-cccc",
                        sdk -> sdk.globalAdvisory("GHSA-aaaa-bbbb-cccc")),
                get("GitHubSdk.app()", "/app", GitHubSdk::app),
                get("GitHubSdk.app(slug)", "/apps/octo-app", sdk -> sdk.app("octo-app")),
                get("GitHubSdk.rateLimit()", "/rate_limit", GitHubSdk::rateLimit),
                get("Utilities.zen()", "/zen", sdk -> sdk.utilities().zen()),
                get("Utilities.overview()", "/meta", sdk -> sdk.utilities().overview()),
                get("Utilities.emojis()", "/emojis", sdk -> sdk.utilities().emojis()),
                post(
                        "Utilities.renderMarkdown(text)",
                        "/markdown",
                        sdk -> sdk.utilities().renderMarkdown("# Title")),
                post(
                        "Utilities.renderMarkdown(text, context)",
                        "/markdown",
                        sdk -> sdk.utilities().renderMarkdown("# Title", repository(sdk))),
                get(
                        "Utilities.gitignoreTemplates()",
                        "/gitignore/templates",
                        sdk -> sdk.utilities().gitignoreTemplates()),
                get(
                        "Utilities.gitignoreTemplate(name)",
                        "/gitignore/templates/Java",
                        sdk -> sdk.utilities().gitignoreTemplate("Java")),
                get(
                        "Search.issues(query)",
                        "/search/issues",
                        sdk -> sdk.search().issues("is:open").toList()),
                get(
                        "Search.repositories(query)",
                        "/search/repositories",
                        sdk -> sdk.search().repositories("sdk").toList()),
                get(
                        "Search.users(query)",
                        "/search/users",
                        sdk -> sdk.search().users("octo").toList()),
                get(
                        "Search.code(query)",
                        "/search/code",
                        sdk -> sdk.search()
                                .code("addClass repo:" + "octocat/hello-world")
                                .toList()),
                get(
                        "Search.commits(query)",
                        "/search/commits",
                        sdk -> sdk.search().commits("fix").toList()),
                get(
                        "Marketplace.plans()",
                        "/marketplace_listing/plans",
                        sdk -> sdk.marketplace().plans().toList()),
                get(
                        "Marketplace.accounts(planId)",
                        "/marketplace_listing/plans/5/accounts",
                        sdk -> sdk.marketplace().accounts(5L).toList()),
                get(
                        "Marketplace.purchase(accountId)",
                        "/marketplace_listing/accounts/6",
                        sdk -> sdk.marketplace().purchase(6L)),
                get("App.refresh()", "/apps/octo-app", sdk -> app(sdk).refresh()),
                get(
                        "App.installations()",
                        "/app/installations",
                        sdk -> app(sdk).installations().toList()),
                get("App.installation(id)", INSTALLATION, sdk -> app(sdk).installation(81L)),
                get(
                        "App.organizationInstallation(login)",
                        "/orgs/acme/installation",
                        sdk -> app(sdk).organizationInstallation("acme")),
                get(
                        "App.repositoryInstallation(repository)",
                        REPO + "/installation",
                        sdk -> app(sdk).repositoryInstallation(repository(sdk))),
                get(
                        "App.userInstallation(login)",
                        "/users/octocat/installation",
                        sdk -> app(sdk).userInstallation("octocat")),
                get(
                        "App.installationRequests()",
                        "/app/installation-requests",
                        sdk -> app(sdk).installationRequests().toList()),
                get("App.webhookConfig()", "/app/hook/config", sdk -> app(sdk).webhookConfig()),
                get(
                        "App.webhookDeliveries()",
                        "/app/hook/deliveries",
                        sdk -> app(sdk).webhookDeliveries().toList()),
                get("App.webhookDelivery(id)", "/app/hook/deliveries/9", sdk -> app(sdk).webhookDelivery(9L)),
                post("App.redeliver(id)", "/app/hook/deliveries/9/attempts", sdk -> app(sdk).redeliver(9L)),
                get(
                        "Installation.refresh()",
                        INSTALLATION,
                        sdk -> installation(sdk).refresh()),
                put(
                        "Installation.suspend()",
                        INSTALLATION + "/suspended",
                        sdk -> installation(sdk).suspend()),
                delete(
                        "Installation.unsuspend()",
                        INSTALLATION + "/suspended",
                        sdk -> installation(sdk).unsuspend()),
                delete(
                        "Installation.delete()",
                        INSTALLATION,
                        sdk -> installation(sdk).delete()),
                post(
                        "Installation.createAccessToken()",
                        INSTALLATION + "/access_tokens",
                        sdk -> installation(sdk).createAccessToken()),
                post(
                        "Installation.createAccessToken(repositoryNames)",
                        INSTALLATION + "/access_tokens",
                        sdk -> installation(sdk).createAccessToken(List.of("hello-world"))),
                get("Notification.refresh()", THREAD, sdk -> notification(sdk).refresh()),
                patch(
                        "Notification.markRead()",
                        THREAD,
                        sdk -> notification(sdk).markRead()),
                delete(
                        "Notification.markDone()",
                        THREAD,
                        sdk -> notification(sdk).markDone()),
                get(
                        "Notification.subscription()",
                        THREAD + "/subscription",
                        sdk -> notification(sdk).subscription()),
                put(
                        "Notification.subscribe()",
                        THREAD + "/subscription",
                        sdk -> notification(sdk).subscribe()),
                put(
                        "Notification.ignore()",
                        THREAD + "/subscription",
                        sdk -> notification(sdk).ignore()),
                delete(
                        "Notification.unsubscribe()",
                        THREAD + "/subscription",
                        sdk -> notification(sdk).unsubscribe()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) {
        assertThatCode(() -> WireSweep.run(HTTP, call)).doesNotThrowAnyException();
    }

    private static App app(final GitHubSdk sdk) {
        return new App(sdk, SdkFixtures.integration());
    }

    private static Installation installation(final GitHubSdk sdk) {
        return new Installation(sdk, SdkFixtures.installation());
    }

    private static Notification notification(final GitHubSdk sdk) {
        return new Notification(sdk, SdkFixtures.thread());
    }
}
