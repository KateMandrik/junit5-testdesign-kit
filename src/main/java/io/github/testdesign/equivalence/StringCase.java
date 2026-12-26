package io.github.testdesign.equivalence;

/**
 * One generated string equivalence-class representative.
 *
 * @param value            generated string, may be {@code null}
 * @param valid            whether the value belongs to a valid partition
 * @param caseDescription  stable case identifier
 */
public record StringCase(String value, boolean valid, String caseDescription) {
}
