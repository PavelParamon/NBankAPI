package common.extensions;

import api.dto.admin.CreateUserRequest;
import api.utils.RandomModelGenerator;
import common.annotations.UserSession;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import ui.pages.BasePage;

import java.util.LinkedList;
import java.util.List;

import static api.steps.AdminSteps.createUser;

public class UserSessionExtension implements BeforeEachCallback {
    @Override
    public void beforeEach(ExtensionContext context) throws Exception {
        UserSession annotation = context.getRequiredTestMethod().getAnnotation(UserSession.class);
        if (annotation != null) {
            int userCount = annotation.value();

            List<CreateUserRequest> users = new LinkedList<>();

            for (int i = 0; i < userCount; i++) {
                CreateUserRequest createUserRequest = RandomModelGenerator.generate(CreateUserRequest.class);
                createUser(createUserRequest);
                users.add(createUserRequest);
            }

            int authAsUser = annotation.auth();
            BasePage.auth(users.get(authAsUser - 1));
        }

    }
}
