package io.github.testdesign.boundary;

import org.junit.jupiter.api.extension.ParameterResolutionException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Generates classical BVA points for integral and decimal ranges.
 */
public final class BoundaryValueGenerator {

    private BoundaryValueGenerator() {
    }

    public static List<Long> integralPoints(long min, long max, boolean sixPoint) {
        if (min > max) {
            throw new ParameterResolutionException("BVA min (" + min + ") must be <= max (" + max + ")");
        }
        if (min == Long.MIN_VALUE) {
            throw new ParameterResolutionException("BVA min is Long.MIN_VALUE, cannot compute min - 1");
        }
        if (max == Long.MAX_VALUE) {
            throw new ParameterResolutionException("BVA max is Long.MAX_VALUE, cannot compute max + 1");
        }

        Set<Long> points = new LinkedHashSet<>();
        points.add(min - 1);
        points.add(min);
        if (sixPoint) {
            points.add(min + 1);
            points.add(max - 1);
        }
        points.add(max);
        points.add(max + 1);
        return List.copyOf(points);
    }

    public static List<BigDecimal> decimalPoints(String minText, String maxText, String stepText) {
        BigDecimal min = parseDecimal(minText, "min");
        BigDecimal max = parseDecimal(maxText, "max");
        BigDecimal step = parseDecimal(stepText, "step");
        if (step.signum() <= 0) {
            throw new ParameterResolutionException("@DecimalBoundarySource step must be positive");
        }
        if (min.compareTo(max) > 0) {
            throw new ParameterResolutionException(
                    "@DecimalBoundarySource min (" + min + ") must be <= max (" + max + ")");
        }

        Set<BigDecimal> points = new LinkedHashSet<>();
        points.add(min.subtract(step));
        points.add(min);
        points.add(min.add(step));
        points.add(max.subtract(step));
        points.add(max);
        points.add(max.add(step));
        return new ArrayList<>(points);
    }

    private static BigDecimal parseDecimal(String raw, String name) {
        if (raw == null || raw.isBlank()) {
            throw new ParameterResolutionException("@DecimalBoundarySource " + name + " must not be blank");
        }
        try {
            return new BigDecimal(raw.trim());
        } catch (NumberFormatException ex) {
            throw new ParameterResolutionException(
                    "Cannot parse @DecimalBoundarySource " + name + " value '" + raw + "'", ex);
        }
    }
}
