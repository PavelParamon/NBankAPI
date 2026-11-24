package tests.api.auth;

import api.dto.UserRole;
import api.dto.admin.CreateUserRequest;
import api.dto.login.LoginUserRequest;
import api.dto.login.LoginUserResponse;
import api.requests.requesters.CrudRequesterAsResponse;
import common.annotations.UserSession;
import common.storage.UserContext;
import org.junit.jupiter.api.Test;
import tests.api.BaseTest;

import static api.assertions.ConstantsAsserts.CHECK_FIELD;
import static api.assertions.ModelsAssert.assertThatModels;
import static api.requests.endpoints.Endpoints.LOGIN;
import static api.specs.RequestSpecs.unauthSpec;
import static api.specs.ResponseSpecs.unAuthSpec;
import static api.steps.AuthSteps.login;
import static common.CommonAssert.assertIsEqualTo;


public class LoginUserTest extends BaseTest {
    
    @Test
    public void adminGetTokenTest() {
        LoginUserRequest loginUserRequest = LoginUserRequest.builder()
                .username("admin")
                .password("admin")
                .build();

        LoginUserResponse loginUserResponse = login(loginUserRequest);
        assertThatModels(loginUserRequest, loginUserResponse).isEqual();
        assertIsEqualTo(loginUserResponse.getRole(), CHECK_FIELD.formatted("role"), UserRole.ADMIN.name());
    }

    @Test
    @UserSession
    public void userGetTokenTest() {
        CreateUserRequest createUserRequest = UserContext.getUser(1);

        LoginUserRequest loginUserRequest = LoginUserRequest.builder()
                .username(createUserRequest.getUsername())
                .password(createUserRequest.getPassword())
                .build();
        LoginUserResponse loginUserResponse = login(loginUserRequest);

        assertThatModels(loginUserRequest, loginUserResponse).isEqual();
        assertIsEqualTo(loginUserResponse.getRole(), CHECK_FIELD.formatted("role"), UserRole.USER.name());
    }

    @Test
    public void negativeGetTokenTest() {
        LoginUserRequest loginUserRequest = LoginUserRequest.builder()
                .username("notExistName")
                .password("notExistPassword123%")
                .build();

        new CrudRequesterAsResponse(LOGIN, unauthSpec(), unAuthSpec("error", "Invalid username or password"))
                .post(loginUserRequest);
    }
}
