package common.extensions;

import api.dto.admin.CreateUserRequest;
import api.dto.admin.CreateUserResponse;
import com.codeborne.selenide.Selenide;
import common.annotations.UserSession;
import common.storage.UserContext;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import ui.pages.BasePage;

import static ui.pages.BasePage.clearLocalStorage;

public class UserSessionExtensionUI implements BeforeEachCallback, AfterEachCallback {

    @Override
    public void beforeEach(ExtensionContext context) {
        UserSession annotation = context.getRequiredTestMethod()
                .getAnnotation(UserSession.class);

        if (annotation != null) {
            CreateUserResponse user =
                    UserContext.getUser(annotation.authAsNumberUser());

            BasePage.auth(user);
        }
    }

    @Override
    public void afterEach(ExtensionContext context) throws Exception {
        Selenide.closeWebDriver();
    }
}
