package tests.api.customer;

import api.dto.account.AccountModel;
import api.dto.account.TransactionModel;
import api.dto.account.expected.ExpectedAccount;
import api.dto.account.expected.ExpectedTransaction;
import api.dto.admin.CreateUserRequest;
import api.dto.admin.CreateUserResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import tests.api.BaseTest;
import api.utils.RandomModelGenerator;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static api.assertions.AccountAssert.assertAccount;
import static api.assertions.AccountAssert.assertTransactionAccount;
import static common.CommonAssert.assertHasSize;
import static api.assertions.ConstantsAsserts.CHECK_COUNT;
import static api.dto.account.TypeTransaction.DEPOSIT;
import static api.steps.AccountsSteps.createAccount;
import static api.steps.AccountsSteps.depositAccount;
import static api.steps.AdminSteps.createUser;
import static api.steps.AdminSteps.deleteUsersById;
import static api.steps.CustomerSteps.getAllAccounts;
import static assertions.AccountAssert.assertAccount;
import static assertions.AccountAssert.assertTransactionAccount;
import static assertions.CommonAssert.assertHasSize;
import static assertions.ConstantsAsserts.*;
import static dto.account.TypeTransaction.DEPOSIT;
import static steps.AccountsSteps.createAccount;
import static steps.AccountsSteps.depositAccount;
import static steps.AdminSteps.createUser;
import static steps.AdminSteps.deleteUsersById;
import static steps.CustomerSteps.getAllAccounts;

public class AccountsTest extends BaseTest {

    private CreateUserResponse createUserResponse;

    @AfterEach
    void afterEach() {
        deleteUsersById(createUserResponse.getId());
    }

    @Test
    public void checkGetAccountsTest() {
        CreateUserRequest createUserRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        createUserResponse = createUser(createUserRequest);

        List<AccountModel> accounts = getAllAccounts(createUserRequest);
        assertHasSize(CHECK_COUNT.formatted("Accounts"), accounts, 0);
        List<AccountModel> accounts = getAllAccounts();
        assertHasSize(CHECK_FIELD.formatted(ACCOUNTS), accounts, 0);

        AccountModel account = createAccount(createUserRequest);

        accounts = getAllAccounts();
        assertHasSize(CHECK_FIELD.formatted(ACCOUNTS), accounts, 1);
        assertHasSize(CHECK_FIELD.formatted(TRANSACTIONS), accounts.getFirst().getTransactions(), 0);
        accounts = getAllAccounts(createUserRequest);
        assertHasSize(CHECK_COUNT.formatted("Accounts"), accounts, 1);
        assertHasSize(CHECK_COUNT.formatted("Transactions"), accounts.getFirst().getTransactions(), 0);

        long idAccount = account.getId();
        float deposit = 100f;
        depositAccount(createUserRequest, idAccount, deposit);

        accounts = getAllAccounts(createUserRequest);
        account = accounts.getFirst();
        assertAccount(account,
                new ExpectedAccount(account.getId(), account.getAccountNumber()));
        assertHasSize(CHECK_FIELD.formatted(TRANSACTIONS), accounts.getFirst().getTransactions(), 1);

        TransactionModel transaction= accounts.getFirst().getTransactions().getFirst();
        assertTransactionAccount(transaction,
                new ExpectedTransaction(deposit, DEPOSIT, LocalDateTime.now(ZoneOffset.UTC), idAccount));

        createAccount();
        accounts = getAllAccounts();
        assertHasSize(CHECK_FIELD.formatted(ACCOUNTS), accounts, 2);
        createAccount(createUserRequest);
        accounts = getAllAccounts(createUserRequest);
        assertHasSize(CHECK_COUNT.formatted("Accounts"), accounts, 2);
    }
}
