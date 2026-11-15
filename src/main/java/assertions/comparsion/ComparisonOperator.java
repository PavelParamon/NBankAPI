package assertions.comparsion;

import java.util.Objects;

public enum ComparisonOperator {
    EQUALS,
    NOT_EQUALS;

    public boolean compare(Object first, Object second) {
        return switch (this) {
            case EQUALS -> Objects.equals(first, second);
            case NOT_EQUALS -> !Objects.equals(first, second);
        };
    }
}