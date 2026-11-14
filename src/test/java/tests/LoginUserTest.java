package tests;

import dto.UserRole;
import dto.request.CreateUserRequest;
import dto.request.LoginUserRequest;
import dto.response.LoginUserResponse;
import org.junit.jupiter.api.Test;
import requests.admin.AdminCreateUserRequestor;
import requests.auth.LoginUserRequestor;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static specs.RequestSpecs.adminSpec;
import static specs.RequestSpecs.unauthSpec;
import static specs.ResponseSpecs.createdSpec;
import static specs.ResponseSpecs.successSpec;
import static utils.RandomData.getRandomPassword;
import static utils.RandomData.getRandomUsername;


public class LoginUserTest extends BaseTest {

    @Test
    public void adminGetTokenTest() {
        LoginUserRequest loginUserRequest = LoginUserRequest.builder()
                .username("admin")
                .password("admin")
                .build();

        String token = new LoginUserRequestor(adminSpec(), successSpec())
                .request(loginUserRequest)
                .extract()
                .header("Authorization");
        assertNotNull(token);
    }

    @Test
    public void userGetTokenTest() {
        CreateUserRequest createUserRequest = CreateUserRequest.builder()
                .username(getRandomUsername())
                .password(getRandomPassword())
                .role(UserRole.USER.name())
                .build();

        new AdminCreateUserRequestor(adminSpec(), createdSpec())
                .request(createUserRequest);

        LoginUserRequest loginUserRequest = LoginUserRequest.builder()
                .username(createUserRequest.getUsername())
                .password(createUserRequest.getPassword())
                .build();

        LoginUserResponse loginUserResponse = new LoginUserRequestor(unauthSpec(), successSpec())
                .request(loginUserRequest)
                .extract().as(LoginUserResponse.class);

        softly.assertThat(loginUserResponse.getUsername()).isEqualTo(createUserRequest.getUsername());
        softly.assertThat(loginUserResponse.getRole()).isEqualTo(createUserRequest.getRole());
    }
}
