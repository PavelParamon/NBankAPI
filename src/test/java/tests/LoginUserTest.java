package tests;

import assertions.ModelsAssert;
import dto.UserRole;
import dto.request.CreateUserRequest;
import dto.request.LoginUserRequest;
import dto.response.LoginUserResponse;
import org.junit.jupiter.api.Test;
import utils.RandomModelGenerator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static steps.AdminSteps.createUser;
import static steps.AuthSteps.login;


public class LoginUserTest extends BaseTest {

    @Test
    public void adminGetTokenTest() {
        LoginUserRequest loginUserRequest = LoginUserRequest.builder()
                .username("admin")
                .password("admin")
                .build();

        LoginUserResponse loginUserResponse = login(loginUserRequest);
        ModelsAssert.assertThatModels(loginUserRequest, loginUserResponse).compare();
        assertEquals(loginUserResponse.getRole(), UserRole.ADMIN.name());

    }

    @Test
    public void userGetTokenTest() {
        CreateUserRequest createUserRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        createUser(createUserRequest);

        LoginUserRequest loginUserRequest = LoginUserRequest.builder()
                .username(createUserRequest.getUsername())
                .password(createUserRequest.getPassword())
                .build();
        LoginUserResponse loginUserResponse = login(loginUserRequest);

        ModelsAssert.assertThatModels(loginUserRequest, loginUserResponse).compare();
        assertEquals(loginUserResponse.getRole(), UserRole.USER.name());
    }
}
