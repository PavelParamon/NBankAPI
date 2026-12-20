package api.assertions;

import io.qameta.allure.Step;

import static api.assertions.ConstantsAsserts.CHECK_FIELD;
import static api.steps.api.AdminSteps.getAllUsers;
import static common.CommonAssert.assertIsEqualTo;

public abstract class UserAssert {

    @Step("Валидация кол-ва: {1} пользователей по имени {0}")
    public static void assertCountUserByName(String userName, long expectedCount) {
        long actualCount = getAllUsers().stream()
                                        .filter(user -> user.getUsername().equals(userName))
                                        .count();

        assertIsEqualTo(actualCount, CHECK_FIELD.formatted(userName), expectedCount);
    }
}
