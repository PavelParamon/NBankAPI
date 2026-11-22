package tests.ui;

import api.dto.admin.CreateUserRequest;
import api.utils.RandomModelGenerator;
import com.codeborne.selenide.Condition;
import common.annotations.Browsers;
import org.junit.jupiter.api.Test;
import ui.pages.AdminPanel;
import ui.pages.LoginPage;
import ui.pages.UserDashboard;

import static api.dto.admin.CreateUserRequest.getAdminUser;
import static api.steps.AdminSteps.createUser;

public class LoginUserTest extends BaseUITest {

    @Test
    @Browsers({"chrome"})
    public void adminCanLoginWithCorrectDateTest() {
        CreateUserRequest admin = getAdminUser();

        new LoginPage().open()
                .login(admin.getUsername(), admin.getPassword())
                .getPage(AdminPanel.class)
                .getAdminPanelText().shouldBe(Condition.visible);
    }

    @Test
    public void userCanLoginWithCorrectDateTest() {
        CreateUserRequest user = RandomModelGenerator.generate(CreateUserRequest.class);
        createUser(user);

        new LoginPage().open()
                .login(user.getUsername(), user.getPassword())
                .getPage(UserDashboard.class)
                .getWelcomeText().shouldBe(Condition.visible).shouldHave(Condition.text("Welcome, noname!"));
    }
}
