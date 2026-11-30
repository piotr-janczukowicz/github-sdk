package io.github.piotr_janczukowicz.github.sdk;

import static io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall.REPO;
import static io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall.call;
import static io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall.repository;
import static io.github.piotr_janczukowicz.http.HttpMethod.DELETE;
import static io.github.piotr_janczukowicz.http.HttpMethod.GET;
import static io.github.piotr_janczukowicz.http.HttpMethod.PATCH;
import static io.github.piotr_janczukowicz.http.HttpMethod.POST;
import static io.github.piotr_janczukowicz.http.HttpMethod.PUT;

import io.github.piotr_janczukowicz.github.api.activity.GitHubListNotificationsForAuthenticatedUserFilter;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubCreateForAuthenticatedUserPayload;
import io.github.piotr_janczukowicz.github.api.securityadvisories.GitHubListGlobalAdvisoriesFilter;
import io.github.piotr_janczukowicz.github.sdk.apps.App;
import io.github.piotr_janczukowicz.github.sdk.apps.Installation;
import io.github.piotr_janczukowicz.github.sdk.fixtures.AppFixtures;
import io.github.piotr_janczukowicz.github.sdk.fixtures.NotificationFixtures;
import io.github.piotr_janczukowicz.github.sdk.fixtures.Payloads;
import io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall;
import io.github.piotr_janczukowicz.github.sdk.notifications.Notification;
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
                call("GitHubSdk.currentUser()", GET, "/user", sdk -> sdk.currentUser()),
                call(
                        "GitHubSdk.createRepository(payload)",
                        POST,
                        "/user/repos",
                        sdk -> sdk.createRepository(
                                Payloads.of(GitHubCreateForAuthenticatedUserPayload.class, "new-repo"))),
                call("GitHubSdk.user(login)", GET, "/users/octocat", sdk -> sdk.user("octocat")),
                call("GitHubSdk.organization(login)", GET, "/orgs/acme", sdk -> sdk.organization("acme")),
                call("GitHubSdk.gist(id)", GET, "/gists/aa5a315d", sdk -> sdk.gist("aa5a315d")),
                call("GitHubSdk.gists()", GET, "/gists", sdk -> sdk.gists().toList()),
                call(
                        "GitHubSdk.publicGists()",
                        GET,
                        "/gists/public",
                        sdk -> sdk.publicGists().toList()),
                call(
                        "GitHubSdk.starredGists()",
                        GET,
                        "/gists/starred",
                        sdk -> sdk.starredGists().toList()),
                call(
                        "GitHubSdk.createGist().send()",
                        POST,
                        "/gists",
                        sdk -> sdk.createGist().file("a.txt", "text").send()),
                call(
                        "GitHubSdk.notifications()",
                        GET,
                        "/notifications",
                        sdk -> sdk.notifications().toList()),
                call(
                        "GitHubSdk.notifications(filter)",
                        GET,
                        "/notifications",
                        sdk -> sdk.notifications(GitHubListNotificationsForAuthenticatedUserFilter.empty())
                                .toList()),
                call("GitHubSdk.notification(id)", GET, THREAD, sdk -> sdk.notification("5005")),
                call("GitHubSdk.markNotificationsRead()", PUT, "/notifications", sdk -> sdk.markNotificationsRead()),
                call(
                        "GitHubSdk.licenses()",
                        GET,
                        "/licenses",
                        sdk -> sdk.licenses().toList()),
                call("GitHubSdk.license(key)", GET, "/licenses/mit", sdk -> sdk.license("mit")),
                call(
                        "GitHubSdk.publicEvents()",
                        GET,
                        "/events",
                        sdk -> sdk.publicEvents().toList()),
                call(
                        "GitHubSdk.globalAdvisories()",
                        GET,
                        "/advisories",
                        sdk -> sdk.globalAdvisories().toList()),
                call(
                        "GitHubSdk.globalAdvisories(filter)",
                        GET,
                        "/advisories",
                        sdk -> sdk.globalAdvisories(GitHubListGlobalAdvisoriesFilter.empty())
                                .toList()),
                call(
                        "GitHubSdk.globalAdvisory(ghsaId)",
                        GET,
                        "/advisories/GHSA-aaaa-bbbb-cccc",
                        sdk -> sdk.globalAdvisory("GHSA-aaaa-bbbb-cccc")),
                call("GitHubSdk.app()", GET, "/app", sdk -> sdk.app()),
                call("GitHubSdk.app(slug)", GET, "/apps/octo-app", sdk -> sdk.app("octo-app")),
                call("GitHubSdk.rateLimit()", GET, "/rate_limit", sdk -> sdk.rateLimit()),
                call("Utilities.zen()", GET, "/zen", sdk -> sdk.utilities().zen()),
                call(
                        "Utilities.overview()",
                        GET,
                        "/meta",
                        sdk -> sdk.utilities().overview()),
                call(
                        "Utilities.emojis()",
                        GET,
                        "/emojis",
                        sdk -> sdk.utilities().emojis()),
                call(
                        "Utilities.renderMarkdown(text)",
                        POST,
                        "/markdown",
                        sdk -> sdk.utilities().renderMarkdown("# Title")),
                call(
                        "Utilities.renderMarkdown(text, context)",
                        POST,
                        "/markdown",
                        sdk -> sdk.utilities().renderMarkdown("# Title", repository(sdk))),
                call(
                        "Utilities.gitignoreTemplates()",
                        GET,
                        "/gitignore/templates",
                        sdk -> sdk.utilities().gitignoreTemplates()),
                call(
                        "Utilities.gitignoreTemplate(name)",
                        GET,
                        "/gitignore/templates/Java",
                        sdk -> sdk.utilities().gitignoreTemplate("Java")),
                call(
                        "Search.issues(query)",
                        GET,
                        "/search/issues",
                        sdk -> sdk.search().issues("is:open").toList()),
                call(
                        "Search.repositories(query)",
                        GET,
                        "/search/repositories",
                        sdk -> sdk.search().repositories("sdk").toList()),
                call(
                        "Search.users(query)",
                        GET,
                        "/search/users",
                        sdk -> sdk.search().users("octo").toList()),
                call(
                        "Search.code(query)",
                        GET,
                        "/search/code",
                        sdk -> sdk.search()
                                .code("addClass repo:" + "octocat/hello-world")
                                .toList()),
                call(
                        "Search.commits(query)",
                        GET,
                        "/search/commits",
                        sdk -> sdk.search().commits("fix").toList()),
                call(
                        "Marketplace.plans()",
                        GET,
                        "/marketplace_listing/plans",
                        sdk -> sdk.marketplace().plans().toList()),
                call(
                        "Marketplace.accounts(planId)",
                        GET,
                        "/marketplace_listing/plans/5/accounts",
                        sdk -> sdk.marketplace().accounts(5L).toList()),
                call(
                        "Marketplace.purchase(accountId)",
                        GET,
                        "/marketplace_listing/accounts/6",
                        sdk -> sdk.marketplace().purchase(6L)),
                call("App.refresh()", GET, "/apps/octo-app", sdk -> app(sdk).refresh()),
                call(
                        "App.installations()",
                        GET,
                        "/app/installations",
                        sdk -> app(sdk).installations().toList()),
                call("App.installation(id)", GET, INSTALLATION, sdk -> app(sdk).installation(81L)),
                call(
                        "App.organizationInstallation(login)",
                        GET,
                        "/orgs/acme/installation",
                        sdk -> app(sdk).organizationInstallation("acme")),
                call(
                        "App.repositoryInstallation(repository)",
                        GET,
                        REPO + "/installation",
                        sdk -> app(sdk).repositoryInstallation(repository(sdk))),
                call(
                        "App.userInstallation(login)",
                        GET,
                        "/users/octocat/installation",
                        sdk -> app(sdk).userInstallation("octocat")),
                call(
                        "App.installationRequests()",
                        GET,
                        "/app/installation-requests",
                        sdk -> app(sdk).installationRequests().toList()),
                call("App.webhookConfig()", GET, "/app/hook/config", sdk -> app(sdk).webhookConfig()),
                call(
                        "App.webhookDeliveries()",
                        GET,
                        "/app/hook/deliveries",
                        sdk -> app(sdk).webhookDeliveries().toList()),
                call("App.webhookDelivery(id)", GET, "/app/hook/deliveries/9", sdk -> app(sdk).webhookDelivery(9L)),
                call("App.redeliver(id)", POST, "/app/hook/deliveries/9/attempts", sdk -> app(sdk).redeliver(9L)),
                call(
                        "Installation.refresh()",
                        GET,
                        INSTALLATION,
                        sdk -> installation(sdk).refresh()),
                call(
                        "Installation.suspend()",
                        PUT,
                        INSTALLATION + "/suspended",
                        sdk -> installation(sdk).suspend()),
                call(
                        "Installation.unsuspend()",
                        DELETE,
                        INSTALLATION + "/suspended",
                        sdk -> installation(sdk).unsuspend()),
                call(
                        "Installation.delete()",
                        DELETE,
                        INSTALLATION,
                        sdk -> installation(sdk).delete()),
                call(
                        "Installation.accessToken()",
                        POST,
                        INSTALLATION + "/access_tokens",
                        sdk -> installation(sdk).accessToken()),
                call(
                        "Installation.accessToken(repositoryNames)",
                        POST,
                        INSTALLATION + "/access_tokens",
                        sdk -> installation(sdk).accessToken(List.of("hello-world"))),
                call(
                        "Notification.refresh()",
                        GET,
                        THREAD,
                        sdk -> notification(sdk).refresh()),
                call(
                        "Notification.markRead()",
                        PATCH,
                        THREAD,
                        sdk -> notification(sdk).markRead()),
                call(
                        "Notification.markDone()",
                        DELETE,
                        THREAD,
                        sdk -> notification(sdk).markDone()),
                call(
                        "Notification.subscription()",
                        GET,
                        THREAD + "/subscription",
                        sdk -> notification(sdk).subscription()),
                call(
                        "Notification.subscribe()",
                        PUT,
                        THREAD + "/subscription",
                        sdk -> notification(sdk).subscribe()),
                call(
                        "Notification.ignore()",
                        PUT,
                        THREAD + "/subscription",
                        sdk -> notification(sdk).ignore()),
                call(
                        "Notification.unsubscribe()",
                        DELETE,
                        THREAD + "/subscription",
                        sdk -> notification(sdk).unsubscribe()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheWire_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        call.reach(HTTP);
    }

    private static App app(final GitHubSdk sdk) {
        return new App(sdk, AppFixtures.integration());
    }

    private static Installation installation(final GitHubSdk sdk) {
        return new Installation(sdk, AppFixtures.installation());
    }

    private static Notification notification(final GitHubSdk sdk) {
        return new Notification(sdk, NotificationFixtures.thread());
    }
}
