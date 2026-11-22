package tests.api.account;

import api.dto.account.AccountModel;
import api.dto.admin.CreateUserRequest;
import api.dto.admin.CreateUserResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import tests.api.BaseTest;
import api.utils.RandomModelGenerator;

import java.util.List;
import java.util.Objects;

import static api.assertions.AccountAssert.assertCreatedAccount;
import static common.CommonAssert.assertHasSize;
import static api.assertions.ConstantsAsserts.CHECK_COUNT;
import static api.assertions.ModelsAssert.assertThatModels;
import static api.steps.AccountsSteps.createAccount;
import static api.steps.AdminSteps.createUser;
import static api.steps.AdminSteps.deleteUsersById;
import static api.steps.CustomerSteps.getAllAccounts;


public class CreateAccountTest extends BaseTest {

    private CreateUserResponse createUserResponse;

    @AfterEach
    void afterEach() {
        deleteUsersById(createUserResponse.getId());
    }

    @Test
    public void createAccountTest() {
        CreateUserRequest createUserRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        createUserResponse = createUser(createUserRequest);

        AccountModel createAccountResponse = createAccount(createUserRequest);
        assertCreatedAccount(createAccountResponse);

        List<AccountModel> accounts = getAllAccounts(createUserRequest);
        assertThatModels(accounts.getFirst(), createAccountResponse).isEqual();
    }

    @Test
    public void createManyAccountsTest() {
        CreateUserRequest createUserRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        createUserResponse = createUser(createUserRequest);

        AccountModel createAccountResponse = createAccount(createUserRequest);
        assertCreatedAccount(createAccountResponse);

        List<AccountModel> accounts = getAllAccounts(createUserRequest);
        assertHasSize(CHECK_COUNT.formatted("Accounts"), accounts, 1);
        assertThatModels(accounts.getFirst(), createAccountResponse).isEqual();

        createAccountResponse = createAccount(createUserRequest);
        assertCreatedAccount(createAccountResponse);
        accounts = getAllAccounts(createUserRequest);
        assertHasSize(CHECK_COUNT.formatted("Accounts"), accounts, 2);
        String secondAccountNumber = createAccountResponse.getAccountNumber();
        AccountModel secondAccount = accounts.stream()
                .filter(accountModel -> Objects.equals(accountModel.getAccountNumber(), secondAccountNumber))
                .findFirst().orElseThrow();
        assertThatModels(secondAccount, createAccountResponse).isEqual();

    }
}
