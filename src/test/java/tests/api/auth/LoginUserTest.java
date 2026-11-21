package tests.api.auth;

import api.dto.UserRole;
import api.dto.admin.CreateUserRequest;
import api.dto.admin.CreateUserResponse;
import api.dto.login.LoginUserRequest;
import api.dto.login.LoginUserResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import api.requests.requesters.CrudRequesterAsResponse;
import tests.api.BaseTest;
import api.utils.RandomModelGenerator;

import static api.assertions.CommonAssert.assertIsEqualTo;
import static api.assertions.ConstantsAsserts.CHECK_FIELD;
import static api.assertions.ModelsAssert.assertThatModels;
import static api.requests.endpoints.Endpoints.LOGIN;
import static api.specs.RequestSpecs.unauthSpec;
import static api.specs.ResponseSpecs.unAuthSpec;
import static api.steps.AdminSteps.createUser;
import static api.steps.AdminSteps.deleteUsersById;
import static api.steps.AuthSteps.login;


public class LoginUserTest extends BaseTest {

    private CreateUserResponse createUserResponse;

    @AfterEach
    void afterEach(TestInfo testInfo) {
        String methodName = testInfo.getTestMethod()
                .orElseThrow()
                .getName();

        if (methodName.equals("userGetTokenTest")) {
            deleteUsersById(createUserResponse.getId());
        }
    }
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
    public void userGetTokenTest() {
        CreateUserRequest createUserRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        createUserResponse = createUser(createUserRequest);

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
