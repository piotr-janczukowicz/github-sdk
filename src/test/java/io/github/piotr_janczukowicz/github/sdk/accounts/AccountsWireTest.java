package io.github.piotr_janczukowicz.github.sdk.accounts;

import static io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall.call;
import static io.github.piotr_janczukowicz.http.HttpMethod.DELETE;
import static io.github.piotr_janczukowicz.http.HttpMethod.GET;
import static io.github.piotr_janczukowicz.http.HttpMethod.PATCH;
import static io.github.piotr_janczukowicz.http.HttpMethod.POST;
import static io.github.piotr_janczukowicz.http.HttpMethod.PUT;

import io.github.piotr_janczukowicz.github.api.packages.GitHubPackageType;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubListRepositoriesForAuthenticatedUserFilter;
import io.github.piotr_janczukowicz.github.api.users.GitHubEmailVisibility;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.fixtures.AccountsFixtures;
import io.github.piotr_janczukowicz.github.sdk.fixtures.WireCall;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@IntegrationTest
class AccountsWireTest {

    private static final String SSH_KEY = "/user/keys/41";
    private static final String GPG_KEY = "/user/gpg_keys/41";
    private static final String SIGNING_KEY = "/user/ssh_signing_keys/41";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                call("Me.profile()", GET, "/user", sdk -> sdk.me().profile()),
                call(
                        "Me.update().send()",
                        PATCH,
                        "/user",
                        sdk -> sdk.me().update().name("Octo").send()),
                call(
                        "Me.repositories()",
                        GET,
                        "/user/repos",
                        sdk -> sdk.me().repositories().toList()),
                call(
                        "Me.repositories(filter)",
                        GET,
                        "/user/repos",
                        sdk -> sdk.me()
                                .repositories(GitHubListRepositoriesForAuthenticatedUserFilter.empty())
                                .toList()),
                call(
                        "Me.emails()",
                        GET,
                        "/user/emails",
                        sdk -> sdk.me().emails().toList()),
                call(
                        "Me.addEmail(address)",
                        POST,
                        "/user/emails",
                        sdk -> sdk.me().addEmail("octo@example.com")),
                call(
                        "Me.removeEmail(address)",
                        DELETE,
                        "/user/emails",
                        sdk -> sdk.me().removeEmail("octo@example.com")),
                call(
                        "Me.updateEmailVisibility(visibility)",
                        PATCH,
                        "/user/email/visibility",
                        sdk -> sdk.me().updateEmailVisibility(GitHubEmailVisibility.PRIVATE)),
                call(
                        "Me.sshKeys()",
                        GET,
                        "/user/keys",
                        sdk -> sdk.me().sshKeys().toList()),
                call("Me.sshKey(id)", GET, SSH_KEY, sdk -> sdk.me().sshKey(41L)),
                call(
                        "Me.addSshKey(title, key)",
                        POST,
                        "/user/keys",
                        sdk -> sdk.me().addSshKey("laptop", "ssh-ed25519 AAAA")),
                call(
                        "Me.gpgKeys()",
                        GET,
                        "/user/gpg_keys",
                        sdk -> sdk.me().gpgKeys().toList()),
                call("Me.gpgKey(id)", GET, GPG_KEY, sdk -> sdk.me().gpgKey(41L)),
                call(
                        "Me.addGpgKey(armoredPublicKey)",
                        POST,
                        "/user/gpg_keys",
                        sdk -> sdk.me().addGpgKey("-----BEGIN-----")),
                call(
                        "Me.addGpgKey(name, armoredPublicKey)",
                        POST,
                        "/user/gpg_keys",
                        sdk -> sdk.me().addGpgKey("laptop", "-----BEGIN-----")),
                call(
                        "Me.signingKeys()",
                        GET,
                        "/user/ssh_signing_keys",
                        sdk -> sdk.me().signingKeys().toList()),
                call("Me.signingKey(id)", GET, SIGNING_KEY, sdk -> sdk.me().signingKey(41L)),
                call(
                        "Me.addSigningKey(title, key)",
                        POST,
                        "/user/ssh_signing_keys",
                        sdk -> sdk.me().addSigningKey("laptop", "ssh-ed25519 AAAA")),
                call(
                        "Me.followers()",
                        GET,
                        "/user/followers",
                        sdk -> sdk.me().followers().toList()),
                call(
                        "Me.following()",
                        GET,
                        "/user/following",
                        sdk -> sdk.me().following().toList()),
                call(
                        "Me.isFollowing(login)",
                        GET,
                        "/user/following/hubot",
                        sdk -> sdk.me().isFollowing("hubot")),
                call(
                        "Me.follow(login)",
                        PUT,
                        "/user/following/hubot",
                        sdk -> sdk.me().follow("hubot")),
                call(
                        "Me.unfollow(login)",
                        DELETE,
                        "/user/following/hubot",
                        sdk -> sdk.me().unfollow("hubot")),
                call(
                        "Me.blocked()",
                        GET,
                        "/user/blocks",
                        sdk -> sdk.me().blocked().toList()),
                call(
                        "Me.isBlocked(login)",
                        GET,
                        "/user/blocks/hubot",
                        sdk -> sdk.me().isBlocked("hubot")),
                call(
                        "Me.block(login)",
                        PUT,
                        "/user/blocks/hubot",
                        sdk -> sdk.me().block("hubot")),
                call(
                        "Me.unblock(login)",
                        DELETE,
                        "/user/blocks/hubot",
                        sdk -> sdk.me().unblock("hubot")),
                call(
                        "Me.socialAccounts()",
                        GET,
                        "/user/social_accounts",
                        sdk -> sdk.me().socialAccounts().toList()),
                call(
                        "Me.addSocialAccounts(urls)",
                        POST,
                        "/user/social_accounts",
                        sdk -> sdk.me().addSocialAccounts(List.of("https://example.social/@octocat"))),
                call(
                        "Me.removeSocialAccounts(urls)",
                        DELETE,
                        "/user/social_accounts",
                        sdk -> sdk.me().removeSocialAccounts(List.of("https://example.social/@octocat"))),
                call(
                        "Me.registryPackages(type)",
                        GET,
                        "/user/packages",
                        sdk -> sdk.me()
                                .registryPackages(GitHubPackageType.CONTAINER)
                                .toList()),
                call(
                        "Me.registryPackage(type, name)",
                        GET,
                        "/user/packages/container/hello-image",
                        sdk -> sdk.me().registryPackage(GitHubPackageType.CONTAINER, "hello-image")),
                call(
                        "Me.marketplaceSubscriptions()",
                        GET,
                        "/user/marketplace_purchases",
                        sdk -> sdk.me().marketplaceSubscriptions().toList()),
                call("SshKey.refresh()", GET, SSH_KEY, sdk -> sshKey(sdk).refresh()),
                call("SshKey.delete()", DELETE, SSH_KEY, sdk -> sshKey(sdk).delete()),
                call("GpgKey.refresh()", GET, GPG_KEY, sdk -> gpgKey(sdk).refresh()),
                call("GpgKey.delete()", DELETE, GPG_KEY, sdk -> gpgKey(sdk).delete()),
                call(
                        "SigningKey.refresh()",
                        GET,
                        SIGNING_KEY,
                        sdk -> signingKey(sdk).refresh()),
                call(
                        "SigningKey.delete()",
                        DELETE,
                        SIGNING_KEY,
                        sdk -> signingKey(sdk).delete()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheWire_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        call.reach(HTTP);
    }

    private static SshKey sshKey(final GitHubSdk sdk) {
        return new SshKey(sdk, AccountsFixtures.sshKey());
    }

    private static GpgKey gpgKey(final GitHubSdk sdk) {
        return new GpgKey(sdk, AccountsFixtures.gpgKey());
    }

    private static SigningKey signingKey(final GitHubSdk sdk) {
        return new SigningKey(sdk, AccountsFixtures.signingKey());
    }
}
