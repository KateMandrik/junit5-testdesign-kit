package io.github.testdesign.boundary;

import io.github.testdesign.internal.MethodParameterContext;
import io.github.testdesign.internal.TypeConverter;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolutionException;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.ArgumentsProvider;
import org.junit.jupiter.params.support.AnnotationConsumer;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * {@link ArgumentsProvider} for {@link DecimalBoundarySource}.
 */
public final class DecimalBoundaryArgumentsProvider
        implements ArgumentsProvider, AnnotationConsumer<DecimalBoundarySource> {

    private DecimalBoundarySource annotation;

    @Override
    public void accept(DecimalBoundarySource annotation) {
        this.annotation = annotation;
    }

    @Override
    public Stream<? extends Arguments> provideArguments(ExtensionContext context) {
        Method method = context.getRequiredTestMethod();
        DecimalBoundarySource source = annotation != null
                ? annotation
                : method.getAnnotation(DecimalBoundarySource.class);
        if (source == null) {
            throw new ParameterResolutionException("@DecimalBoundarySource is missing on method " + method.getName());
        }
        if (method.getParameterCount() < 1) {
            throw new ParameterResolutionException("@DecimalBoundarySource requires a value parameter");
        }

        ParameterContext firstParameter = MethodParameterContext.of(method, 0);
        Class<?> targetType = firstParameter.getParameter().getType();
        List<Arguments> arguments = new ArrayList<>();
        for (BigDecimal point : BoundaryValueGenerator.decimalPoints(source.min(), source.max(), source.step())) {
            arguments.add(Arguments.arguments(TypeConverter.convertDecimal(point, targetType)));
        }
        if (source.includeNull()) {
            if (!TypeConverter.isNullable(targetType)) {
                throw new ParameterResolutionException(
                        "@DecimalBoundarySource includeNull=true cannot be used with primitive " + targetType.getName());
            }
            arguments.add(Arguments.arguments((Object) null));
        }
        return arguments.stream();
    }
}
