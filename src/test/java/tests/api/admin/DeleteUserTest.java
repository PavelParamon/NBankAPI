package tests.api.admin;

import api.dao.CustomersDao;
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

import static api.assertions.ConstantsAsserts.CHECK_RECORD_EXIST;
import static api.assertions.ConstantsAsserts.CHECK_RECORD_NOT_EXIST;
import static api.assertions.ModelsAssert.assertThatModels;
import static api.requests.endpoints.Endpoints.DELETE_USER;
import static api.specs.RequestSpecs.adminSpec;
import static api.specs.ResponseSpecs.notFoundSpec;
import static api.steps.api.AdminSteps.createUser;
import static api.steps.api.AdminSteps.deleteUsersById;
import static api.steps.db.CustomersSteps.selectFromCustomersById;
import static api.utils.constants.ErrorConstants.USER_DELETED_SUCCESSFULLY;
import static api.utils.constants.ErrorConstants.USER_NOT_FOUND;
import static api.utils.db.tables.CustomersTable.CUSTOMERS;
import static common.CommonAssert.assertIsNotNull;
import static common.CommonAssert.assertIsNull;
import static common.CommonAssert.assertResponseBodyIsEqual;
import static common.storage.UserContext.clearToken;

public class DeleteUserTest extends BaseTest {
    @AfterEach
    void clearContext() {
        clearToken();
    }


    @Test
    public void deleteUserTest() {
        CreateUserRequest createUserRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        CreateUserResponse createUserResponse = createUser(createUserRequest);
        assertThatModels(createUserRequest, createUserResponse).isEqual();

        CustomersDao customersDB = selectFromCustomersById(createUserResponse.getId());
        assertIsNotNull(CHECK_RECORD_EXIST.formatted(CUSTOMERS), customersDB);

        long userId = createUserResponse.getId();
        ValidatableResponse response = deleteUsersById(userId);
        assertResponseBodyIsEqual(response, USER_DELETED_SUCCESSFULLY.getMessage().formatted(userId));

        customersDB = selectFromCustomersById(createUserResponse.getId());
        assertIsNull(CHECK_RECORD_NOT_EXIST.formatted(CUSTOMERS), customersDB);
    }

    @CsvSource({
        "99999999", "-1"
    })
    @ParameterizedTest
    public void deleteNotExistsUserTest(String userId) {
        final String PARAM_FOR_DELETE_USER = "id";
        new CrudRequesterAsResponse(DELETE_USER, adminSpec(),
                                    notFoundSpec(USER_NOT_FOUND.getMessage().formatted(userId)))
            .delete(Map.of(PARAM_FOR_DELETE_USER, userId));

        CustomersDao customersDB = selectFromCustomersById(Long.parseLong(userId));
        assertIsNull(CHECK_RECORD_NOT_EXIST.formatted(CUSTOMERS), customersDB);
    }
}
