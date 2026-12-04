package io.github.piotr_janczukowicz.github.sdk.deploykeys;

import io.github.piotr_janczukowicz.github.api.deploykeys.GitHubDeployKey;
import io.github.piotr_janczukowicz.github.api.deploykeys.GitHubDeployKeyBuilder;
import java.time.Instant;

final class DeployKeysFixtures {

    private DeployKeysFixtures() {
        throw new UnsupportedOperationException("Utility class");
    }

    static final long KEY_ID = 6006L;

    static GitHubDeployKey deployKey() {
        return GitHubDeployKeyBuilder.builder()
                .id(KEY_ID)
                .key("ssh-ed25519 AAAAC3NzaC1lZDI1NTE5AAAAIExample")
                .url("https://api.github.com/repos/octocat/hello-world/keys/6006")
                .title("ci")
                .verified(true)
                .createdAt(Instant.parse("2026-11-05T10:00:00Z"))
                .readOnly(true)
                .build();
    }
}
