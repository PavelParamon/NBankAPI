package tests.ui.customer;

import api.configs.Config;
import api.dto.account.customer.ProfileModel;
import com.codeborne.selenide.Condition;
import common.annotations.UserSession;
import common.storage.UserContext;
import org.junit.jupiter.api.Test;
import tests.ui.BaseUITest;
import ui.pages.UserDashboard;

import static api.assertions.ConstantsAsserts.CHECK_FIELD;
import static api.steps.CustomerSteps.getProfile;
import static common.CommonAssert.assertIsEqualTo;
import static ui.pages.AlertMessage.NAME_UPDATE_ERROR;
import static ui.pages.AlertMessage.NAME_UPDATE_SUCCESSFULLY;
import static ui.pages.UserDashboard.WELCOME_TEXT;

public class ProfileTest extends BaseUITest {
    @Test
    @UserSession
    public void userCanChangeNameTest() {
        String newName = "New Name";
        new UserDashboard()
                .open()
                .openEditProfile()
                .editProfile(newName)
                .checkAlertMessageAndAccept(NAME_UPDATE_SUCCESSFULLY.getMessage());
        new UserDashboard()
                .open()
                .getWelcomeText().shouldBe(Condition.visible).shouldHave(Condition.text(WELCOME_TEXT.formatted(newName)));

        ProfileModel profile = getProfile(UserContext.getUser(1));
        assertIsEqualTo(profile.getName(), CHECK_FIELD.formatted("name"), newName);
    }

    @Test
    @UserSession
    public void userCanNotChangeNameTest() {
        String newName = "NewName";
        String defaultName = Config.getProperty("user.name.default");

        new UserDashboard()
                .open()
                .openEditProfile()
                .editProfile(newName)
                .checkAlertMessageAndAccept(NAME_UPDATE_ERROR.getMessage());
        new UserDashboard()
                .open()
                .getWelcomeText().shouldBe(Condition.visible).shouldHave(Condition.text(WELCOME_TEXT.formatted(defaultName)));

        ProfileModel profile = getProfile(UserContext.getUser(1));
        assertIsEqualTo(profile.getName(), CHECK_FIELD.formatted("name"), null);

    }
}
