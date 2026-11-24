package tests.api.admin;

import api.dto.admin.CreateUserRequest;
import api.dto.admin.CreateUserResponse;
import api.requests.requesters.CrudRequesterAsResponse;
import api.utils.RandomModelGenerator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import tests.api.BaseTest;

import static api.assertions.ModelsAssert.assertThatModels;
import static api.requests.endpoints.Endpoints.CREATE_USER;
import static api.specs.RequestSpecs.adminSpec;
import static api.specs.ResponseSpecs.badRequestSpec;
import static api.steps.AdminSteps.createUser;
import static api.steps.AdminSteps.deleteUsersById;
import static assertions.CommonAssert.assertHasSize;
import static assertions.ConstantsAsserts.CHECK_FIELD;
import static assertions.ConstantsAsserts.USERS;
import static assertions.ModelsAssert.assertThatModels;
import static requests.endpoints.Endpoints.CREATE_USER;
import static specs.RequestSpecs.adminSpec;
import static specs.ResponseSpecs.badRequestSpec;
import static steps.AdminSteps.*;
import static utils.ErrorConstants.USER_ALREADY_EXIST;
import static common.storage.UserContext.clearToken;

public class CreateUserTest extends BaseTest {

    private CreateUserResponse createUserResponse;

    @AfterEach
    void afterEach(TestInfo testInfo) {
        String methodName = testInfo.getTestMethod()
                .orElseThrow()
                .getName();

        if (!methodName.equals("negativeCreateUserTest")) {
            deleteUsersById(createUserResponse.getId());
            clearToken();
        }
    }

    @Test
    public void createUserTest() {
        CreateUserRequest createUserRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        createUserResponse = createUser(createUserRequest);
        assertThatModels(createUserRequest, createUserResponse).isEqual();
    }

    @ParameterizedTest
    @MethodSource("api.testData.CreateUserTestData#methodSourceForNegativeCreateUser")
    public void negativeCreateUserTest(String userName, String password, String role, String keyError, String[] errorMessage) {
        CreateUserRequest createUserRequest = CreateUserRequest.builder()
                .username(userName)
                .password(password)
                .role(role)
                .build();

        new CrudRequesterAsResponse(CREATE_USER, adminSpec(), badRequestSpec(keyError, errorMessage))
                .post(createUserRequest);
        assertHasSize(CHECK_FIELD.formatted(USERS), getAllUsers(), 0);
    }

    @Test
    public void createDuplicateUserTest() {
        CreateUserRequest createUserRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        createUserResponse = createUser(createUserRequest);
        assertHasSize(CHECK_FIELD.formatted(USERS), getAllUsers(), 1);
        new CrudRequesterAsResponse(CREATE_USER, adminSpec(), badRequestSpec(USER_ALREADY_EXIST.getMessage().formatted(createUserRequest.getUsername())))
                .post(createUserRequest);
        assertHasSize(CHECK_FIELD.formatted(USERS), getAllUsers(), 1);
    }
}
