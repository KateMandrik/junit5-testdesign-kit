package io.github.testdesign.boundary;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DecimalBoundarySourceTest {

    private static final List<BigDecimal> MONEY = new ArrayList<>();

    @Test
    void decimalPointsUseExactStepArithmetic() {
        List<BigDecimal> points = BoundaryValueGenerator.decimalPoints("0.00", "10.00", "0.01");
        assertEquals(6, points.size());
        assertEquals(0, points.get(0).compareTo(new BigDecimal("-0.01")));
        assertEquals(0, points.get(1).compareTo(new BigDecimal("0.00")));
        assertEquals(0, points.get(2).compareTo(new BigDecimal("0.01")));
        assertEquals(0, points.get(3).compareTo(new BigDecimal("9.99")));
        assertEquals(0, points.get(4).compareTo(new BigDecimal("10.00")));
        assertEquals(0, points.get(5).compareTo(new BigDecimal("10.01")));
    }

    @ParameterizedTest
    @DecimalBoundarySource(min = "0.00", max = "10.00", step = "0.01")
    void moneyBoundaries(BigDecimal amount) {
        MONEY.add(amount);
        assertTrue(amount.compareTo(new BigDecimal("-0.01")) >= 0);
        assertTrue(amount.compareTo(new BigDecimal("10.01")) <= 0);
    }

    @ParameterizedTest
    @DecimalBoundarySource(min = "0.0", max = "1.0", step = "0.1", includeNull = true)
    void doubleBoundaries(Double percent) {
        if (percent != null) {
            assertTrue(percent >= -0.1d && percent <= 1.1d);
        }
    }

    @ParameterizedTest
    @DecimalBoundarySource(min = "1.00", max = "2.00", step = "0.50")
    void primitiveDoubleBoundaries(double value) {
        assertTrue(value >= 0.5d && value <= 2.5d);
    }

    @AfterAll
    static void moneySuiteContainsAllSixPoints() {
        assertEquals(6, MONEY.size());
        assertTrue(MONEY.stream().anyMatch(v -> v.compareTo(new BigDecimal("-0.01")) == 0));
        assertTrue(MONEY.stream().anyMatch(v -> v.compareTo(new BigDecimal("0.00")) == 0));
        assertTrue(MONEY.stream().anyMatch(v -> v.compareTo(new BigDecimal("0.01")) == 0));
        assertTrue(MONEY.stream().anyMatch(v -> v.compareTo(new BigDecimal("9.99")) == 0));
        assertTrue(MONEY.stream().anyMatch(v -> v.compareTo(new BigDecimal("10.00")) == 0));
        assertTrue(MONEY.stream().anyMatch(v -> v.compareTo(new BigDecimal("10.01")) == 0));
    }
}
