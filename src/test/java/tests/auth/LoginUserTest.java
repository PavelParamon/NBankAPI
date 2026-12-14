package tests.auth;

import dto.UserRole;
import dto.account.AccountModel;
import dto.account.customer.ProfileUpdateResponse;
import dto.admin.CreateUserRequest;
import dto.admin.CreateUserResponse;
import dto.login.LoginUserRequest;
import dto.login.LoginUserResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import requests.requesters.CrudRequesterAsModel;
import requests.requesters.CrudRequesterAsResponse;
import tests.BaseTest;
import utils.RandomModelGenerator;

import java.util.List;

import static assertions.CommonAssert.assertHasSize;
import static assertions.CommonAssert.assertIsEqualTo;
import static assertions.ConstantsAsserts.*;
import static assertions.ModelsAssert.assertThatModels;
import static requests.endpoints.Endpoints.*;
import static specs.RequestSpecs.unauthSpec;
import static specs.RequestSpecs.userSpec;
import static specs.ResponseSpecs.successSpec;
import static specs.ResponseSpecs.unAuthSpec;
import static steps.AdminSteps.*;
import static steps.AuthSteps.login;
import static steps.CustomerSteps.getAllAccounts;
import static utils.AuthConstants.*;
import static utils.ErrorConstants.INVALID_CRED;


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

        new CrudRequesterAsResponse(LOGIN, unauthSpec(), unAuthSpec(INVALID_CRED.getErrorKey(), INVALID_CRED.getMessage()))
                .post(loginUserRequest);
        new CrudRequesterAsResponse(CUSTOMER_GET_ACCOUNTS, unauthSpec(), unAuthSpec())
                .get();
        assertHasSize(CHECK_FIELD.formatted(USERS), getAllUsers(), 0);
    }
}
