package io.github.testdesign.decision;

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
 * {@link ArgumentsProvider} for {@link DecisionTableSource}.
 */
public final class DecisionTableArgumentsProvider
        implements ArgumentsProvider, AnnotationConsumer<DecisionTableSource> {

    private DecisionTableSource annotation;

    @Override
    public void accept(DecisionTableSource annotation) {
        this.annotation = annotation;
    }

    @Override
    public Stream<? extends Arguments> provideArguments(ExtensionContext context) {
        Method method = context.getRequiredTestMethod();
        DecisionTableSource source = annotation != null
                ? annotation
                : method.getAnnotation(DecisionTableSource.class);
        if (source == null) {
            throw new ParameterResolutionException("@DecisionTableSource is missing on method " + method.getName());
        }

        List<ParameterContext> parameters = MethodParameterContext.all(method);
        if (parameters.size() < 2) {
            throw new ParameterResolutionException(
                    "@DecisionTableSource requires at least one condition parameter and a result parameter");
        }

        List<DecisionTableParser.DecisionCase> cases = DecisionTableParser.parse(source.value());
        int conditionCount = parameters.size() - 1;
        Class<?> resultType = parameters.get(parameters.size() - 1).getParameter().getType();

        for (int i = 0; i < conditionCount; i++) {
            Class<?> conditionType = parameters.get(i).getParameter().getType();
            if (conditionType != boolean.class && conditionType != Boolean.class) {
                throw new ParameterResolutionException(
                        "Decision table condition parameter " + i + " must be boolean or Boolean");
            }
        }

        List<Arguments> arguments = new ArrayList<>(cases.size());
        for (DecisionTableParser.DecisionCase decisionCase : cases) {
            if (decisionCase.conditions().length != conditionCount) {
                throw new ParameterResolutionException(
                        "Decision table declares " + decisionCase.conditions().length
                                + " conditions, but method " + method.getName()
                                + " has " + conditionCount + " condition parameters");
            }
            Object[] row = new Object[parameters.size()];
            for (int i = 0; i < conditionCount; i++) {
                row[i] = decisionCase.conditions()[i];
            }
            row[conditionCount] = TypeConverter.convertText(decisionCase.result(), resultType);
            arguments.add(Arguments.arguments(row));
        }
        return arguments.stream();
    }
}
