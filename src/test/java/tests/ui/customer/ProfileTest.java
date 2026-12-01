package tests.ui.customer;

import api.dto.account.customer.ProfileModel;
import com.codeborne.selenide.Condition;
import common.annotations.UserSession;
import common.storage.UserContext;
import org.junit.jupiter.api.Test;
import tests.ui.BaseUITest;
import ui.pages.UserDashboard;

import static api.assertions.ConstantsAsserts.CHECK_FIELD;
import static api.assertions.ConstantsAsserts.NAME;
import static api.steps.api.CustomerSteps.getProfile;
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
                .checkAlertMessageAndAccept(NAME_UPDATE_SUCCESSFULLY.getMessage())
                .getPage(UserDashboard.class).open()
                .getWelcomeText().shouldBe(Condition.visible).shouldHave(Condition.text(WELCOME_TEXT.formatted(newName)));

        ProfileModel profile = getProfile(UserContext.getUser(1));
        assertIsEqualTo(profile.getName(), CHECK_FIELD.formatted(NAME), newName);
    }

    @Test
    @UserSession
    public void userCanNotChangeNameTest() {
        String newName = "NewName";

        new UserDashboard()
                .open()
                .openEditProfile()
                .editProfile(newName)
                .checkAlertMessageAndAccept(NAME_UPDATE_ERROR.getMessage())
                .getPage(UserDashboard.class).open()
                .verifyWelcomeTextAsDefaultName();

        ProfileModel profile = getProfile(UserContext.getUser(1));
        assertIsEqualTo(profile.getName(), CHECK_FIELD.formatted(NAME), null);

    }
}
