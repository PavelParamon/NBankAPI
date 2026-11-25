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

import static api.assertions.ConstantsAsserts.CHECK_FIELD;
import static api.assertions.ConstantsAsserts.USERS;
import static api.assertions.ModelsAssert.assertThatModels;
import static api.requests.endpoints.Endpoints.CREATE_USER;
import static api.specs.RequestSpecs.adminSpec;
import static api.specs.ResponseSpecs.badRequestSpec;
import static api.steps.AdminSteps.*;
import static common.CommonAssert.assertHasSize;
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
        int countUsersBefore = getAllUsers().size();
        CreateUserRequest createUserRequest = CreateUserRequest.builder()
                .username(userName)
                .password(password)
                .role(role)
                .build();

        new CrudRequesterAsResponse(CREATE_USER, adminSpec(), badRequestSpec(keyError, errorMessage))
                .post(createUserRequest);
        assertHasSize(CHECK_FIELD.formatted(USERS), getAllUsers(), countUsersBefore);
    }

    @Test
    public void createDuplicateUserTest() {
        CreateUserRequest createUserRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        createUserResponse = createUser(createUserRequest);
        int countUsersBefore = getAllUsers().size();
        assertHasSize(CHECK_FIELD.formatted(USERS), getAllUsers(), countUsersBefore);
        new CrudRequesterAsResponse(CREATE_USER, adminSpec(), badRequestSpec(USER_ALREADY_EXIST.getMessage().formatted(createUserRequest.getUsername())))
                .post(createUserRequest);
        assertHasSize(CHECK_FIELD.formatted(USERS), getAllUsers(), countUsersBefore);
    }
}
