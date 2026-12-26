package io.github.testdesign.boundary;

import org.junit.jupiter.params.provider.ArgumentsSource;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Boundary Value Analysis (BVA) arguments source.
 *
 * <p>Six-point BVA emits {@code min - 1}, {@code min}, {@code min + 1},
 * {@code max - 1}, {@code max}, {@code max + 1}. Four-point BVA emits
 * {@code min - 1}, {@code min}, {@code max}, {@code max + 1}.
 *
 * <p>The first test-method parameter type is resolved through
 * {@link org.junit.jupiter.api.extension.ParameterContext} and may be
 * {@code int}, {@code Integer}, {@code long}, {@code Long}, {@code double},
 * {@code Double}, {@link java.math.BigDecimal}, or {@link String}.
 */
@Target({ElementType.METHOD, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@ArgumentsSource(BoundaryArgumentsProvider.class)
public @interface BoundarySource {

    /**
     * Inclusive lower bound of the valid range.
     */
    long min();

    /**
     * Inclusive upper bound of the valid range.
     */
    long max();

    /**
     * Whether to append a {@code null} argument for reference types.
     */
    boolean includeNull() default false;

    /**
     * {@code true} for classical six-point BVA, {@code false} for four-point BVA.
     */
    boolean sixPoint() default true;
}
