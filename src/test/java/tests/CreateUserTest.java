package tests;

import assertions.ModelsAssert;
import dto.request.CreateUserRequest;
import dto.response.CreateUserResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import requests.requesters.CrudRequesterAsResponse;
import utils.RandomModelGenerator;

import static requests.endpoints.Endpoints.CREATE_USER;
import static specs.RequestSpecs.adminSpec;
import static specs.ResponseSpecs.badRequestSpec;
import static steps.AdminSteps.createUser;

public class CreateUserTest extends BaseTest {

    @Test
    public void createUserTest() {
        CreateUserRequest createUserRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        CreateUserResponse createUserResponse = createUser(createUserRequest);
        ModelsAssert.assertThatModels(createUserRequest, createUserResponse).compare();
    }

    @ParameterizedTest
    @MethodSource("testData.CreateUserTestData#methodSourceForNegativeCreateUser")
    public void negativeCreateUserTest(String userName, String password, String role, String keyError, String[] errorMessage) {
        CreateUserRequest createUserRequest = CreateUserRequest.builder()
                .username(userName)
                .password(password)
                .role(role)
                .build();

        new CrudRequesterAsResponse(adminSpec(), badRequestSpec(keyError, errorMessage), CREATE_USER)
                .post(createUserRequest);
    }

    @Test
    public void createDuplicateUserTest() {
        CreateUserRequest createUserRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        createUser(createUserRequest);
        new CrudRequesterAsResponse(adminSpec(), badRequestSpec("Error: Username '%s' already exists.".formatted(createUserRequest.getUsername())), CREATE_USER)
                .post(createUserRequest);
    }
}
