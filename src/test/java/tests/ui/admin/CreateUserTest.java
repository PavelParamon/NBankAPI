package tests.ui.admin;

import api.dto.account.customer.ProfileModel;
import api.dto.admin.CreateUserRequest;
import api.utils.RandomModelGenerator;
import common.annotations.AdminSession;
import org.junit.jupiter.api.Test;
import tests.ui.BaseUITest;
import ui.pages.AdminPanel;
import ui.pages.AlertMessage;

import java.util.Objects;

import static api.assertions.ConstantsAsserts.CHECK_FIELD;
import static api.assertions.ConstantsAsserts.CHECK_NOT_EXIST;
import static api.assertions.ConstantsAsserts.USER;
import static api.assertions.ConstantsAsserts.USERNAME;
import static api.assertions.ModelsAssert.assertThatModels;
import static api.steps.api.AdminSteps.getAllUsers;
import static common.CommonAssert.assertIsEqualTo;
import static common.CommonAssert.assertIsNull;

public class CreateUserTest extends BaseUITest {

    @Test
    @AdminSession
    public void adminCanCreateUserTest() {
        CreateUserRequest newUser = RandomModelGenerator.generate(CreateUserRequest.class);
        new AdminPanel()
            .open()
            .createNewUser(newUser)
            .checkAlertMessageAndAccept(AlertMessage.USER_CREATED_SUCCESSFULLY.getMessage())
            .checkUserIsDisplayed(newUser.getUsername());

        ProfileModel profileFirstUser = getAllUsers().stream()
                                                     .filter(profileModel ->
                                                                 Objects.equals(profileModel.getUsername(),
                                                                                newUser.getUsername()))
                                                     .findFirst().orElseThrow();
        assertThatModels(profileFirstUser, newUser).isEqual();
    }

    @Test
    @AdminSession
    public void adminCanNotCreateUserTest() {
        CreateUserRequest newUser = RandomModelGenerator.generate(CreateUserRequest.class);
        newUser.setUsername("a");
        assertIsEqualTo(new AdminPanel()
                            .open()
                            .createNewUser(newUser)
                            .checkAlertMessageAndAccept(AlertMessage.USER_MUST_BE_BETWEEN_3_15_CHARACTERS.getMessage())
                            .getAllUsers().stream().noneMatch(userBadge -> userBadge.getUsername()
                                                                                    .equals(newUser.getUsername())),
                        CHECK_FIELD.formatted(USERNAME),
                        true);

        ProfileModel notExistUser = getAllUsers().stream()
                                                 .filter(profileModel ->
                                                             Objects.equals(profileModel.getUsername(),
                                                                            newUser.getUsername()))
                                                 .findFirst().orElse(null);
        assertIsNull(CHECK_NOT_EXIST.formatted(USER), notExistUser);
    }
}
