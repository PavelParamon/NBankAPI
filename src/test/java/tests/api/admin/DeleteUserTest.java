package tests.api.admin;

import api.dto.admin.CreateUserRequest;
import api.dto.admin.CreateUserResponse;
import api.requests.requesters.CrudRequesterAsResponse;
import api.utils.RandomModelGenerator;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import tests.api.BaseTest;

import java.util.Map;

import static api.assertions.ModelsAssert.assertThatModels;
import static api.requests.endpoints.Endpoints.DELETE_USER;
import static api.specs.RequestSpecs.adminSpec;
import static api.specs.ResponseSpecs.notFoundSpec;
import static api.steps.AdminSteps.createUser;
import static api.steps.AdminSteps.deleteUsersById;
import static common.CommonAssert.assertResponseBodyIsEqual;
import static common.storage.UserContext.clearToken;
import static assertions.CommonAssert.assertResponseBodyIsEqual;
import static assertions.ModelsAssert.assertThatModels;
import static requests.endpoints.Endpoints.DELETE_USER;
import static specs.RequestSpecs.adminSpec;
import static specs.ResponseSpecs.notFoundSpec;
import static steps.AdminSteps.createUser;
import static steps.AdminSteps.deleteUsersById;
import static utils.ErrorConstants.USER_DELETED_SUCCESSFULLY;
import static utils.ErrorConstants.USER_NOT_FOUND;

public class DeleteUserTest extends BaseTest {
    @AfterEach
    void clearContext(){
        clearToken();
    }


    @Test
    public void deleteUserTest() {
        CreateUserRequest createUserRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        CreateUserResponse createUserResponse = createUser(createUserRequest);
        assertThatModels(createUserRequest, createUserResponse).isEqual();

        long userId = createUserResponse.getId();
        ValidatableResponse response = deleteUsersById(userId);
        assertResponseBodyIsEqual(response, USER_DELETED_SUCCESSFULLY.getMessage().formatted(userId));
    }

    @CsvSource({
            "99999999", "-1"
    })
    @ParameterizedTest
    public void deleteNotExistsUserTest(String userId) {
        final String PARAM_FOR_DELETE_USER = "id";
        new CrudRequesterAsResponse(DELETE_USER, adminSpec(), notFoundSpec(USER_NOT_FOUND.getMessage().formatted(userId)))
                .delete(Map.of(PARAM_FOR_DELETE_USER, userId));
        ;
    }
}
