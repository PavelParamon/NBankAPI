package api.assertions.comparsion;

import java.lang.reflect.Array;
import java.util.Collection;
import java.util.Map;
import java.util.Objects;

public enum ComparisonOperator {
    EQUALS(false),
    NOT_EQUALS(false),
    NOT_EMPTY(true),
    NOT_NULL(true);

    private final boolean unary;

    ComparisonOperator(boolean unary) {
        this.unary = unary;
    }

    public boolean isUnary() {
        return unary;
    }

    public boolean compare(Object first, Object second) {
        return switch (this) {
            case EQUALS -> Objects.equals(first, second);
            case NOT_EQUALS -> !Objects.equals(first, second);
            case NOT_EMPTY -> isNotEmpty(first);
            case NOT_NULL -> first != null;
        };
    }

    private boolean isNotEmpty(Object value) {
        return switch (value) {
            case null -> false;
            case Collection<?> collection -> !collection.isEmpty();
            case Map<?, ?> map -> !map.isEmpty();
            case String string -> !string.isBlank();
            default -> {
                if (value.getClass().isArray()) {
                    yield Array.getLength(value) > 0;
                }

                throw new IllegalArgumentException(
                        "NOT_EMPTY operator does not support type: "
                                + value.getClass().getName()
                );
            }
        };
    }
}