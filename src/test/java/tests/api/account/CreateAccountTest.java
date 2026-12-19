package tests.api.account;

import api.dao.AccountsDao;
import api.dto.account.AccountModel;
import api.dto.admin.CreateUserResponse;
import common.annotations.UserSession;
import common.storage.UserContext;
import org.junit.jupiter.api.Test;
import tests.api.BaseTest;

import java.util.List;
import java.util.Objects;

import static api.assertions.AccountAssert.assertCreatedAccount;
import static api.assertions.ConstantsAsserts.ACCOUNTS;
import static api.assertions.ConstantsAsserts.BALANCE;
import static api.assertions.ConstantsAsserts.CHECK_COUNT;
import static api.assertions.ConstantsAsserts.CHECK_FIELD;
import static api.assertions.ConstantsAsserts.CHECK_RECORD_EXIST;
import static api.assertions.ModelsAssert.assertThatModels;
import static api.steps.api.AccountsSteps.createAccount;
import static api.steps.api.CustomerSteps.getAllAccounts;
import static api.steps.db.AccountsSteps.selectFromAccountsByCustomerId;
import static api.steps.db.AccountsSteps.selectFromAccountsById;
import static common.CommonAssert.assertHasSize;
import static common.CommonAssert.assertIsEqualTo;
import static common.CommonAssert.assertIsNotNull;

public class CreateAccountTest extends BaseTest {

    @Test
    @UserSession
    public void createAccountTest() {
        CreateUserResponse user = UserContext.getUser(1);

        AccountModel createAccountResponse = createAccount(user);
        assertCreatedAccount(createAccountResponse);

        List<AccountModel> accounts = getAllAccounts(user);
        assertThatModels(accounts.getFirst(), createAccountResponse).isEqual();
        assertIsEqualTo(accounts.getFirst().getBalance(), CHECK_FIELD.formatted(BALANCE), 0f);

        AccountsDao accountsDB = selectFromAccountsById(createAccountResponse.getId());
        assertIsNotNull(CHECK_RECORD_EXIST.formatted(ACCOUNTS), accountsDB);
        assertThatModels(createAccountResponse, accountsDB).isEqual();
    }

    @Test
    @UserSession
    public void createManyAccountsTest() {
        CreateUserResponse user = UserContext.getUser(1);

        AccountModel createAccountResponse = createAccount(user);
        assertCreatedAccount(createAccountResponse);

        List<AccountModel> accounts = getAllAccounts(user);
        assertHasSize(CHECK_FIELD.formatted(ACCOUNTS), accounts, 1);
        assertThatModels(accounts.getFirst(), createAccountResponse).isEqual();

        List<AccountsDao> accountsDB = selectFromAccountsByCustomerId(user.getId());
        assertIsNotNull(CHECK_RECORD_EXIST.formatted(ACCOUNTS), accountsDB);
        assertHasSize(CHECK_COUNT.formatted(ACCOUNTS), accountsDB, 1);

        createAccountResponse = createAccount(user);
        assertCreatedAccount(createAccountResponse);
        accounts = getAllAccounts(user);
        assertHasSize(CHECK_FIELD.formatted(ACCOUNTS), accounts, 2);
        String secondAccountNumber = createAccountResponse.getAccountNumber();
        AccountModel secondAccount = accounts.stream()
                                             .filter(accountModel ->
                                                         Objects.equals(accountModel.getAccountNumber(),
                                                                        secondAccountNumber))
                                             .findFirst().orElseThrow();
        assertThatModels(secondAccount, createAccountResponse).isEqual();

        accountsDB = selectFromAccountsByCustomerId(user.getId());
        assertHasSize(CHECK_COUNT.formatted(ACCOUNTS), accountsDB, 2);
    }
}
