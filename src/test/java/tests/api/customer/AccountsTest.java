package tests.api.customer;

import api.dto.account.AccountModel;
import api.dto.account.TransactionModel;
import api.dto.account.expected.ExpectedAccount;
import api.dto.account.expected.ExpectedTransaction;
import api.dto.admin.CreateUserResponse;
import common.annotations.UserSession;
import common.storage.UserContext;
import org.junit.jupiter.api.Test;
import tests.api.BaseTest;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static api.assertions.AccountAssert.assertAccount;
import static api.assertions.AccountAssert.assertTransactionAccount;
import static api.assertions.ConstantsAsserts.ACCOUNTS;
import static api.assertions.ConstantsAsserts.CHECK_FIELD;
import static api.assertions.ConstantsAsserts.TRANSACTIONS;
import static api.dto.account.TypeTransaction.DEPOSIT;
import static api.steps.api.AccountsSteps.createAccount;
import static api.steps.api.AccountsSteps.depositAccount;
import static api.steps.api.CustomerSteps.getAllAccounts;
import static common.CommonAssert.assertHasSize;

public class AccountsTest extends BaseTest {

    @Test
    @UserSession
    public void checkGetAccountsTest() {
        CreateUserResponse user = UserContext.getUser(1);

        List<AccountModel> accounts = getAllAccounts(user);
        assertHasSize(CHECK_FIELD.formatted(ACCOUNTS), accounts, 0);

        AccountModel account = createAccount(user);

        accounts = getAllAccounts(user);
        assertHasSize(CHECK_FIELD.formatted(ACCOUNTS), accounts, 1);
        assertHasSize(CHECK_FIELD.formatted(TRANSACTIONS), accounts.getFirst().getTransactions(), 0);

        long idAccount = account.getId();
        float deposit = 100f;
        depositAccount(user, account, deposit);

        accounts = getAllAccounts(user);
        account = accounts.getFirst();
        assertAccount(account,
                      new ExpectedAccount(account.getId(), account.getAccountNumber()));
        assertHasSize(CHECK_FIELD.formatted(TRANSACTIONS), accounts.getFirst().getTransactions(), 1);

        TransactionModel transaction = accounts.getFirst().getTransactions().getFirst();
        assertTransactionAccount(transaction,
                                 new ExpectedTransaction(deposit, DEPOSIT,
                                                         LocalDateTime.now(ZoneOffset.UTC), idAccount));

        createAccount(user);
        accounts = getAllAccounts(user);
        assertHasSize(CHECK_FIELD.formatted(ACCOUNTS), accounts, 2);
    }
}
