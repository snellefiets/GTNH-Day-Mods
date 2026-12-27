package com.snellefiets.daytoolstation.repair;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** IguanaTweaks can replace the rule of TGregworks with a subclass that has a limit. */
class RepairRulesTest {

    private static class Rule {
    }

    private static final class LimitedRule extends Rule {
    }

    @Test
    void aRuleIsRecognizedByItsName() {
        assertTrue(RepairRules.isOrExtends(Rule.class, Rule.class.getName()));
    }

    @Test
    void aSubclassIsRecognizedToo() {
        assertTrue(RepairRules.isOrExtends(LimitedRule.class, Rule.class.getName()));
    }

    @Test
    void anotherRuleIsNot() {
        assertFalse(RepairRules.isOrExtends(String.class, Rule.class.getName()));
    }
}
