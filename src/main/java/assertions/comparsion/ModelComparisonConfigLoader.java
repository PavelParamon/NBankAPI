package assertions.comparsion;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;

public class ModelComparisonConfigLoader {

    private final Map<String, ComparisonRule> rules = new HashMap<>();

    public ModelComparisonConfigLoader(String configFile) {
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(configFile)) {
            if (input == null) {
                throw new IllegalArgumentException("Config file not found: " + configFile);
            }
            Properties props = new Properties();
            props.load(input);
            for (String key : props.stringPropertyNames()) {
                String[] target = props.getProperty(key).split(":");
                if (target.length != 2) continue;

                String responseClassName = target[0].trim();
                List<String> fields = Arrays.asList(target[1].split(","));

                rules.put(key.trim(), new ComparisonRule(responseClassName, fields));
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to load DTO comparison config", e);
        }
    }

    public ComparisonRule getRuleFor(Class<?> requestClass) {
        return rules.get(requestClass.getSimpleName());
    }

    public static class ComparisonRule {

        private final String responseClassSimpleName;
        private final List<FieldMapping> fieldMappings;

        public ComparisonRule(String responseClassSimpleName, List<String> fieldPairs) {
            this.responseClassSimpleName = responseClassSimpleName;
            this.fieldMappings = new ArrayList<>();

            for (String pair : fieldPairs) {

                String operator;

                if (pair.contains("!=")) {
                    operator = "!=";
                } else if (pair.contains("=")) {
                    operator = "=";
                } else {
                    throw new IllegalArgumentException(
                            "Invalid field mapping: " + pair
                    );
                }

                String[] parts = pair.split(
                        operator.equals("!=") ? "!=" : "=",
                        2
                );

                String requestField = parts[0].trim();
                String responseField = parts[1].trim();

                ComparisonOperator comparisonOperator =
                        operator.equals("!=")
                                ? ComparisonOperator.NOT_EQUALS
                                : ComparisonOperator.EQUALS;

                fieldMappings.add(new FieldMapping(
                        requestField,
                        responseField,
                        comparisonOperator
                ));
            }
        }

        public String getResponseClassSimpleName() {
            return responseClassSimpleName;
        }

        public List<FieldMapping> getFieldMappings() {
            return fieldMappings;
        }
    }

    @Getter
    @AllArgsConstructor
    public static class FieldMapping {
        private final String requestField;
        private final String responseField;
        private final ComparisonOperator operator;
    }
}



