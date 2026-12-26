package io.github.testdesign.internal;

import org.junit.jupiter.api.extension.ParameterResolutionException;

import java.math.BigDecimal;
import java.util.Locale;

/**
 * Converts generated values to the declared type of a test-method parameter.
 */
public final class TypeConverter {

    private TypeConverter() {
    }

    public static Object convertLong(long value, Class<?> targetType) {
        if (targetType == int.class || targetType == Integer.class) {
            if (value < Integer.MIN_VALUE || value > Integer.MAX_VALUE) {
                throw new ParameterResolutionException(
                        "Boundary value " + value + " does not fit " + targetType.getSimpleName());
            }
            return (int) value;
        }
        if (targetType == long.class || targetType == Long.class) {
            return value;
        }
        if (targetType == double.class || targetType == Double.class) {
            return (double) value;
        }
        if (targetType == BigDecimal.class) {
            return BigDecimal.valueOf(value);
        }
        if (targetType == String.class) {
            return Long.toString(value);
        }
        throw unsupported(targetType, "int, Integer, long, Long, double, Double, BigDecimal, String");
    }

    public static Object convertDecimal(BigDecimal value, Class<?> targetType) {
        if (targetType == BigDecimal.class) {
            return value;
        }
        if (targetType == double.class || targetType == Double.class) {
            return value.doubleValue();
        }
        if (targetType == String.class) {
            return value.toPlainString();
        }
        throw unsupported(targetType, "double, Double, BigDecimal, String");
    }

    public static Object convertText(String raw, Class<?> targetType) {
        if (raw == null) {
            if (targetType.isPrimitive()) {
                throw new ParameterResolutionException("Cannot convert null to primitive " + targetType.getName());
            }
            return null;
        }
        if (targetType == String.class) {
            return raw;
        }
        if (targetType == int.class || targetType == Integer.class) {
            return Integer.valueOf(raw.trim());
        }
        if (targetType == long.class || targetType == Long.class) {
            return Long.valueOf(raw.trim());
        }
        if (targetType == boolean.class || targetType == Boolean.class) {
            return parseBoolean(raw);
        }
        if (targetType == BigDecimal.class) {
            return new BigDecimal(raw.trim());
        }
        if (targetType == double.class || targetType == Double.class) {
            return Double.valueOf(raw.trim());
        }
        if (targetType.isEnum()) {
            return parseEnum(raw.trim(), targetType);
        }
        throw unsupported(targetType, "String, int, long, boolean, Enum, BigDecimal");
    }

    public static boolean parseBoolean(String raw) {
        String normalized = raw.trim().toLowerCase(Locale.ROOT);
        if ("true".equals(normalized)) {
            return true;
        }
        if ("false".equals(normalized)) {
            return false;
        }
        throw new ParameterResolutionException("Expected true or false, but got '" + raw + "'");
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object parseEnum(String raw, Class<?> targetType) {
        try {
            return Enum.valueOf((Class<? extends Enum>) targetType.asSubclass(Enum.class), raw);
        } catch (IllegalArgumentException ex) {
            throw new ParameterResolutionException(
                    "Unknown enum constant '" + raw + "' for " + targetType.getName(), ex);
        }
    }

    public static boolean isNullable(Class<?> type) {
        return !type.isPrimitive();
    }

    private static ParameterResolutionException unsupported(Class<?> targetType, String allowed) {
        return new ParameterResolutionException(
                "Unsupported parameter type " + targetType.getName() + ". Supported types: " + allowed);
    }
}
