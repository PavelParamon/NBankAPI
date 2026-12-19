package common.extensions;

import common.annotations.AdminSession;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

import static ui.pages.BasePage.authAsAdmin;

public class AdminSessionExtension implements BeforeEachCallback {
    @Override
    public void beforeEach(ExtensionContext context) throws Exception {
        AdminSession adminSession = context.getRequiredTestMethod().getAnnotation(AdminSession.class);
        if (adminSession != null) {
            authAsAdmin();
        }
    }
}
