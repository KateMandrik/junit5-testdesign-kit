package io.github.testdesign.pairwise;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * One input factor of a {@link PairwiseSource} matrix.
 *
 * <p>Values are declared as strings and converted to the matching test-method
 * parameter type.
 */
@Target({})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Factor {

    /**
     * Discrete values of this factor.
     */
    String[] value();
}
