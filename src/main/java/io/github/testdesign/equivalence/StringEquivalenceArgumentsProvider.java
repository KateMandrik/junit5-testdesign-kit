package io.github.testdesign.equivalence;

import io.github.testdesign.internal.MethodParameterContext;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolutionException;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.ArgumentsProvider;
import org.junit.jupiter.params.support.AnnotationConsumer;

import java.lang.reflect.Method;
import java.util.List;
import java.util.stream.Stream;

/**
 * {@link ArgumentsProvider} for {@link StringEquivalenceSource}.
 *
 * <p>Inspects the test-method signature through {@link ParameterContext} and
 * supports {@code (String value)} or
 * {@code (String value, boolean isValid, String caseDescription)}.
 */
public final class StringEquivalenceArgumentsProvider
        implements ArgumentsProvider, AnnotationConsumer<StringEquivalenceSource> {

    private StringEquivalenceSource annotation;

    @Override
    public void accept(StringEquivalenceSource annotation) {
        this.annotation = annotation;
    }

    @Override
    public Stream<? extends Arguments> provideArguments(ExtensionContext context) {
        Method method = context.getRequiredTestMethod();
        StringEquivalenceSource source = annotation != null
                ? annotation
                : method.getAnnotation(StringEquivalenceSource.class);
        if (source == null) {
            throw new ParameterResolutionException(
                    "@StringEquivalenceSource is missing on method " + method.getName());
        }

        List<ParameterContext> parameters = MethodParameterContext.all(method);
        validateSignature(parameters, method.getName());
        boolean expanded = parameters.size() == 3;
        List<StringCase> cases = StringEquivalenceGenerator.generate(source);

        return cases.stream().map(stringCase -> expanded
                ? Arguments.arguments(stringCase.value(), stringCase.valid(), stringCase.caseDescription())
                : Arguments.arguments(stringCase.value()));
    }

    private static void validateSignature(List<ParameterContext> parameters, String methodName) {
        if (parameters.isEmpty()) {
            throw new ParameterResolutionException(
                    "@StringEquivalenceSource requires a String parameter, method: " + methodName);
        }
        ParameterContext first = parameters.get(0);
        if (first.getIndex() != 0 || first.getParameter().getType() != String.class) {
            throw new ParameterResolutionException(
                    "The first @StringEquivalenceSource parameter must be String, method: " + methodName);
        }
        if (parameters.size() == 1) {
            return;
        }
        if (parameters.size() != 3) {
            throw new ParameterResolutionException(
                    "@StringEquivalenceSource supports (String value) or "
                            + "(String value, boolean isValid, String caseDescription), method: " + methodName);
        }
        Class<?> validityType = parameters.get(1).getParameter().getType();
        Class<?> descriptionType = parameters.get(2).getParameter().getType();
        boolean validityOk = validityType == boolean.class || validityType == Boolean.class;
        if (!validityOk || descriptionType != String.class) {
            throw new ParameterResolutionException(
                    "Expanded @StringEquivalenceSource signature must be "
                            + "(String value, boolean isValid, String caseDescription)");
        }
    }
}
