package api.assertions;

import api.assertions.comparsion.ModelComparator;
import api.assertions.comparsion.ModelComparisonConfigLoader;
import io.qameta.allure.Step;
import org.assertj.core.api.AbstractAssert;

public class ModelsAssert extends AbstractAssert<ModelsAssert, Object> {

    private final Object request;
    private final Object response;

    private ModelsAssert(Object request, Object response) {
        super(request, ModelsAssert.class);
        this.request = request;
        this.response = response;
    }

    @Step("Валидация двух моделей на эквивалентность")
    public static ModelsAssert assertThatModels(Object request, Object response) {
        return new ModelsAssert(request, response);
    }

    public void isEqual() {
        ModelComparisonConfigLoader configLoader = new ModelComparisonConfigLoader("model-comparison.properties");
        ModelComparisonConfigLoader.ComparisonRule rule = configLoader.getRuleFor(
            request.getClass(),
            response.getClass()
        );

        if (rule != null) {
            ModelComparator.ComparisonResult result = ModelComparator.compareFields(
                request,
                response,
                rule.getFieldMappings()
            );

            if (!result.isSuccess()) {
                failWithMessage("Model comparison failed with mismatched fields:\n%s", result);
            }
        } else {
            failWithMessage("No comparison rule found for class %s", request.getClass().getSimpleName());
        }
    }
}