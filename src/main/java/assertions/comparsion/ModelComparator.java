package assertions.comparsion;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public class ModelComparator {

    public static <A, B> ComparisonResult compareFields(
            A request,
            B response,
            List<ModelComparisonConfigLoader.FieldMapping> fieldMappings
    ) {
        List<Mismatch> mismatches = new ArrayList<>();

        for (var mapping : fieldMappings) {

            Object value1 = getFieldValue(request, mapping.getRequestField());
            Object value2 = getFieldValue(response, mapping.getResponseField());

            boolean matches = mapping.getOperator().compare(value1, value2);

            if (!matches) {
                mismatches.add(new Mismatch(
                        mapping.getRequestField() + " " +
                                mapping.getOperator() + " " +
                                mapping.getResponseField(),
                        value1,
                        value2
                ));
            }
        }

        return new ComparisonResult(mismatches);
    }

    private static Object getFieldValue(Object obj, String fieldName) {
        Class<?> clazz = obj.getClass();
        while (clazz != null) {
            try {
                Field field = clazz.getDeclaredField(fieldName);
                field.setAccessible(true);
                return field.get(obj);
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            } catch (IllegalAccessException e) {
                throw new RuntimeException("Cannot access field: " + fieldName, e);
            }
        }
        throw new RuntimeException("Field not found: " + fieldName + " in class " + obj.getClass().getName());
    }

    public static class ComparisonResult {
        private final List<Mismatch> mismatches;

        public ComparisonResult(List<Mismatch> mismatches) {
            this.mismatches = mismatches;
        }

        public boolean isSuccess() {
            return mismatches.isEmpty();
        }

        public List<Mismatch> getMismatches() {
            return mismatches;
        }

        @Override
        public String toString() {
            if (isSuccess()) {
                return "All fields match.";
            }
            StringBuilder sb = new StringBuilder("Mismatched fields:\n");
            for (Mismatch m : mismatches) {
                sb.append("- ").append(m.fieldName)
                        .append(": expected=").append(m.expected)
                        .append(", actual=").append(m.actual).append("\n");
            }
            return sb.toString();
        }
    }

    public static class Mismatch {
        public final String fieldName;
        public final Object expected;
        public final Object actual;

        public Mismatch(String fieldName, Object expected, Object actual) {
            this.fieldName = fieldName;
            this.expected = expected;
            this.actual = actual;
        }
    }
}