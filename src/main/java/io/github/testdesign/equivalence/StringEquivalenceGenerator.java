package io.github.testdesign.equivalence;

import org.junit.jupiter.api.extension.ParameterResolutionException;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds structured positive and negative string partitions.
 */
public final class StringEquivalenceGenerator {

    static final int MAX_GENERATED_LENGTH = 10_000;

    private StringEquivalenceGenerator() {
    }

    public static List<StringCase> generate(StringEquivalenceSource source) {
        int minLength = source.minLength();
        int maxLength = source.maxLength();
        if (minLength < 0) {
            throw new ParameterResolutionException("minLength must be >= 0");
        }
        if (maxLength < minLength) {
            throw new ParameterResolutionException(
                    "minLength (" + minLength + ") must be <= maxLength (" + maxLength + ")");
        }
        if (maxLength > MAX_GENERATED_LENGTH) {
            throw new ParameterResolutionException(
                    "maxLength " + maxLength + " exceeds generation limit " + MAX_GENERATED_LENGTH);
        }

        StringPreset preset = StringPreset.parse(source.preset());
        ensurePresetFits(preset, minLength, maxLength);

        List<StringCase> cases = new ArrayList<>();
        cases.add(new StringCase(null, false, "NULL"));

        boolean emptyIsValid = minLength == 0 && preset == StringPreset.DEFAULT;
        cases.add(new StringCase("", emptyIsValid, emptyIsValid ? "VALID_MIN_LENGTH" : "EMPTY"));
        cases.add(new StringCase("   ", false, "BLANK"));

        if (!emptyIsValid) {
            cases.add(new StringCase(validString(minLength, preset, minLength, maxLength), true, "VALID_MIN_LENGTH"));
        }

        int midLength = minLength + (maxLength - minLength) / 2;
        cases.add(new StringCase(validString(midLength, preset, minLength, maxLength), true, "VALID_MID_LENGTH"));
        cases.add(new StringCase(validString(maxLength, preset, minLength, maxLength), true, "VALID_MAX_LENGTH"));

        if (minLength > 1) {
            cases.add(new StringCase(lengthString(minLength - 1, preset), false, "TOO_SHORT"));
        }
        cases.add(new StringCase(lengthString(maxLength + 1, preset), false, "TOO_LONG"));

        addPresetInvalidFormats(cases, preset, minLength, maxLength);

        if (source.includeSecurityPayloads()) {
            cases.add(new StringCase("admin' OR '1'='1", false, "SECURITY_SINGLE_QUOTE"));
            cases.add(new StringCase("\" OR \"\"=\"", false, "SECURITY_DOUBLE_QUOTE"));
            cases.add(new StringCase("<script>alert(1)</script>", false, "SECURITY_XSS"));
            cases.add(new StringCase("' OR 1=1 --", false, "SECURITY_SQL"));
            cases.add(new StringCase("user\uD83D\uDE00name", false, "SECURITY_UNICODE_EMOJI"));
        }
        return List.copyOf(cases);
    }

    private static void ensurePresetFits(StringPreset preset, int minLength, int maxLength) {
        if (preset == StringPreset.EMAIL && maxLength < 6) {
            throw new ParameterResolutionException(
                    "EMAIL preset requires maxLength >= 6, but was " + maxLength);
        }
        if (preset == StringPreset.PHONE && maxLength < 10) {
            throw new ParameterResolutionException(
                    "PHONE preset requires maxLength >= 10, but was " + maxLength);
        }
        if (preset == StringPreset.PHONE && minLength > 16) {
            throw new ParameterResolutionException(
                    "PHONE preset cannot satisfy minLength " + minLength);
        }
    }

    private static void addPresetInvalidFormats(
            List<StringCase> cases,
            StringPreset preset,
            int minLength,
            int maxLength
    ) {
        int length = Math.max(1, Math.min(maxLength, Math.max(minLength, 8)));
        switch (preset) {
            case EMAIL -> {
                cases.add(new StringCase(pad("userexample.com", length, 'x'), false, "EMAIL_MISSING_AT"));
                cases.add(new StringCase("user@", false, "EMAIL_MISSING_DOMAIN"));
                cases.add(new StringCase("@example.com", false, "EMAIL_MISSING_LOCAL"));
                cases.add(new StringCase("user@example", false, "EMAIL_MISSING_TLD"));
            }
            case PHONE -> {
                cases.add(new StringCase("20255501AB", false, "PHONE_WITH_LETTERS"));
                cases.add(new StringCase("12345", false, "PHONE_TOO_FEW_DIGITS"));
                cases.add(new StringCase("+1 202 555 0123", false, "PHONE_WITH_SPACES"));
            }
            case NUMERIC -> {
                cases.add(new StringCase(repeat('A', length), false, "NUMERIC_WITH_LETTERS"));
                cases.add(new StringCase(pad("12ab", length, 'c'), false, "NUMERIC_MIXED"));
            }
            case ALPHANUMERIC -> {
                cases.add(new StringCase(pad("abc_def", length, '_'), false, "ALPHANUMERIC_WITH_SYMBOL"));
                cases.add(new StringCase("ab cd12", false, "ALPHANUMERIC_WITH_SPACE"));
            }
            case DEFAULT -> {
                // DEFAULT has no extra format partitions
            }
        }
    }

    private static String validString(int requestedLength, StringPreset preset, int minLength, int maxLength) {
        return switch (preset) {
            case DEFAULT -> repeat('a', clamp(requestedLength, minLength, maxLength));
            case NUMERIC -> repeat('1', Math.max(1, clamp(requestedLength, minLength, maxLength)));
            case ALPHANUMERIC -> alphanumeric(Math.max(1, clamp(requestedLength, minLength, maxLength)));
            case EMAIL -> emailOfLength(clamp(Math.max(requestedLength, 6), Math.max(minLength, 6), maxLength));
            case PHONE -> phoneForRange(minLength, maxLength, requestedLength);
        };
    }

    private static String lengthString(int length, StringPreset preset) {
        int safe = Math.max(length, 0);
        return switch (preset) {
            case NUMERIC, PHONE -> repeat('1', safe);
            case DEFAULT, ALPHANUMERIC, EMAIL -> repeat('a', safe);
        };
    }

    private static String phoneForRange(int minLength, int maxLength, int requestedLength) {
        String canonical = "+12025550123";
        if (canonical.length() >= minLength && canonical.length() <= maxLength
                && requestedLength >= minLength && requestedLength <= maxLength) {
            return canonical;
        }
        for (int digits = 10; digits <= 15; digits++) {
            if (digits >= minLength && digits <= maxLength) {
                return repeat('1', digits);
            }
        }
        if (canonical.length() >= minLength && canonical.length() <= maxLength) {
            return canonical;
        }
        throw new ParameterResolutionException(
                "Cannot generate a valid PHONE within length [" + minLength + ", " + maxLength + "]");
    }

    private static String emailOfLength(int length) {
        int local = Math.max(1, length - 5);
        return repeat('a', local) + "@e.co";
    }

    private static String alphanumeric(int length) {
        StringBuilder builder = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            builder.append(i % 2 == 0 ? 'A' : '1');
        }
        return builder.toString();
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static String repeat(char ch, int length) {
        if (length <= 0) {
            return "";
        }
        return String.valueOf(ch).repeat(length);
    }

    private static String pad(String seed, int length, char pad) {
        if (seed.length() >= length) {
            return seed.substring(0, length);
        }
        return seed + String.valueOf(pad).repeat(length - seed.length());
    }
}
