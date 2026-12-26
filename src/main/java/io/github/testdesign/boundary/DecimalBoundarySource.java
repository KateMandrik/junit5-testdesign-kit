package io.github.testdesign.boundary;

import org.junit.jupiter.params.provider.ArgumentsSource;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Decimal Boundary Value Analysis for {@link java.math.BigDecimal} and {@code double}.
 *
 * <p>Emits {@code min - step}, {@code min}, {@code min + step},
 * {@code max - step}, {@code max}, {@code max + step}.
 */
@Target({ElementType.METHOD, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@ArgumentsSource(DecimalBoundaryArgumentsProvider.class)
public @interface DecimalBoundarySource {

    /**
     * Inclusive lower bound as a decimal string, for example {@code "0.00"}.
     */
    String min();

    /**
     * Inclusive upper bound as a decimal string, for example {@code "100.00"}.
     */
    String max();

    /**
     * Positive increment used to step off each bound, for example {@code "0.01"}.
     */
    String step();

    /**
     * Whether to append a {@code null} argument for reference types.
     */
    boolean includeNull() default false;
}
