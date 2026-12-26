package io.github.testdesign.pairwise;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PairwiseGeneratorTest {

    @Test
    void cartesianOfTwoFactorsIsReturnedWhenOnlyPairsExist() {
        List<String[]> factors = List.of(
                new String[]{"A", "B"},
                new String[]{"1", "2", "3"}
        );
        List<String[]> suite = PairwiseGenerator.generate(factors);
        assertEquals(6, suite.size());
        assertTrue(PairwiseGenerator.coversAllPairs(factors, suite));
    }

    @Test
    void browserOsRoleSuiteCoversEveryPairAndIsSmallerThanCartesianProduct() {
        List<String[]> factors = List.of(
                new String[]{"Chrome", "Firefox", "Safari", "Edge"},
                new String[]{"Windows", "macOS", "Linux"},
                new String[]{"GUEST", "USER", "ADMIN"}
        );
        List<String[]> suite = PairwiseGenerator.generate(factors);

        assertTrue(PairwiseGenerator.coversAllPairs(factors, suite), "Pairwise suite must cover 100% of pairs");
        assertTrue(suite.size() < 36, "Pairwise suite must be smaller than 4x3x3=36");
        assertTrue(suite.size() >= 12, "At least 4x3=12 rows are required to cover the largest pair");
        assertTrue(suite.size() <= 16, "Greedy suite should stay near the theoretical minimum");
        for (String[] row : suite) {
            assertEquals(3, row.length);
        }
    }

    @Test
    void fourFactorsStillGuaranteeFullPairCoverage() {
        List<String[]> factors = List.of(
                new String[]{"Y", "N"},
                new String[]{"low", "mid", "high"},
                new String[]{"visa", "master"},
                new String[]{"web", "ios", "android"}
        );
        List<String[]> suite = PairwiseGenerator.generate(factors);
        assertTrue(PairwiseGenerator.coversAllPairs(factors, suite));
        assertTrue(suite.size() < 2 * 3 * 2 * 3);
    }
}
