package tests.api.admin;

import dto.admin.CreateUserRequest;
import dto.admin.CreateUserResponse;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import requests.requesters.CrudRequesterAsResponse;
import tests.api.BaseTest;
import utils.RandomModelGenerator;

import java.util.Map;

import static assertions.CommonAssert.assertResponseBodyIsEqual;
import static assertions.ModelsAssert.assertThatModels;
import static requests.endpoints.Endpoints.DELETE_USER;
import static specs.RequestSpecs.adminSpec;
import static specs.ResponseSpecs.notFoundSpec;
import static steps.AdminSteps.createUser;
import static steps.AdminSteps.deleteUsersById;

public class DeleteUserTest extends BaseTest {
    @Test
    public void deleteUserTest() {
        CreateUserRequest createUserRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        CreateUserResponse createUserResponse = createUser(createUserRequest);
        assertThatModels(createUserRequest, createUserResponse).isEqual();

        long userId = createUserResponse.getId();
        ValidatableResponse response = deleteUsersById(userId);
        assertResponseBodyIsEqual(response, "User with ID %s deleted successfully.".formatted(userId));
    }

    @CsvSource({
            "99999999", "-1"
    })
    @ParameterizedTest
    public void deleteNotExistsUserTest(String userId) {
        new CrudRequesterAsResponse(DELETE_USER, adminSpec(), notFoundSpec("Error: User with ID %s not found.".formatted(userId)))
                .delete(Map.of("id", userId));
        ;
    }
}
