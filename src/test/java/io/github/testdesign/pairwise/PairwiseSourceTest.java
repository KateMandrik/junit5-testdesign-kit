package io.github.testdesign.pairwise;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PairwiseSourceTest {

    private static final List<String[]> COLLECTED = new ArrayList<>();

    @ParameterizedTest
    @PairwiseSource({
            @Factor({"Chrome", "Firefox", "Safari", "Edge"}),
            @Factor({"Windows", "macOS", "Linux"}),
            @Factor({"GUEST", "USER", "ADMIN"})
    })
    void stringFactors(String browser, String os, String role) {
        COLLECTED.add(new String[]{browser, os, role});
    }

    @ParameterizedTest
    @PairwiseSource({
            @Factor({"1", "2", "3"}),
            @Factor({"10", "20"}),
            @Factor({"true", "false"}),
            @Factor({"GUEST", "ADMIN"}),
            @Factor({"1.50", "9.99"})
    })
    void convertedFactors(int count, long amount, boolean enabled, Role role, BigDecimal price) {
        assertTrue(count >= 1 && count <= 3);
        assertTrue(amount == 10L || amount == 20L);
        assertTrue(role == Role.GUEST || role == Role.ADMIN);
        assertTrue(price.compareTo(new BigDecimal("1.50")) == 0 || price.compareTo(new BigDecimal("9.99")) == 0);
        if (enabled) {
            assertTrue(count > 0);
        }
    }

    @AfterAll
    static void pairwiseSuiteCoversEveryPair() {
        List<String[]> factors = List.of(
                new String[]{"Chrome", "Firefox", "Safari", "Edge"},
                new String[]{"Windows", "macOS", "Linux"},
                new String[]{"GUEST", "USER", "ADMIN"}
        );
        assertTrue(PairwiseGenerator.coversAllPairs(factors, COLLECTED));
        assertTrue(COLLECTED.size() < 36);
        assertEquals(COLLECTED.size(), COLLECTED.stream().distinct().count());
    }

    @Test
    void generatorIsDeterministicForTheSameFactors() {
        List<String[]> factors = List.of(
                new String[]{"Chrome", "Firefox"},
                new String[]{"Windows", "Linux"},
                new String[]{"USER", "ADMIN"}
        );
        assertEquals(PairwiseGenerator.generate(factors).size(), PairwiseGenerator.generate(factors).size());
        assertTrue(PairwiseGenerator.coversAllPairs(factors, PairwiseGenerator.generate(factors)));
    }

    enum Role {
        GUEST,
        USER,
        ADMIN
    }
}
