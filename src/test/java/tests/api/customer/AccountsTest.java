package tests.api.customer;

import dto.account.AccountModel;
import dto.account.TransactionModel;
import dto.account.expected.ExpectedAccount;
import dto.account.expected.ExpectedTransaction;
import dto.admin.CreateUserRequest;
import dto.admin.CreateUserResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import tests.api.BaseTest;
import utils.RandomModelGenerator;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static assertions.AccountAssert.assertAccount;
import static assertions.AccountAssert.assertTransactionAccount;
import static assertions.CommonAssert.assertHasSize;
import static assertions.ConstantsAsserts.CHECK_COUNT;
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

        List<AccountModel> accounts = getAllAccounts();
        assertHasSize(CHECK_COUNT.formatted("Accounts"), accounts, 0);

        AccountModel account = createAccount();

        accounts = getAllAccounts();
        assertHasSize(CHECK_COUNT.formatted("Accounts"), accounts, 1);
        assertHasSize(CHECK_COUNT.formatted("Transactions"), accounts.getFirst().getTransactions(), 0);

        long idAccount = account.getId();
        float deposit = 100f;
        depositAccount(idAccount, deposit);

        accounts = getAllAccounts();
        account = accounts.getFirst();
        assertAccount(account,
                new ExpectedAccount(account.getId(), account.getAccountNumber()));
        assertHasSize(CHECK_COUNT.formatted("Transactions"), accounts.getFirst().getTransactions(), 1);

        TransactionModel transaction= accounts.getFirst().getTransactions().getFirst();
        assertTransactionAccount(transaction,
                new ExpectedTransaction(deposit, DEPOSIT, LocalDateTime.now(ZoneOffset.UTC), idAccount));

        createAccount();
        accounts = getAllAccounts();
        assertHasSize(CHECK_COUNT.formatted("Accounts"), accounts, 2);
    }
}
