package io.github.testdesign.decision;

import org.junit.jupiter.params.provider.ArgumentsSource;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Decision Table Testing arguments source.
 *
 * <p>Each row has the form {@code "cond1, cond2 -> result"}. The wildcard
 * {@code *} expands to both {@code true} and {@code false}. The result after
 * {@code ->} is converted to the last test-method parameter type.
 *
 * <p>Example:
 * <pre>{@code
 * @DecisionTableSource({
 *     "true, true -> APPROVED",
 *     "true, false -> MANUAL_REVIEW",
 *     "false, * -> REJECTED"
 * })
 * }</pre>
 */
@Target({ElementType.METHOD, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@ArgumentsSource(DecisionTableArgumentsProvider.class)
public @interface DecisionTableSource {

    /**
     * Decision-table rows.
     */
    String[] value();
}
