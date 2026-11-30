package io.github.piotr_janczukowicz.github.sdk.account;

import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.delete;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.get;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.patch;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.post;
import static io.github.piotr_janczukowicz.github.sdk.wire.WireCall.put;
import static org.assertj.core.api.Assertions.assertThatCode;

import io.github.piotr_janczukowicz.github.api.packages.GitHubPackageType;
import io.github.piotr_janczukowicz.github.api.repositories.GitHubListRepositoriesForAuthenticatedUserFilter;
import io.github.piotr_janczukowicz.github.api.users.GitHubEmailVisibility;
import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.wire.WireCall;
import io.github.piotr_janczukowicz.github.sdk.wire.WireSweep;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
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
                get("Me.profile()", "/user", sdk -> sdk.me().profile()),
                patch(
                        "Me.update().send()",
                        "/user",
                        sdk -> sdk.me().update().name("Octo").send()),
                get(
                        "Me.repositories()",
                        "/user/repos",
                        sdk -> sdk.me().repositories().toList()),
                get(
                        "Me.repositories(filter)",
                        "/user/repos",
                        sdk -> sdk.me()
                                .repositories(GitHubListRepositoriesForAuthenticatedUserFilter.empty())
                                .toList()),
                get("Me.emails()", "/user/emails", sdk -> sdk.me().emails().toList()),
                post("Me.addEmail(address)", "/user/emails", sdk -> sdk.me().addEmail("octo@example.com")),
                delete(
                        "Me.removeEmail(address)",
                        "/user/emails",
                        sdk -> sdk.me().removeEmail("octo@example.com")),
                patch(
                        "Me.updateEmailVisibility(visibility)",
                        "/user/email/visibility",
                        sdk -> sdk.me().updateEmailVisibility(GitHubEmailVisibility.PRIVATE)),
                get("Me.sshKeys()", "/user/keys", sdk -> sdk.me().sshKeys().toList()),
                get("Me.sshKey(id)", SSH_KEY, sdk -> sdk.me().sshKey(41L)),
                post("Me.addSshKey(title, key)", "/user/keys", sdk -> sdk.me().addSshKey("laptop", "ssh-ed25519 AAAA")),
                get("Me.gpgKeys()", "/user/gpg_keys", sdk -> sdk.me().gpgKeys().toList()),
                get("Me.gpgKey(id)", GPG_KEY, sdk -> sdk.me().gpgKey(41L)),
                post(
                        "Me.addGpgKey(armoredPublicKey)",
                        "/user/gpg_keys",
                        sdk -> sdk.me().addGpgKey("-----BEGIN-----")),
                post(
                        "Me.addGpgKey(name, armoredPublicKey)",
                        "/user/gpg_keys",
                        sdk -> sdk.me().addGpgKey("laptop", "-----BEGIN-----")),
                get(
                        "Me.signingKeys()",
                        "/user/ssh_signing_keys",
                        sdk -> sdk.me().signingKeys().toList()),
                get("Me.signingKey(id)", SIGNING_KEY, sdk -> sdk.me().signingKey(41L)),
                post(
                        "Me.addSigningKey(title, key)",
                        "/user/ssh_signing_keys",
                        sdk -> sdk.me().addSigningKey("laptop", "ssh-ed25519 AAAA")),
                get(
                        "Me.followers()",
                        "/user/followers",
                        sdk -> sdk.me().followers().toList()),
                get(
                        "Me.following()",
                        "/user/following",
                        sdk -> sdk.me().following().toList()),
                get(
                        "Me.isFollowing(login)",
                        "/user/following/hubot",
                        sdk -> sdk.me().isFollowing("hubot")),
                put("Me.follow(login)", "/user/following/hubot", sdk -> sdk.me().follow("hubot")),
                delete(
                        "Me.unfollow(login)",
                        "/user/following/hubot",
                        sdk -> sdk.me().unfollow("hubot")),
                get("Me.blocked()", "/user/blocks", sdk -> sdk.me().blocked().toList()),
                get("Me.isBlocked(login)", "/user/blocks/hubot", sdk -> sdk.me().isBlocked("hubot")),
                put("Me.block(login)", "/user/blocks/hubot", sdk -> sdk.me().block("hubot")),
                delete(
                        "Me.unblock(login)",
                        "/user/blocks/hubot",
                        sdk -> sdk.me().unblock("hubot")),
                get(
                        "Me.socialAccounts()",
                        "/user/social_accounts",
                        sdk -> sdk.me().socialAccounts().toList()),
                post(
                        "Me.addSocialAccounts(urls)",
                        "/user/social_accounts",
                        sdk -> sdk.me().addSocialAccounts("https://example.social/@octocat")),
                delete(
                        "Me.removeSocialAccounts(urls)",
                        "/user/social_accounts",
                        sdk -> sdk.me().removeSocialAccounts("https://example.social/@octocat")),
                get(
                        "Me.registryPackages(type)",
                        "/user/packages",
                        sdk -> sdk.me()
                                .registryPackages(GitHubPackageType.CONTAINER)
                                .toList()),
                get(
                        "Me.registryPackage(type, name)",
                        "/user/packages/container/hello-image",
                        sdk -> sdk.me().registryPackage(GitHubPackageType.CONTAINER, "hello-image")),
                get(
                        "Me.marketplaceSubscriptions()",
                        "/user/marketplace_purchases",
                        sdk -> sdk.me().marketplaceSubscriptions().toList()),
                get("SshKey.refresh()", SSH_KEY, sdk -> sshKey(sdk).refresh()),
                delete("SshKey.delete()", SSH_KEY, sdk -> sshKey(sdk).delete()),
                get("GpgKey.refresh()", GPG_KEY, sdk -> gpgKey(sdk).refresh()),
                delete("GpgKey.delete()", GPG_KEY, sdk -> gpgKey(sdk).delete()),
                get("SigningKey.refresh()", SIGNING_KEY, sdk -> signingKey(sdk).refresh()),
                delete(
                        "SigningKey.delete()",
                        SIGNING_KEY,
                        sdk -> signingKey(sdk).delete()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) {
        assertThatCode(() -> WireSweep.run(HTTP, call)).doesNotThrowAnyException();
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
