package tests.ui;

import api.dto.account.customer.ProfileModel;
import api.dto.admin.CreateUserRequest;
import api.utils.RandomModelGenerator;
import common.annotations.AdminSession;
import org.junit.jupiter.api.Test;
import ui.pages.AdminPanel;
import ui.pages.AlertMessage;

import java.util.Objects;

import static api.assertions.ModelsAssert.assertThatModels;
import static api.steps.AdminSteps.getAllUsers;
import static common.CommonAssert.assertIsEqualTo;

public class CreateUserTest extends BaseUITest {

    @Test
    @AdminSession
    public void adminCanCreateUserTest() {
        CreateUserRequest newUser = RandomModelGenerator.generate(CreateUserRequest.class);
        assertIsEqualTo(new AdminPanel().open().createNewUser(newUser)
                        .checkAlertMessageAndAccept(AlertMessage.USER_CREATED_SUCCESSFULLY.getMessage())
                        .getAllUsers().stream().anyMatch(userBadge -> userBadge.getUsername().equals(newUser.getUsername())),
                "",
                true);

        ProfileModel profileFirstUser = getAllUsers().stream()
                .filter(profileModel -> Objects.equals(profileModel.getUsername(), newUser.getUsername()))
                .findFirst().orElseThrow();
        assertThatModels(profileFirstUser, newUser).isEqual();
    }

    @Test
    @AdminSession
    public void adminCanNotCreateUserTest() {
        CreateUserRequest newUser = RandomModelGenerator.generate(CreateUserRequest.class);
        newUser.setUsername("a");
        assertIsEqualTo(new AdminPanel().open().createNewUser(newUser)
                        .checkAlertMessageAndAccept(AlertMessage.USER_MUST_BE_BETWEEN_3_15_CHARACTERS.getMessage())
                        .getAllUsers().stream().noneMatch(userBadge -> userBadge.getUsername().equals(newUser.getUsername())),
                "",
                true);

        boolean notExistUSer = getAllUsers().stream()
                .filter(profileModel -> Objects.equals(profileModel.getUsername(), newUser.getUsername()))
                .findFirst().isEmpty();
        assertIsEqualTo(notExistUSer, "", true);
    }
}
