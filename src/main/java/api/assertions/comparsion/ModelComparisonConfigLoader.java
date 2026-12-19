package api.assertions.comparsion;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ModelComparisonConfigLoader {

    private final Map<String, List<ComparisonRule>> rules = new HashMap<>();

    public ModelComparisonConfigLoader(String configFile) {
        try (InputStream input =
                 getClass().getClassLoader().getResourceAsStream(configFile)) {

            if (input == null) {
                throw new IllegalArgumentException(
                    "Config file not found: " + configFile
                );
            }

            try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(input, StandardCharsets.UTF_8))) {

                String line;

                while ((line = reader.readLine()) != null) {
                    line = line.trim();

                    if (line.isEmpty() || line.startsWith("#")) {
                        continue;
                    }

                    String[] target = line.split("=", 2);

                    if (target.length != 2) {
                        throw new IllegalArgumentException(
                            "Invalid comparison rule: " + line
                        );
                    }

                    String actualClassName = target[0].trim();
                    String[] ruleParts = target[1].split(":", 2);

                    if (ruleParts.length != 2) {
                        throw new IllegalArgumentException(
                            "Invalid comparison rule: " + line
                        );
                    }

                    String expectedClassName = ruleParts[0].trim();

                    List<String> mappings = Arrays.asList(
                        ruleParts[1].split(",")
                    );

                    ComparisonRule rule = new ComparisonRule(
                        expectedClassName,
                        mappings
                    );

                    rules.computeIfAbsent(
                        actualClassName,
                        key -> new ArrayList<>()
                    ).add(rule);
                }
            }

        } catch (IOException e) {
            throw new RuntimeException(
                "Failed to load DTO comparison config", e
            );
        }
    }

    private static FieldMapping parseFieldMapping(String mapping) {
        String[] parts = mapping.trim().split("\\s+");

        if (parts.length != 2 && parts.length != 3) {
            throw new IllegalArgumentException(
                "Invalid field mapping: " + mapping
            );
        }

        String actualField = parts[0];

        ComparisonOperator operator;

        try {
            operator = ComparisonOperator.valueOf(parts[1]);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                "Unknown comparison operator: " + parts[1], e
            );
        }

        if (parts.length == 2) {
            if (!operator.isUnary()) {
                throw new IllegalArgumentException(
                    "Operator " + operator
                        + " requires an expected field: " + mapping
                );
            }

            return new FieldMapping(actualField, null, operator);
        }

        if (operator.isUnary()) {
            throw new IllegalArgumentException(
                "Operator " + operator
                    + " does not accept an expected field: " + mapping
            );
        }

        return new FieldMapping(
            actualField,
            parts[2],
            operator
        );
    }

    public ComparisonRule getRuleFor(
        Class<?> actualClass,
        Class<?> expectedClass
    ) {
        String actualClassName = actualClass.getSimpleName();
        String expectedClassName = expectedClass.getSimpleName();

        return rules.getOrDefault(
                        actualClassName,
                        Collections.emptyList()
                    )
                    .stream()
                    .filter(rule -> rule.getExpectedClassSimpleName()
                                        .equals(expectedClassName))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException(
                        "Comparison rule not found for actual class "
                            + actualClassName
                            + " and expected class "
                            + expectedClassName
                    ));
    }

    public static class ComparisonRule {

        private final String expectedClassSimpleName;
        private final List<FieldMapping> fieldMappings;

        public ComparisonRule(
            String expectedClassSimpleName,
            List<String> mappings
        ) {
            this.expectedClassSimpleName = expectedClassSimpleName;
            this.fieldMappings = new ArrayList<>();

            for (String mapping : mappings) {
                fieldMappings.add(parseFieldMapping(mapping));
            }
        }

        public String getExpectedClassSimpleName() {
            return expectedClassSimpleName;
        }

        public List<FieldMapping> getFieldMappings() {
            return fieldMappings;
        }
    }

    @Getter
    @AllArgsConstructor
    public static class FieldMapping {
        private final String actualField;
        private final String expectedField;
        private final ComparisonOperator operator;
    }
}
