package tests.api.account;

import api.dto.account.AccountModel;
import api.dto.admin.CreateUserRequest;
import common.annotations.UserSession;
import common.storage.UserContext;
import org.junit.jupiter.api.Test;
import tests.api.BaseTest;

import java.util.List;
import java.util.Objects;

import static api.assertions.AccountAssert.assertCreatedAccount;
import static api.assertions.ConstantsAsserts.CHECK_COUNT;
import static api.assertions.ModelsAssert.assertThatModels;
import static api.steps.AccountsSteps.createAccount;
import static api.steps.CustomerSteps.getAllAccounts;
import static common.CommonAssert.assertHasSize;
import static assertions.AccountAssert.assertCreatedAccount;
import static assertions.CommonAssert.assertHasSize;
import static assertions.ConstantsAsserts.ACCOUNTS;
import static assertions.ConstantsAsserts.CHECK_FIELD;
import static assertions.ModelsAssert.assertThatModels;
import static steps.AccountsSteps.createAccount;
import static steps.AdminSteps.createUser;
import static steps.AdminSteps.deleteUsersById;
import static steps.CustomerSteps.getAllAccounts;


public class CreateAccountTest extends BaseTest {

    @Test
    @UserSession
    public void createAccountTest() {
        CreateUserRequest user = UserContext.getUser(1);

        AccountModel createAccountResponse = createAccount(user);
        assertCreatedAccount(createAccountResponse);

        List<AccountModel> accounts = getAllAccounts(user);
        assertThatModels(accounts.getFirst(), createAccountResponse).isEqual();
    }

    @Test
    @UserSession
    public void createManyAccountsTest() {
        CreateUserRequest user = UserContext.getUser(1);

        AccountModel createAccountResponse = createAccount(user);
        assertCreatedAccount(createAccountResponse);

        List<AccountModel> accounts = getAllAccounts(user);
        assertHasSize(CHECK_COUNT.formatted("Accounts"), accounts, 1);
        List<AccountModel> accounts = getAllAccounts();
        assertHasSize(CHECK_FIELD.formatted(ACCOUNTS), accounts, 1);
        assertThatModels(accounts.getFirst(), createAccountResponse).isEqual();

        createAccountResponse = createAccount(user);
        assertCreatedAccount(createAccountResponse);
        accounts = getAllAccounts(user);
        assertHasSize(CHECK_COUNT.formatted("Accounts"), accounts, 2);
        accounts = getAllAccounts();
        assertHasSize(CHECK_FIELD.formatted(ACCOUNTS), accounts, 2);
        String secondAccountNumber = createAccountResponse.getAccountNumber();
        AccountModel secondAccount = accounts.stream()
                .filter(accountModel -> Objects.equals(accountModel.getAccountNumber(), secondAccountNumber))
                .findFirst().orElseThrow();
        assertThatModels(secondAccount, createAccountResponse).isEqual();
    }
}
