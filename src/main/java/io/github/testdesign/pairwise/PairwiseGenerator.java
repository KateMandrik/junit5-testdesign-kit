package io.github.testdesign.pairwise;

import org.junit.jupiter.api.extension.ParameterResolutionException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Greedy all-pairs (pairwise) generator.
 *
 * <p>The algorithm seeds each new row with an uncovered pair and then fills the
 * remaining factors with the values that cover the largest number of still
 * uncovered pairs. The resulting suite guarantees 100% coverage of every
 * value pair between any two factors, while staying far smaller than the
 * full Cartesian product.
 */
public final class PairwiseGenerator {

    private PairwiseGenerator() {
    }

    /**
     * Builds a pairwise suite for the given factors.
     *
     * @param factors discrete values of each factor, in parameter order
     * @return generated rows; each row has {@code factors.size()} cells
     */
    public static List<String[]> generate(List<String[]> factors) {
        Objects.requireNonNull(factors, "factors");
        if (factors.isEmpty()) {
            throw new ParameterResolutionException("@PairwiseSource requires at least one @Factor");
        }
        for (int i = 0; i < factors.size(); i++) {
            String[] values = factors.get(i);
            if (values == null || values.length == 0) {
                throw new ParameterResolutionException("@Factor at index " + i + " must declare at least one value");
            }
        }

        if (factors.size() == 1) {
            List<String[]> rows = new ArrayList<>();
            for (String value : factors.get(0)) {
                rows.add(new String[]{value});
            }
            return rows;
        }

        Set<Pair> uncovered = allPairs(factors);
        List<String[]> suite = new ArrayList<>();

        while (!uncovered.isEmpty()) {
            Pair seed = uncovered.iterator().next();
            String[] row = new String[factors.size()];
            row[seed.leftFactor] = seed.leftValue;
            row[seed.rightFactor] = seed.rightValue;
            fillRemaining(row, factors, uncovered);
            suite.add(row);
            markCovered(row, uncovered);
        }
        return suite;
    }

    /**
     * Returns {@code true} when every pair of values between any two factors
     * appears in at least one generated row.
     */
    public static boolean coversAllPairs(List<String[]> factors, List<String[]> suite) {
        Set<Pair> uncovered = allPairs(factors);
        for (String[] row : suite) {
            markCovered(row, uncovered);
        }
        return uncovered.isEmpty();
    }

    private static void fillRemaining(String[] row, List<String[]> factors, Set<Pair> uncovered) {
        for (int factor = 0; factor < factors.size(); factor++) {
            if (row[factor] != null) {
                continue;
            }
            String bestValue = factors.get(factor)[0];
            int bestScore = -1;
            for (String candidate : factors.get(factor)) {
                int score = score(row, factor, candidate, uncovered);
                if (score > bestScore) {
                    bestScore = score;
                    bestValue = candidate;
                }
            }
            row[factor] = bestValue;
        }
    }

    private static int score(String[] row, int factor, String candidate, Set<Pair> uncovered) {
        int score = 0;
        for (int other = 0; other < row.length; other++) {
            if (other == factor || row[other] == null) {
                continue;
            }
            if (uncovered.contains(Pair.of(factor, candidate, other, row[other]))) {
                score++;
            }
        }
        return score;
    }

    private static void markCovered(String[] row, Set<Pair> uncovered) {
        for (int i = 0; i < row.length; i++) {
            for (int j = i + 1; j < row.length; j++) {
                uncovered.remove(Pair.of(i, row[i], j, row[j]));
            }
        }
    }

    private static Set<Pair> allPairs(List<String[]> factors) {
        Set<Pair> pairs = new LinkedHashSet<>();
        for (int i = 0; i < factors.size(); i++) {
            for (int j = i + 1; j < factors.size(); j++) {
                for (String left : factors.get(i)) {
                    for (String right : factors.get(j)) {
                        pairs.add(Pair.of(i, left, j, right));
                    }
                }
            }
        }
        return pairs;
    }

    private record Pair(int leftFactor, String leftValue, int rightFactor, String rightValue) {
        static Pair of(int factorA, String valueA, int factorB, String valueB) {
            if (factorA < factorB) {
                return new Pair(factorA, valueA, factorB, valueB);
            }
            return new Pair(factorB, valueB, factorA, valueA);
        }

        @Override
        public String toString() {
            return leftFactor + ":" + leftValue + "|" + rightFactor + ":" + rightValue;
        }
    }

    static List<String[]> copyFactors(Factor[] factors) {
        List<String[]> copied = new ArrayList<>(factors.length);
        for (Factor factor : factors) {
            copied.add(Arrays.copyOf(factor.value(), factor.value().length));
        }
        return copied;
    }
}
