package io.github.testdesign.equivalence;

import org.junit.jupiter.api.extension.ParameterResolutionException;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Format presets supported by {@link StringEquivalenceSource#preset()}.
 */
public enum StringPreset {
    DEFAULT(null),
    EMAIL(Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")),
    PHONE(Pattern.compile("^\\+?[0-9]{10,15}$")),
    NUMERIC(Pattern.compile("^[0-9]+$")),
    ALPHANUMERIC(Pattern.compile("^[A-Za-z0-9]+$"));

    private final Pattern pattern;

    StringPreset(Pattern pattern) {
        this.pattern = pattern;
    }

    public boolean matches(String value) {
        if (value == null) {
            return false;
        }
        if (this == DEFAULT) {
            return !value.isEmpty();
        }
        return pattern.matcher(value).matches();
    }

    public static StringPreset parse(String raw) {
        if (raw == null || raw.isBlank()) {
            return DEFAULT;
        }
        try {
            return StringPreset.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new ParameterResolutionException(
                    "Unsupported @StringEquivalenceSource preset '" + raw
                            + "'. Allowed values: DEFAULT, EMAIL, PHONE, NUMERIC, ALPHANUMERIC");
        }
    }
}
