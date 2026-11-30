package io.github.piotr_janczukowicz.github.sdk.rulesets;

import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;

import io.github.piotr_janczukowicz.github.api.common.GitHubRepositoryRule;
import io.github.piotr_janczukowicz.github.api.common.GitHubRepositoryRuleEnforcement;
import io.github.piotr_janczukowicz.github.api.common.GitHubRepositoryRuleset;
import io.github.piotr_janczukowicz.github.api.common.GitHubRepositoryRulesetBypassActor;
import io.github.piotr_janczukowicz.github.api.common.GitHubRepositoryRulesetTarget;
import java.util.List;

final class RulesetFixtures {

    private RulesetFixtures() {
        throw new UnsupportedOperationException("Utility class");
    }

    static final long RULESET_ID = 41L;

    static GitHubRepositoryRuleset ruleset() {
        return rulesetWith(List.of(Rules.restrictCreation()));
    }

    static GitHubRepositoryRuleset rulesetWith(final List<GitHubRepositoryRule> rules) {
        final GitHubRepositoryRuleset ruleset = mock(GitHubRepositoryRuleset.class);
        lenient().when(ruleset.id()).thenReturn(RULESET_ID);
        lenient().when(ruleset.name()).thenReturn("protect-main");
        lenient().when(ruleset.target()).thenReturn(GitHubRepositoryRulesetTarget.BRANCH);
        lenient().when(ruleset.enforcement()).thenReturn(GitHubRepositoryRuleEnforcement.ACTIVE);
        lenient().when(ruleset.rules()).thenReturn(rules);
        lenient().when(ruleset.bypassActors()).thenReturn(List.of(mock(GitHubRepositoryRulesetBypassActor.class)));
        return ruleset;
    }

    static GitHubRepositoryRuleset rulesetWithoutRulesAndActors() {
        final GitHubRepositoryRuleset ruleset = mock(GitHubRepositoryRuleset.class);
        lenient().when(ruleset.id()).thenReturn(RULESET_ID);
        lenient().when(ruleset.rules()).thenReturn(null);
        lenient().when(ruleset.bypassActors()).thenReturn(null);
        return ruleset;
    }
}
