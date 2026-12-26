package io.github.testdesign.equivalence;

import org.junit.jupiter.params.provider.ArgumentsSource;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Equivalence Partitioning arguments source for {@link String} parameters.
 *
 * <p>The test method may declare {@code (String value)} or
 * {@code (String value, boolean isValid, String caseDescription)}.
 */
@Target({ElementType.METHOD, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@ArgumentsSource(StringEquivalenceArgumentsProvider.class)
public @interface StringEquivalenceSource {

    /**
     * Inclusive minimum length of a valid string.
     */
    int minLength() default 1;

    /**
     * Inclusive maximum length of a valid string.
     */
    int maxLength() default 255;

    /**
     * Format preset: {@code DEFAULT}, {@code EMAIL}, {@code PHONE},
     * {@code NUMERIC}, or {@code ALPHANUMERIC}.
     */
    String preset() default "DEFAULT";

    /**
     * Whether to append optional security payloads such as quotes, script tags,
     * SQL fragments, and Unicode emoji.
     */
    boolean includeSecurityPayloads() default false;
}
