package io.github.piotr_janczukowicz.github.sdk.fixtures;

import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;

public final class Payloads {

    private Payloads() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static <T extends Record> T of(final Class<T> type, final Object... leading) {
        final var components = type.getRecordComponents();
        final Class<?>[] types =
                Arrays.stream(components).map(component -> component.getType()).toArray(Class<?>[]::new);
        final Object[] arguments = new Object[types.length];
        System.arraycopy(leading, 0, arguments, 0, leading.length);
        try {
            return type.getDeclaredConstructor(types).newInstance(arguments);
        } catch (InvocationTargetException failure) {
            throw new IllegalStateException(failure.getCause());
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException(failure);
        }
    }
}
