package common.extensions;

import api.dto.admin.CreateUserRequest;
import api.utils.RandomModelGenerator;
import common.annotations.UserSession;
import common.storage.UserContext;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import ui.pages.BasePage;

import java.util.LinkedList;
import java.util.List;

import static api.steps.AdminSteps.*;
import static common.storage.UserContext.clearToken;

public class UserSessionExtension implements BeforeEachCallback, AfterEachCallback {
    @Override
    public void beforeEach(ExtensionContext context) throws Exception {
        UserSession annotation = context.getRequiredTestMethod().getAnnotation(UserSession.class);
        if (annotation != null) {
            int userCount = annotation.countUsers();

            List<CreateUserRequest> users = new LinkedList<>();

            for (int i = 0; i < userCount; i++) {
                CreateUserRequest createUserRequest = RandomModelGenerator.generate(CreateUserRequest.class);
                createUser(createUserRequest);
                users.add(createUserRequest);
            }

            int authAsUser = annotation.authAsNumberUser();
            BasePage.auth(users.get(authAsUser - 1));
        }
    }

    @Override
    public void afterEach(ExtensionContext context) throws Exception {
        UserSession annotation = context.getRequiredTestMethod().getAnnotation(UserSession.class);
        if (annotation != null) {
            for (int i = 1; i <= annotation.countUsers(); i++) {
                int finalI = i;
                deleteUsersById(getAllUsers().stream()
                        .filter(profileModel -> profileModel.getUsername().equals(UserContext.getUser(finalI).getUsername()))
                        .findFirst()
                        .orElseThrow()
                        .getId());
            }
            clearToken();
        }
    }
}
