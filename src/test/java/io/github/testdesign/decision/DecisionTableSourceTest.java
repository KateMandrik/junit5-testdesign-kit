package io.github.testdesign.decision;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DecisionTableSourceTest {

    private static final List<String> EXPANDED_ROWS = new ArrayList<>();
    private static final List<Integer> INT_RESULTS = new ArrayList<>();

    @Test
    void wildcardExpandsToTrueAndFalse() {
        List<DecisionTableParser.DecisionCase> cases = DecisionTableParser.parse(new String[]{
                "true, true -> APPROVED",
                "true, false -> MANUAL_REVIEW",
                "false, * -> REJECTED"
        });
        assertEquals(4, cases.size());
        assertEquals("APPROVED", cases.get(0).result());
        assertEquals("MANUAL_REVIEW", cases.get(1).result());
        assertTrue(cases.get(2).conditions()[0] == false && cases.get(2).conditions()[1]);
        assertTrue(cases.get(3).conditions()[0] == false && !cases.get(3).conditions()[1]);
        assertEquals("REJECTED", cases.get(2).result());
        assertEquals("REJECTED", cases.get(3).result());
    }

    @Test
    void twoWildcardsProduceFourCombinations() {
        List<DecisionTableParser.DecisionCase> cases = DecisionTableParser.parse(new String[]{
                "*, * -> ANY"
        });
        assertEquals(4, cases.size());
    }

    @ParameterizedTest
    @DecisionTableSource({
            "true, true -> APPROVED",
            "true, false -> MANUAL_REVIEW",
            "false, * -> REJECTED"
    })
    void enumResult(boolean employed, boolean creditOk, Decision decision) {
        EXPANDED_ROWS.add(employed + "," + creditOk + "->" + decision);
        if (!employed) {
            assertEquals(Decision.REJECTED, decision);
        } else if (creditOk) {
            assertEquals(Decision.APPROVED, decision);
        } else {
            assertEquals(Decision.MANUAL_REVIEW, decision);
        }
    }

    @ParameterizedTest
    @DecisionTableSource({
            "true -> true",
            "false -> false"
    })
    void booleanResult(boolean input, boolean expected) {
        assertEquals(input, expected);
    }

    @ParameterizedTest
    @DecisionTableSource({
            "true, false -> accepted",
            "false, * -> rejected"
    })
    void stringResult(boolean left, boolean right, String expected) {
        if (left && !right) {
            assertEquals("accepted", expected);
        } else {
            assertEquals("rejected", expected);
        }
    }

    @ParameterizedTest
    @DecisionTableSource({
            "true -> 1",
            "false -> 0"
    })
    void intResult(boolean flag, int expected) {
        INT_RESULTS.add(expected);
        assertEquals(flag ? 1 : 0, expected);
    }

    @AfterAll
    static void wildcardRowsAreVisibleToTheTestMethod() {
        assertEquals(4, EXPANDED_ROWS.size());
        assertTrue(EXPANDED_ROWS.contains("false,true->REJECTED"));
        assertTrue(EXPANDED_ROWS.contains("false,false->REJECTED"));
        assertTrue(INT_RESULTS.containsAll(List.of(0, 1)));
    }

    enum Decision {
        APPROVED,
        MANUAL_REVIEW,
        REJECTED
    }
}
