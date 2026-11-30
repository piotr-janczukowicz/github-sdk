package io.github.piotr_janczukowicz.github.sdk.wire;

import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;
import io.github.piotr_janczukowicz.github.sdk.Repository;

public final class WireTarget {

    public static final String OWNER = "octocat";
    public static final String NAME = "hello-world";
    public static final String REPO = "/repos/" + OWNER + "/" + NAME;

    private WireTarget() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static Repository repository(final GitHubSdk sdk) {
        return sdk.repository(OWNER, NAME);
    }
}
