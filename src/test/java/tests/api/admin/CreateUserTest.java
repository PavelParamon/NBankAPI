package tests.api.admin;

import api.dao.CustomersDao;
import api.dto.admin.CreateUserRequest;
import api.dto.admin.CreateUserResponse;
import api.requests.requesters.CrudRequesterAsResponse;
import api.utils.RandomModelGenerator;
import common.annotations.UserSession;
import common.storage.UserContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import tests.api.BaseTest;

import java.util.List;

import static api.assertions.ConstantsAsserts.CHECK_COUNT;
import static api.assertions.ConstantsAsserts.CHECK_RECORD_EXIST;
import static api.assertions.ConstantsAsserts.CHECK_RECORD_NOT_EXIST;
import static api.assertions.ModelsAssert.assertThatModels;
import static api.assertions.UserAssert.assertCountUserByName;
import static api.requests.endpoints.Endpoints.CREATE_USER;
import static api.specs.RequestSpecs.adminSpec;
import static api.specs.ResponseSpecs.badRequestSpec;
import static api.steps.api.AdminSteps.createUser;
import static api.steps.api.AdminSteps.deleteUsersById;
import static api.steps.db.CustomersSteps.selectAllFromCustomersByUsername;
import static api.steps.db.CustomersSteps.selectFromCustomersById;
import static api.steps.db.CustomersSteps.selectFromCustomersByUsername;
import static api.utils.constants.ErrorConstants.USER_ALREADY_EXIST;
import static api.utils.db.tables.CustomersTable.CUSTOMERS;
import static common.CommonAssert.assertHasSize;
import static common.CommonAssert.assertIsNotNull;
import static common.CommonAssert.assertIsNull;
import static common.storage.UserContext.clearToken;

public class CreateUserTest extends BaseTest {

    private CreateUserResponse createUserResponse;

    @AfterEach
    void afterEach(TestInfo testInfo) {
        String methodName = testInfo.getTestMethod()
                                    .orElseThrow()
                                    .getName();

        if (methodName.equals("createUserTest")) {
            deleteUsersById(createUserResponse.getId());
            clearToken();
        }
    }

    @Test
    public void createUserTest() {
        CreateUserRequest user = RandomModelGenerator.generate(CreateUserRequest.class);
        createUserResponse = createUser(user);
        assertThatModels(user, createUserResponse).isEqual();

        CustomersDao customersDB = selectFromCustomersById(createUserResponse.getId());
        assertIsNotNull(CHECK_RECORD_EXIST.formatted(CUSTOMERS), customersDB);
        assertThatModels(createUserResponse, customersDB).isEqual();
    }

    @ParameterizedTest
    @MethodSource("api.testData.CreateUserTestData#methodSourceForNegativeCreateUser")
    public void negativeCreateUserTest(String userName, String password,
                                       String role, String keyError, String[] errorMessage) {
        CreateUserRequest user = CreateUserRequest.builder()
                                                  .username(userName)
                                                  .password(password)
                                                  .role(role)
                                                  .build();

        new CrudRequesterAsResponse(CREATE_USER, adminSpec(), badRequestSpec(keyError, errorMessage))
            .post(user);

        assertCountUserByName(user.getUsername(), 0L);

        CustomersDao customersDB = selectFromCustomersByUsername(user.getUsername());
        assertIsNull(CHECK_RECORD_NOT_EXIST.formatted(CUSTOMERS), customersDB);
    }

    @Test
    @UserSession
    public void createDuplicateUserTest() {
        CreateUserResponse user = UserContext.getUser(1);
        new CrudRequesterAsResponse(CREATE_USER, adminSpec(),
                                    badRequestSpec(USER_ALREADY_EXIST.getMessage().formatted(user.getUsername())))
            .post(user);

        assertCountUserByName(user.getUsername(), 1L);

        List<CustomersDao> customersDB = selectAllFromCustomersByUsername(user.getUsername());
        assertIsNotNull(CHECK_RECORD_EXIST.formatted(CUSTOMERS), customersDB);
        assertHasSize(CHECK_COUNT.formatted(CUSTOMERS), customersDB, 1);

    }
}
