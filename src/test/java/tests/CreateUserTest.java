package tests;

import dto.UserRole;
import dto.request.CreateUserRequest;
import dto.response.CreateUserResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import requests.admin.AdminCreateUserRequestor;

import static specs.RequestSpecs.adminSpec;
import static specs.ResponseSpecs.badRequestSpec;
import static specs.ResponseSpecs.createdSpec;
import static utils.RandomData.getRandomPassword;
import static utils.RandomData.getRandomUsername;

public class CreateUserTest extends BaseTest {

    @Test
    public void createUserTest() {
        CreateUserRequest createUserRequest = CreateUserRequest.builder()
                .username(getRandomUsername())
                .password(getRandomPassword())
                .role(UserRole.USER.name())
                .build();

        CreateUserResponse createUserResponse = new AdminCreateUserRequestor(adminSpec(), createdSpec())
                .request(createUserRequest)
                .extract().as(CreateUserResponse.class);

        softly.assertThat(createUserResponse.getUsername()).isEqualTo(createUserRequest.getUsername());
        softly.assertThat(createUserResponse.getPassword()).isNotEqualTo(createUserRequest.getPassword());
        softly.assertThat(createUserResponse.getRole()).isEqualTo(createUserRequest.getRole());
    }

    @ParameterizedTest
    @MethodSource("testData.CreateUserTestData#methodSourceForNegativeCreateUser")
    public void negativeCreateUserTest(String userName, String password, String role, String keyError, String[] errorMessage) {
        CreateUserRequest createUserRequest = CreateUserRequest.builder()
                .username(userName)
                .password(password)
                .role(role)
                .build();

        new AdminCreateUserRequestor(adminSpec(), badRequestSpec(keyError, errorMessage))
                .request(createUserRequest);
    }

    @Test
    public void createDuplicateUserTest() {
        CreateUserRequest createUserRequest = CreateUserRequest.builder()
                .username(getRandomUsername())
                .password(getRandomPassword())
                .role(UserRole.USER.name())
                .build();

        new AdminCreateUserRequestor(adminSpec(), createdSpec())
                .request(createUserRequest);

        new AdminCreateUserRequestor(adminSpec(), badRequestSpec("Error: Username '%s' already exists.".formatted(createUserRequest.getUsername())))
                .request(createUserRequest);
    }
}
