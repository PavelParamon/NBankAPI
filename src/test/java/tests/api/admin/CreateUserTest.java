package tests.api.admin;

import dto.admin.CreateUserRequest;
import dto.admin.CreateUserResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import requests.requesters.CrudRequesterAsResponse;
import tests.api.BaseTest;
import utils.RandomModelGenerator;

import static assertions.ModelsAssert.assertThatModels;
import static requests.endpoints.Endpoints.CREATE_USER;
import static specs.RequestSpecs.adminSpec;
import static specs.ResponseSpecs.badRequestSpec;
import static steps.AdminSteps.createUser;
import static steps.AdminSteps.deleteUsersById;

public class CreateUserTest extends BaseTest {

    private CreateUserResponse createUserResponse;

    @AfterEach
    void afterEach(TestInfo testInfo) {
        String methodName = testInfo.getTestMethod()
                .orElseThrow()
                .getName();

        if (!methodName.equals("negativeCreateUserTest")) {
            deleteUsersById(createUserResponse.getId());
        }
    }

    @Test
    public void createUserTest() {
        CreateUserRequest createUserRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        createUserResponse = createUser(createUserRequest);
        assertThatModels(createUserRequest, createUserResponse).isEqual();
    }

    @ParameterizedTest
    @MethodSource("testData.CreateUserTestData#methodSourceForNegativeCreateUser")
    public void negativeCreateUserTest(String userName, String password, String role, String keyError, String[] errorMessage) {
        CreateUserRequest createUserRequest = CreateUserRequest.builder()
                .username(userName)
                .password(password)
                .role(role)
                .build();

        new CrudRequesterAsResponse(CREATE_USER, adminSpec(), badRequestSpec(keyError, errorMessage))
                .post(createUserRequest);
    }

    @Test
    public void createDuplicateUserTest() {
        CreateUserRequest createUserRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        createUserResponse = createUser(createUserRequest);
        new CrudRequesterAsResponse(CREATE_USER, adminSpec(), badRequestSpec("Error: Username '%s' already exists.".formatted(createUserRequest.getUsername())))
                .post(createUserRequest);
    }
}
