package io.github.testdesign.pairwise;

import io.github.testdesign.internal.MethodParameterContext;
import io.github.testdesign.internal.TypeConverter;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolutionException;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.ArgumentsProvider;
import org.junit.jupiter.params.support.AnnotationConsumer;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * {@link ArgumentsProvider} for {@link PairwiseSource}.
 */
public final class PairwiseArgumentsProvider
        implements ArgumentsProvider, AnnotationConsumer<PairwiseSource> {

    private PairwiseSource annotation;

    @Override
    public void accept(PairwiseSource annotation) {
        this.annotation = annotation;
    }

    @Override
    public Stream<? extends Arguments> provideArguments(ExtensionContext context) {
        Method method = context.getRequiredTestMethod();
        PairwiseSource source = annotation != null ? annotation : method.getAnnotation(PairwiseSource.class);
        if (source == null) {
            throw new ParameterResolutionException("@PairwiseSource is missing on method " + method.getName());
        }

        List<ParameterContext> parameters = MethodParameterContext.all(method);
        Factor[] factors = source.value();
        if (parameters.size() != factors.length) {
            throw new ParameterResolutionException(
                    "@PairwiseSource declares " + factors.length + " factors, but method "
                            + method.getName() + " has " + parameters.size() + " parameters");
        }

        List<String[]> suite = PairwiseGenerator.generate(PairwiseGenerator.copyFactors(factors));
        List<Arguments> arguments = new ArrayList<>(suite.size());
        for (String[] row : suite) {
            Object[] converted = new Object[row.length];
            for (int i = 0; i < row.length; i++) {
                Class<?> targetType = parameters.get(i).getParameter().getType();
                converted[i] = TypeConverter.convertText(row[i], targetType);
            }
            arguments.add(Arguments.arguments(converted));
        }
        return arguments.stream();
    }
}
