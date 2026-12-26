package io.github.testdesign.internal;

import org.junit.jupiter.api.extension.ParameterContext;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * {@link ParameterContext} adapter over a reflective test-method parameter.
 */
public final class MethodParameterContext implements ParameterContext {

    private final Parameter parameter;
    private final int index;

    private MethodParameterContext(Parameter parameter, int index) {
        this.parameter = parameter;
        this.index = index;
    }

    public static ParameterContext of(Method method, int index) {
        Objects.requireNonNull(method, "method");
        Parameter[] parameters = method.getParameters();
        if (index < 0 || index >= parameters.length) {
            throw new IllegalArgumentException(
                    "Parameter index " + index + " is out of range for method " + method.getName());
        }
        return new MethodParameterContext(parameters[index], index);
    }

    public static List<ParameterContext> all(Method method) {
        Objects.requireNonNull(method, "method");
        Parameter[] parameters = method.getParameters();
        List<ParameterContext> contexts = new ArrayList<>(parameters.length);
        for (int i = 0; i < parameters.length; i++) {
            contexts.add(new MethodParameterContext(parameters[i], i));
        }
        return List.copyOf(contexts);
    }

    @Override
    public Parameter getParameter() {
        return parameter;
    }

    @Override
    public int getIndex() {
        return index;
    }

    @Override
    public Optional<Object> getTarget() {
        return Optional.empty();
    }
}
