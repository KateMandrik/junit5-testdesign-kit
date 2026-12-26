package io.github.testdesign.boundary;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoundarySourceTest {

    private static final List<Integer> INT_VALUES = new ArrayList<>();
    private static final List<String> STRING_VALUES = new ArrayList<>();
    private static final List<BigDecimal> DECIMAL_VALUES = new ArrayList<>();

    @Test
    void sixPointBvaEmitsClassicalBoundaries() {
        assertEquals(List.of(0L, 1L, 2L, 9L, 10L, 11L), BoundaryValueGenerator.integralPoints(1, 10, true));
    }

    @Test
    void fourPointBvaOmitsInnerNeighbours() {
        assertEquals(List.of(0L, 1L, 10L, 11L), BoundaryValueGenerator.integralPoints(1, 10, false));
    }

    @Test
    void overlappingInnerPointsAreDeduplicated() {
        assertEquals(List.of(0L, 1L, 2L, 3L), BoundaryValueGenerator.integralPoints(1, 2, true));
    }

    @ParameterizedTest
    @BoundarySource(min = 1, max = 10)
    void intBoundaries(int value) {
        INT_VALUES.add(value);
        assertTrue(Set.of(0, 1, 2, 9, 10, 11).contains(value));
    }

    @ParameterizedTest
    @BoundarySource(min = 1, max = 10, includeNull = true)
    void integerBoundaries(Integer value) {
        if (value != null) {
            assertTrue(Set.of(0, 1, 2, 9, 10, 11).contains(value));
        }
    }

    @ParameterizedTest
    @BoundarySource(min = 5, max = 7, sixPoint = false)
    void longBoundaries(long value) {
        assertTrue(Set.of(4L, 5L, 7L, 8L).contains(value));
    }

    @ParameterizedTest
    @BoundarySource(min = 5, max = 7, includeNull = true)
    void boxedLongBoundaries(Long value) {
        if (value != null) {
            assertTrue(Set.of(4L, 5L, 6L, 7L, 8L).contains(value));
        }
    }

    @ParameterizedTest
    @BoundarySource(min = 1, max = 3)
    void doubleBoundaries(double value) {
        assertTrue(Set.of(0d, 1d, 2d, 3d, 4d).contains(value));
    }

    @ParameterizedTest
    @BoundarySource(min = 1, max = 3, includeNull = true)
    void boxedDoubleBoundaries(Double value) {
        if (value != null) {
            assertTrue(Set.of(0d, 1d, 2d, 3d, 4d).contains(value));
        }
    }

    @ParameterizedTest
    @BoundarySource(min = 10, max = 20)
    void bigDecimalBoundaries(BigDecimal value) {
        DECIMAL_VALUES.add(value);
        assertTrue(value.compareTo(BigDecimal.valueOf(9)) >= 0);
        assertTrue(value.compareTo(BigDecimal.valueOf(21)) <= 0);
    }

    @ParameterizedTest
    @BoundarySource(min = 1, max = 4)
    void stringBoundaries(String value) {
        STRING_VALUES.add(value);
        assertTrue(Set.of("0", "1", "2", "3", "4", "5").contains(value));
    }

    @AfterAll
    static void generatedSuitesAreComplete() {
        assertEquals(Set.of(0, 1, 2, 9, 10, 11), new LinkedHashSet<>(INT_VALUES));
        assertEquals(Set.of("0", "1", "2", "3", "4", "5"), new LinkedHashSet<>(STRING_VALUES));
        Set<BigDecimal> values = new LinkedHashSet<>(DECIMAL_VALUES);
        assertTrue(values.stream().anyMatch(v -> v.compareTo(BigDecimal.valueOf(9)) == 0));
        assertTrue(values.stream().anyMatch(v -> v.compareTo(BigDecimal.TEN) == 0));
        assertTrue(values.stream().anyMatch(v -> v.compareTo(BigDecimal.valueOf(11)) == 0));
        assertTrue(values.stream().anyMatch(v -> v.compareTo(BigDecimal.valueOf(19)) == 0));
        assertTrue(values.stream().anyMatch(v -> v.compareTo(BigDecimal.valueOf(20)) == 0));
        assertTrue(values.stream().anyMatch(v -> v.compareTo(BigDecimal.valueOf(21)) == 0));
    }
}
