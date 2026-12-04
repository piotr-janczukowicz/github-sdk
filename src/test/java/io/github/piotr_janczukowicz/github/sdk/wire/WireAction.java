package io.github.piotr_janczukowicz.github.sdk.wire;

import io.github.piotr_janczukowicz.github.sdk.GitHubSdk;

@FunctionalInterface
public interface WireAction {

    void run(GitHubSdk sdk) throws Exception;
}
