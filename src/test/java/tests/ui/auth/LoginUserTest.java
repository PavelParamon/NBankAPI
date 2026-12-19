package tests.ui.auth;

import api.configs.Config;
import api.dto.admin.CreateUserRequest;
import api.utils.RandomModelGenerator;
import com.codeborne.selenide.Condition;
import common.annotations.Browsers;
import org.junit.jupiter.api.Test;
import tests.ui.BaseUITest;
import ui.pages.AdminPanel;
import ui.pages.LoginPage;
import ui.pages.UserDashboard;

import static api.dto.admin.CreateUserRequest.getAdminUser;
import static api.steps.api.AdminSteps.createUser;
import static ui.pages.UserDashboard.WELCOME_TEXT;

public class LoginUserTest extends BaseUITest {

    @Test
    @Browsers({"chrome"})
    public void adminCanLoginWithCorrectDateTest() {
        CreateUserRequest admin = getAdminUser();

        new LoginPage().open()
                       .login(admin.getUsername(), admin.getPassword())
                       .getPage(AdminPanel.class)
                       .getAdminPanelText().shouldNotBe(Condition.visible);
    }

    @Test
    public void userCanLoginWithCorrectDateTest() {
        CreateUserRequest user = RandomModelGenerator.generate(CreateUserRequest.class);
        createUser(user);

        new LoginPage().open()
                       .login(user.getUsername(), user.getPassword())
                       .getPage(UserDashboard.class)
                       .getWelcomeText()
                       .shouldBe(Condition.visible)
                       .shouldHave(Condition.text(WELCOME_TEXT.formatted(Config.getProperty("user.name.default"))));
    }
}
