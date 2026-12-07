package io.github.piotr_janczukowicz.github.sdk.pages;

import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;

import io.github.piotr_janczukowicz.github.api.common.GitHubSimpleUser;
import io.github.piotr_janczukowicz.github.api.deployments.GitHubDeploymentStatus;
import io.github.piotr_janczukowicz.github.api.deployments.GitHubDeploymentStatusBuilder;
import io.github.piotr_janczukowicz.github.api.deployments.GitHubDeploymentStatusState;
import io.github.piotr_janczukowicz.github.api.deployments.GitHubEnvironment;
import io.github.piotr_janczukowicz.github.api.deployments.GitHubEnvironmentBuilder;
import io.github.piotr_janczukowicz.github.api.pages.GitHubPageBuild;
import io.github.piotr_janczukowicz.github.api.pages.GitHubPagesBuildType;
import io.github.piotr_janczukowicz.github.api.pages.GitHubPagesSite;
import io.github.piotr_janczukowicz.github.api.pages.GitHubPagesSiteBuilder;
import io.github.piotr_janczukowicz.github.api.pages.GitHubPagesSiteStatus;
import java.time.Instant;
import java.util.List;

final class PagesFixtures {

    private PagesFixtures() {
        throw new UnsupportedOperationException("Utility class");
    }

    static GitHubPagesSite pagesSite() {
        return GitHubPagesSiteBuilder.builder()
                .url("https://api.github.com/repos/octocat/hello-world/pages")
                .status(GitHubPagesSiteStatus.BUILT)
                .htmlUrl("https://octocat.github.io/hello-world/")
                .cname("example.com")
                .buildType(GitHubPagesBuildType.LEGACY)
                .custom404(false)
                .isPublic(true)
                .httpsEnforced(true)
                .build();
    }

    static GitHubPagesSite barePagesSite() {
        return GitHubPagesSiteBuilder.builder(pagesSite())
                .cname(null)
                .httpsEnforced(null)
                .build();
    }

    static GitHubPageBuild pageBuild() {
        return mock(GitHubPageBuild.class);
    }

    static GitHubDeploymentStatus status() {
        return GitHubDeploymentStatusBuilder.builder()
                .url(API + "/deployments/7007/statuses/1")
                .id(1L)
                .nodeId("DES_kwDOA")
                .state(GitHubDeploymentStatusState.SUCCESS)
                .creator(creator())
                .description("Done")
                .environment("staging")
                .targetUrl("https://example.com")
                .createdAt(MOMENT)
                .updatedAt(MOMENT)
                .deploymentUrl(API + "/deployments/7007")
                .repositoryUrl(API)
                .build();
    }

    private static final String API = "https://api.github.com/repos/octocat/hello-world";

    private static final Instant MOMENT = Instant.parse("2026-11-05T10:00:00Z");

    static GitHubEnvironment environment() {
        return GitHubEnvironmentBuilder.builder()
                .id(8008L)
                .nodeId("EN_kwDOA")
                .name("staging")
                .url(API + "/environments/staging")
                .htmlUrl("https://github.com/octocat/hello-world/deployments/staging")
                .createdAt(MOMENT)
                .updatedAt(MOMENT)
                .protectionRules(List.of())
                .build();
    }

    private static GitHubSimpleUser creator() {
        final GitHubSimpleUser user = mock(GitHubSimpleUser.class);
        lenient().when(user.login()).thenReturn("octocat");
        return user;
    }
}
