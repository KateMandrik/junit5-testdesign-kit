package io.github.testdesign.equivalence;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StringEquivalenceSourceTest {

    private static final List<String> SINGLE_ARG_VALUES = new ArrayList<>();

    @Test
    void defaultPresetContainsRequiredPartitions() throws Exception {
        List<StringCase> cases = generate("defaults");
        Set<String> descriptions = descriptions(cases);
        assertTrue(descriptions.containsAll(Set.of(
                "NULL", "EMPTY", "BLANK",
                "VALID_MIN_LENGTH", "VALID_MID_LENGTH", "VALID_MAX_LENGTH",
                "TOO_LONG")));
        assertNull(find(cases, "NULL").value());
        assertEquals("", find(cases, "EMPTY").value());
        assertEquals("   ", find(cases, "BLANK").value());
        assertEquals(1, find(cases, "VALID_MIN_LENGTH").value().length());
        assertEquals(255, find(cases, "VALID_MAX_LENGTH").value().length());
        assertEquals(256, find(cases, "TOO_LONG").value().length());
        assertFalse(find(cases, "NULL").valid());
        assertTrue(find(cases, "VALID_MID_LENGTH").valid());
    }

    @Test
    void tooShortAppearsWhenMinLengthGreaterThanOne() throws Exception {
        List<StringCase> cases = generate("strict");
        assertEquals(4, find(cases, "TOO_SHORT").value().length());
        assertFalse(find(cases, "TOO_SHORT").valid());
    }

    @Test
    void emailPresetAddsTypicalValidAndInvalidFormats() throws Exception {
        List<StringCase> cases = generate("email");
        assertTrue(StringPreset.EMAIL.matches(find(cases, "VALID_MIN_LENGTH").value()));
        assertTrue(descriptions(cases).containsAll(Set.of(
                "EMAIL_MISSING_AT", "EMAIL_MISSING_DOMAIN", "EMAIL_MISSING_LOCAL", "EMAIL_MISSING_TLD")));
        assertFalse(StringPreset.EMAIL.matches(find(cases, "EMAIL_MISSING_AT").value()));
    }

    @Test
    void phoneNumericAndAlphanumericPresetsAreGenerated() throws Exception {
        assertTrue(StringPreset.PHONE.matches(find(generate("phone"), "VALID_MID_LENGTH").value()));
        assertTrue(descriptions(generate("phone")).contains("PHONE_WITH_LETTERS"));

        assertTrue(StringPreset.NUMERIC.matches(find(generate("numeric"), "VALID_MIN_LENGTH").value()));
        assertTrue(descriptions(generate("numeric")).contains("NUMERIC_WITH_LETTERS"));

        assertTrue(StringPreset.ALPHANUMERIC.matches(find(generate("alphanumeric"), "VALID_MAX_LENGTH").value()));
        assertTrue(descriptions(generate("alphanumeric")).contains("ALPHANUMERIC_WITH_SYMBOL"));
    }

    @Test
    void securityPayloadsAreOptional() throws Exception {
        assertFalse(descriptions(generate("defaults")).contains("SECURITY_XSS"));
        Set<String> secured = descriptions(generate("security"));
        assertTrue(secured.containsAll(Set.of(
                "SECURITY_SINGLE_QUOTE",
                "SECURITY_DOUBLE_QUOTE",
                "SECURITY_XSS",
                "SECURITY_SQL",
                "SECURITY_UNICODE_EMOJI")));
        assertTrue(find(generate("security"), "SECURITY_XSS").value().contains("<script>"));
        assertTrue(find(generate("security"), "SECURITY_UNICODE_EMOJI").value().contains("\uD83D\uDE00"));
    }

    @ParameterizedTest(name = "{2}: [{0}] valid={1}")
    @StringEquivalenceSource(minLength = 3, maxLength = 8)
    void expandedSignature(String value, boolean isValid, String caseDescription) {
        assertNotNull(caseDescription);
        if ("NULL".equals(caseDescription)) {
            assertNull(value);
            assertFalse(isValid);
            return;
        }
        assertNotNull(value);
        if (isValid) {
            assertTrue(value.length() >= 3 && value.length() <= 8, caseDescription);
            assertFalse(value.isBlank(), caseDescription);
        }
    }

    @ParameterizedTest
    @StringEquivalenceSource(minLength = 2, maxLength = 6)
    void singleArgumentSignature(String value) {
        SINGLE_ARG_VALUES.add(value);
    }

    @ParameterizedTest(name = "EMAIL {2}")
    @StringEquivalenceSource(minLength = 6, maxLength = 40, preset = "EMAIL")
    void emailExpandedSignature(String value, boolean isValid, String caseDescription) {
        if (isValid) {
            assertTrue(StringPreset.EMAIL.matches(value), caseDescription + " -> " + value);
            assertTrue(value.length() >= 6 && value.length() <= 40);
        }
    }

    @AfterAll
    static void singleArgumentSignatureReceivesNullAndBoundaryStrings() {
        assertTrue(SINGLE_ARG_VALUES.contains(null));
        assertTrue(SINGLE_ARG_VALUES.contains(""));
        assertTrue(SINGLE_ARG_VALUES.stream().anyMatch(v -> v != null && v.length() == 2));
        assertTrue(SINGLE_ARG_VALUES.stream().anyMatch(v -> v != null && v.length() == 7));
    }

    private static List<StringCase> generate(String fixture) throws Exception {
        Method method = Fixtures.class.getDeclaredMethod(fixture);
        return StringEquivalenceGenerator.generate(method.getAnnotation(StringEquivalenceSource.class));
    }

    private static Set<String> descriptions(List<StringCase> cases) {
        return cases.stream().map(StringCase::caseDescription).collect(Collectors.toSet());
    }

    private static StringCase find(List<StringCase> cases, String description) {
        return cases.stream()
                .filter(stringCase -> description.equals(stringCase.caseDescription()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Missing case " + description));
    }

    static final class Fixtures {
        @StringEquivalenceSource
        void defaults() {
        }

        @StringEquivalenceSource(minLength = 5, maxLength = 12)
        void strict() {
        }

        @StringEquivalenceSource(minLength = 6, maxLength = 40, preset = "EMAIL")
        void email() {
        }

        @StringEquivalenceSource(minLength = 10, maxLength = 16, preset = "PHONE")
        void phone() {
        }

        @StringEquivalenceSource(minLength = 4, maxLength = 8, preset = "NUMERIC")
        void numeric() {
        }

        @StringEquivalenceSource(minLength = 4, maxLength = 8, preset = "ALPHANUMERIC")
        void alphanumeric() {
        }

        @StringEquivalenceSource(includeSecurityPayloads = true)
        void security() {
        }
    }
}
