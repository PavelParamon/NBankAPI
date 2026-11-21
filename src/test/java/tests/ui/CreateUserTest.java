package tests.ui;

import api.dto.account.customer.ProfileModel;
import api.dto.admin.CreateUserRequest;
import api.utils.RandomModelGenerator;
import com.codeborne.selenide.Condition;
import org.junit.jupiter.api.Test;
import ui.pages.AdminPanel;
import ui.pages.AlertMessage;

import java.util.Objects;

import static api.assertions.ModelsAssert.assertThatModels;
import static api.dto.admin.CreateUserRequest.getAdminUser;
import static api.steps.AdminSteps.getAllUsers;
import static common.CommonAssert.assertIsEqualTo;

public class CreateUserTest extends BaseUITest {

    @Test
    public void adminCanCreateUserTest() {
        CreateUserRequest admin = getAdminUser();
        auth(admin);

        CreateUserRequest newUser = RandomModelGenerator.generate(CreateUserRequest.class);
        new AdminPanel().open().createNewUser(newUser)
                .checkAlertMessageAndAccept(AlertMessage.USER_CREATED_SUCCESSFULLY.getMessage())
                .getAllUsers().findBy(Condition.exactText(newUser.getUsername() + "\nUSER")).shouldBe(Condition.visible);

        ProfileModel profileFirstUser = getAllUsers().stream()
                .filter(profileModel -> Objects.equals(profileModel.getUsername(), newUser.getUsername()))
                .findFirst().orElseThrow();
        assertThatModels(profileFirstUser, newUser).isEqual();
    }

    @Test
    public void adminCanNotCreateUserTest() {
        CreateUserRequest admin = getAdminUser();
        auth(admin);

        CreateUserRequest newUser = RandomModelGenerator.generate(CreateUserRequest.class);
        newUser.setUsername("a");
        new AdminPanel().open().createNewUser(newUser)
                .checkAlertMessageAndAccept(AlertMessage.USER_MUST_BE_BETWEEN_3_15_CHARACTERS.getMessage())
                .getAllUsers().findBy(Condition.exactText(newUser.getUsername() + "\nUSER")).shouldNotBe(Condition.exist);

        boolean notExistUSer = getAllUsers().stream()
                .filter(profileModel -> Objects.equals(profileModel.getUsername(), newUser.getUsername()))
                .findFirst().isEmpty();
        assertIsEqualTo(notExistUSer, "", true);
    }
}
