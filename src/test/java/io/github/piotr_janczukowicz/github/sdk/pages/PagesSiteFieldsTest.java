package io.github.piotr_janczukowicz.github.sdk.pages;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.github.api.pages.GitHubPagesSite;
import io.github.piotr_janczukowicz.github.api.pages.GitHubPagesSource;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import org.junit.jupiter.api.Test;

@UnitTest
class PagesSiteFieldsTest {

    private static PagesSite sut(final GitHubPagesSite response) {
        return new PagesSite(mock(Repository.class), response);
    }

    @Test
    void source_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitHubPagesSite response = mock(GitHubPagesSite.class);
        final GitHubPagesSource value = mock(GitHubPagesSource.class);
        when(response.source()).thenReturn(value);
        assertThat(sut(response).source()).contains(value);
    }

    @Test
    void source_shouldBeEmpty_whenTheResponseHasNone() {
        final GitHubPagesSite response = mock(GitHubPagesSite.class);
        when(response.source()).thenReturn(null);
        assertThat(sut(response).source()).isEmpty();
    }
}
