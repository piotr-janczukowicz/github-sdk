package io.github.piotr_janczukowicz.github.sdk;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.github.api.users.GitHubAuthenticatedUser;
import io.github.piotr_janczukowicz.github.api.users.GitHubUser;
import io.github.piotr_janczukowicz.github.api.users.GitHubUserView;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import org.junit.jupiter.api.Test;

@UnitTest
class UserFieldsTest {

    private static User sut(final GitHubUserView response) {
        return new User(mock(GitHubSdk.class), response);
    }

    @Test
    void email_shouldReturnTheValue_whenTheUserIsAPlainUser() {
        final GitHubUser response = mock(GitHubUser.class);
        when(response.email()).thenReturn("sample");
        assertThat(sut(response).email()).contains("sample");
    }

    @Test
    void email_shouldReturnTheValue_whenTheUserIsTheAuthenticatedUser() {
        final GitHubAuthenticatedUser response = mock(GitHubAuthenticatedUser.class);
        when(response.email()).thenReturn("sample");
        assertThat(sut(response).email()).contains("sample");
    }

    @Test
    void email_shouldBeEmpty_whenTheUserHasNone() {
        final GitHubUser response = mock(GitHubUser.class);
        when(response.email()).thenReturn(null);
        assertThat(sut(response).email()).isEmpty();
    }

    @Test
    void blog_shouldReturnTheValue_whenTheUserIsAPlainUser() {
        final GitHubUser response = mock(GitHubUser.class);
        when(response.blog()).thenReturn("sample");
        assertThat(sut(response).blog()).contains("sample");
    }

    @Test
    void blog_shouldReturnTheValue_whenTheUserIsTheAuthenticatedUser() {
        final GitHubAuthenticatedUser response = mock(GitHubAuthenticatedUser.class);
        when(response.blog()).thenReturn("sample");
        assertThat(sut(response).blog()).contains("sample");
    }

    @Test
    void blog_shouldBeEmpty_whenTheUserHasNone() {
        final GitHubUser response = mock(GitHubUser.class);
        when(response.blog()).thenReturn(null);
        assertThat(sut(response).blog()).isEmpty();
    }

    @Test
    void company_shouldReturnTheValue_whenTheUserIsAPlainUser() {
        final GitHubUser response = mock(GitHubUser.class);
        when(response.company()).thenReturn("sample");
        assertThat(sut(response).company()).contains("sample");
    }

    @Test
    void company_shouldReturnTheValue_whenTheUserIsTheAuthenticatedUser() {
        final GitHubAuthenticatedUser response = mock(GitHubAuthenticatedUser.class);
        when(response.company()).thenReturn("sample");
        assertThat(sut(response).company()).contains("sample");
    }

    @Test
    void company_shouldBeEmpty_whenTheUserHasNone() {
        final GitHubUser response = mock(GitHubUser.class);
        when(response.company()).thenReturn(null);
        assertThat(sut(response).company()).isEmpty();
    }

    @Test
    void location_shouldReturnTheValue_whenTheUserIsAPlainUser() {
        final GitHubUser response = mock(GitHubUser.class);
        when(response.location()).thenReturn("sample");
        assertThat(sut(response).location()).contains("sample");
    }

    @Test
    void location_shouldReturnTheValue_whenTheUserIsTheAuthenticatedUser() {
        final GitHubAuthenticatedUser response = mock(GitHubAuthenticatedUser.class);
        when(response.location()).thenReturn("sample");
        assertThat(sut(response).location()).contains("sample");
    }

    @Test
    void location_shouldBeEmpty_whenTheUserHasNone() {
        final GitHubUser response = mock(GitHubUser.class);
        when(response.location()).thenReturn(null);
        assertThat(sut(response).location()).isEmpty();
    }

    @Test
    void bio_shouldReturnTheValue_whenTheUserIsAPlainUser() {
        final GitHubUser response = mock(GitHubUser.class);
        when(response.bio()).thenReturn("sample");
        assertThat(sut(response).bio()).contains("sample");
    }

    @Test
    void bio_shouldReturnTheValue_whenTheUserIsTheAuthenticatedUser() {
        final GitHubAuthenticatedUser response = mock(GitHubAuthenticatedUser.class);
        when(response.bio()).thenReturn("sample");
        assertThat(sut(response).bio()).contains("sample");
    }

    @Test
    void bio_shouldBeEmpty_whenTheUserHasNone() {
        final GitHubUser response = mock(GitHubUser.class);
        when(response.bio()).thenReturn(null);
        assertThat(sut(response).bio()).isEmpty();
    }

    @Test
    void isHireable_shouldBeTrue_whenTheUserIsAPlainUserAvailableForHire() {
        final GitHubUser response = mock(GitHubUser.class);
        when(response.hireable()).thenReturn(true);
        assertThat(sut(response).isHireable()).isTrue();
    }

    @Test
    void isHireable_shouldBeTrue_whenTheAuthenticatedUserIsAvailableForHire() {
        final GitHubAuthenticatedUser response = mock(GitHubAuthenticatedUser.class);
        when(response.hireable()).thenReturn(true);
        assertThat(sut(response).isHireable()).isTrue();
    }

    @Test
    void isHireable_shouldBeFalse_whenTheUserHasNoValue() {
        final GitHubUser response = mock(GitHubUser.class);
        when(response.hireable()).thenReturn(null);
        assertThat(sut(response).isHireable()).isFalse();
    }
}
