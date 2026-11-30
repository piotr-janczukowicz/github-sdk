package io.github.piotr_janczukowicz.github.sdk.rulesets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.github.api.common.GitHubRepositoryRuleset;
import io.github.piotr_janczukowicz.github.api.common.GitHubRepositoryRulesetAnyOfConditions;
import io.github.piotr_janczukowicz.github.sdk.Repository;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import org.junit.jupiter.api.Test;

@UnitTest
class RulesetFieldsTest {

    private static Ruleset sut(final GitHubRepositoryRuleset response) {
        return new Ruleset(mock(Repository.class), response);
    }

    @Test
    void conditions_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitHubRepositoryRuleset response = mock(GitHubRepositoryRuleset.class);
        final GitHubRepositoryRulesetAnyOfConditions value = mock(GitHubRepositoryRulesetAnyOfConditions.class);
        when(response.conditions()).thenReturn(value);
        assertThat(sut(response).conditions()).contains(value);
    }

    @Test
    void conditions_shouldBeEmpty_whenTheResponseHasNone() {
        final GitHubRepositoryRuleset response = mock(GitHubRepositoryRuleset.class);
        when(response.conditions()).thenReturn(null);
        assertThat(sut(response).conditions()).isEmpty();
    }
}
