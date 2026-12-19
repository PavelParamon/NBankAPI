package tests.api.auth;

import api.dto.UserRole;
import api.dto.admin.CreateUserRequest;
import api.dto.admin.CreateUserResponse;
import api.dto.login.LoginUserRequest;
import api.dto.login.LoginUserResponse;
import api.requests.requesters.CrudRequesterAsResponse;
import api.utils.RandomModelGenerator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import tests.api.BaseTest;

import static api.assertions.ConstantsAsserts.CHECK_FIELD;
import static api.assertions.ConstantsAsserts.ROLE;
import static api.assertions.ModelsAssert.assertThatModels;
import static api.requests.endpoints.Endpoints.LOGIN;
import static api.specs.RequestSpecs.unauthSpec;
import static api.specs.ResponseSpecs.unAuthSpec;
import static api.steps.api.AdminSteps.createUser;
import static api.steps.api.AdminSteps.deleteUsersById;
import static api.steps.api.AuthSteps.login;
import static api.utils.constants.AuthConstants.ADMIN;
import static api.utils.constants.AuthConstants.NOT_EXIST_USER;
import static api.utils.constants.ErrorConstants.INVALID_CRED;
import static common.CommonAssert.assertIsEqualTo;
import static common.storage.UserContext.clearToken;

public class LoginUserTest extends BaseTest {
    private CreateUserResponse createUserResponse;

    @AfterEach
    void afterEach(TestInfo testInfo) {
        String methodName = testInfo.getTestMethod()
                                    .orElseThrow()
                                    .getName();

        if (methodName.equals("userGetTokenTest")) {
            deleteUsersById(createUserResponse.getId());
            clearToken();
        }
    }

    @Test
    public void adminGetTokenTest() {
        LoginUserRequest loginUserRequest = LoginUserRequest.builder()
                                                            .username(ADMIN.getUsername())
                                                            .password(ADMIN.getPassword())
                                                            .build();

        LoginUserResponse loginUserResponse = login(loginUserRequest);
        assertThatModels(loginUserRequest, loginUserResponse).isEqual();
        assertIsEqualTo(loginUserResponse.getRole(), CHECK_FIELD.formatted(ROLE), UserRole.ADMIN.name());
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
        assertIsEqualTo(loginUserResponse.getRole(), CHECK_FIELD.formatted(ROLE), UserRole.USER.name());
    }

    @Test
    public void negativeGetTokenTest() {
        LoginUserRequest loginUserRequest = LoginUserRequest.builder()
                                                            .username(NOT_EXIST_USER.getUsername())
                                                            .password(NOT_EXIST_USER.getPassword())
                                                            .build();

        new CrudRequesterAsResponse(LOGIN, unauthSpec(), unAuthSpec(INVALID_CRED.getErrorKey(),
                                                                    INVALID_CRED.getMessage()))
            .post(loginUserRequest);
    }
}
