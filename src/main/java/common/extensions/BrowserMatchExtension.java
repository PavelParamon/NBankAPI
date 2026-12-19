package common.extensions;

import com.codeborne.selenide.Configuration;
import common.annotations.Browsers;
import org.junit.jupiter.api.extension.ConditionEvaluationResult;
import org.junit.jupiter.api.extension.ExecutionCondition;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.util.Arrays;

public class BrowserMatchExtension implements ExecutionCondition {
    @Override
    public ConditionEvaluationResult evaluateExecutionCondition(ExtensionContext context) {
        Browsers annotation = context.getElement()
                                     .map(el -> el.getAnnotation(Browsers.class))
                                     .orElse(null);
        if (annotation == null) {
            return ConditionEvaluationResult.enabled("Нет ограничений к барузеру");
        }

        String currentBrowser = Configuration.browser;
        boolean matches = Arrays.stream(annotation.value())
                                .anyMatch(browser -> browser.equalsIgnoreCase(currentBrowser));

        if (matches) {
            return ConditionEvaluationResult.enabled("Текущий браузер удовлетворяет условию: %s"
                                                         .formatted(currentBrowser));
        } else {
            return ConditionEvaluationResult.disabled("Текущий браузер: %s не удовлетворяет условию: %s"
                                                          .formatted(currentBrowser,
                                                                     Arrays.toString(annotation.value())));
        }
    }
}
