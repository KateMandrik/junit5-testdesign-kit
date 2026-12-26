package io.github.testdesign.pairwise;

import org.junit.jupiter.params.provider.ArgumentsSource;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Pairwise (all-pairs) arguments source.
 *
 * <p>Example:
 * <pre>{@code
 * @PairwiseSource({
 *     @Factor({"Chrome", "Firefox", "Safari", "Edge"}),
 *     @Factor({"Windows", "macOS", "Linux"}),
 *     @Factor({"GUEST", "USER", "ADMIN"})
 * })
 * }</pre>
 */
@Target({ElementType.METHOD, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@ArgumentsSource(PairwiseArgumentsProvider.class)
public @interface PairwiseSource {

    /**
     * Factors in the same order as the test-method parameters.
     */
    Factor[] value();
}
