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
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * {@link ArgumentsProvider} for {@link BoundarySource}.
 */
public final class BoundaryArgumentsProvider
        implements ArgumentsProvider, AnnotationConsumer<BoundarySource> {

    private BoundarySource annotation;

    @Override
    public void accept(BoundarySource annotation) {
        this.annotation = annotation;
    }

    @Override
    public Stream<? extends Arguments> provideArguments(ExtensionContext context) {
        Method method = context.getRequiredTestMethod();
        BoundarySource source = annotation != null ? annotation : method.getAnnotation(BoundarySource.class);
        if (source == null) {
            throw new ParameterResolutionException("@BoundarySource is missing on method " + method.getName());
        }
        if (method.getParameterCount() < 1) {
            throw new ParameterResolutionException("@BoundarySource requires a value parameter");
        }

        ParameterContext firstParameter = MethodParameterContext.of(method, 0);
        Class<?> targetType = firstParameter.getParameter().getType();
        List<Arguments> arguments = new ArrayList<>();
        for (Long point : BoundaryValueGenerator.integralPoints(source.min(), source.max(), source.sixPoint())) {
            arguments.add(Arguments.arguments(TypeConverter.convertLong(point, targetType)));
        }
        if (source.includeNull()) {
            if (!TypeConverter.isNullable(targetType)) {
                throw new ParameterResolutionException(
                        "@BoundarySource includeNull=true cannot be used with primitive " + targetType.getName());
            }
            arguments.add(Arguments.arguments((Object) null));
        }
        return arguments.stream();
    }
}
