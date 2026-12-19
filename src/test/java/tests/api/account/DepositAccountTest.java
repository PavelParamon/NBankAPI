package tests.api.account;

import api.dao.AccountsDao;
import api.dao.TransactionsDao;
import api.dao.expected.ExpectedAccountDB;
import api.dao.expected.ExpectedTransactionDB;
import api.dto.account.AccountModel;
import api.dto.account.DepositRequest;
import api.dto.account.expected.ExpectedAccount;
import api.dto.account.expected.ExpectedTransaction;
import api.dto.admin.CreateUserResponse;
import api.requests.endpoints.Endpoints;
import api.requests.requesters.CrudRequesterAsResponse;
import common.annotations.UserSession;
import common.storage.UserContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import tests.api.BaseTest;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Objects;

import static api.assertions.AccountAssert.assertAccount;
import static api.assertions.AccountAssert.assertTransactionAccount;
import static api.assertions.ConstantsAsserts.ACCOUNTS;
import static api.assertions.ConstantsAsserts.BALANCE;
import static api.assertions.ConstantsAsserts.CHECK_COUNT;
import static api.assertions.ConstantsAsserts.CHECK_FIELD;
import static api.assertions.ConstantsAsserts.CHECK_RECORD_EXIST;
import static api.assertions.ConstantsAsserts.CHECK_RECORD_NOT_EXIST;
import static api.assertions.ConstantsAsserts.TRANSACTIONS;
import static api.assertions.ModelsAssert.assertThatModels;
import static api.dto.account.TypeTransaction.DEPOSIT;
import static api.specs.RequestSpecs.userSpec;
import static api.specs.ResponseSpecs.badRequestSpec;
import static api.specs.ResponseSpecs.forbiddenSpec;
import static api.steps.api.AccountsSteps.createAccount;
import static api.steps.api.AccountsSteps.depositAccount;
import static api.steps.api.CustomerSteps.getAllAccounts;
import static api.steps.db.AccountsSteps.selectFromAccountsByCustomerId;
import static api.steps.db.AccountsSteps.selectFromAccountsById;
import static api.steps.db.TransactionsSteps.selectFromTransactionsByAccountId;
import static api.utils.constants.ErrorConstants.UNAUTHORIZED_ACCESS;
import static common.CommonAssert.assertHasSize;
import static common.CommonAssert.assertIsEqualTo;
import static common.CommonAssert.assertIsNotNull;
import static common.CommonAssert.assertIsNull;

public class DepositAccountTest extends BaseTest {

    @ParameterizedTest
    @MethodSource("api.testData.DepositTestData#methodSourceForPositiveAmountDeposit")
    @UserSession
    public void depositAccountTest(float deposit) {
        CreateUserResponse user = UserContext.getUser(1);
        AccountModel account = createAccount(user);
        long accountId = account.getId();

        depositAccount(user, account, deposit);

        AccountsDao accountsDB = selectFromAccountsById(accountId);
        assertIsNotNull(CHECK_RECORD_EXIST.formatted(ACCOUNTS), accountsDB);
        assertThatModels(new ExpectedAccountDB(deposit, account.getAccountNumber(),
                                               user.getId()), accountsDB).isEqual();

        List<TransactionsDao> transactionsDaoList = selectFromTransactionsByAccountId(accountId);
        assertHasSize(CHECK_COUNT.formatted(TRANSACTIONS), transactionsDaoList, 1);
        TransactionsDao transactionsFirstDB = transactionsDaoList.getFirst();
        assertThatModels(new ExpectedTransactionDB(deposit, DEPOSIT.name(), account.getId(),
                                                   account.getId()), transactionsFirstDB).isEqual();

        AccountModel accountAfterDeposits = depositAccount(user, account, deposit);
        assertAccount(accountAfterDeposits,
                      new ExpectedAccount(accountId, account.getAccountNumber()));
        assertTransactionAccount(accountAfterDeposits.getTransactions().getLast(),
                                 new ExpectedTransaction(deposit, DEPOSIT,
                                                         LocalDateTime.now(ZoneOffset.UTC), accountId));
        assertHasSize(CHECK_FIELD.formatted(TRANSACTIONS), accountAfterDeposits.getTransactions(), 2);

        accountsDB = selectFromAccountsById(accountId);
        assertThatModels(new ExpectedAccountDB(deposit * 2, account.getAccountNumber(),
                                               user.getId()), accountsDB).isEqual();

        transactionsDaoList = selectFromTransactionsByAccountId(accountId);
        assertHasSize(CHECK_COUNT.formatted(TRANSACTIONS), transactionsDaoList, 2);
        TransactionsDao transactionsSecondDB =
            transactionsDaoList.stream()
                               .filter(transactionsDao ->
                                           !Objects.equals(transactionsDao.getId(), transactionsFirstDB.getId()))
                               .findFirst().orElseThrow();
        assertThatModels(new ExpectedTransactionDB(deposit, DEPOSIT.name(), account.getId(),
                                                   account.getId()), transactionsSecondDB).isEqual();
    }

    @ParameterizedTest
    @MethodSource("api.testData.DepositTestData#methodSourceForNegativeAmountDeposit")
    @UserSession
    public void negativeAmountDepositAccountTest(float deposit, String errorMessage) {
        CreateUserResponse user = UserContext.getUser(1);
        AccountModel account = createAccount(user);
        long idAccount = account.getId();

        DepositRequest depositRequest = DepositRequest.builder()
                                                      .id(account.getId())
                                                      .accountNumber(account.getAccountNumber())
                                                      .balance(deposit)
                                                      .build();
        new CrudRequesterAsResponse(Endpoints.DEPOSIT, userSpec(user), badRequestSpec(errorMessage))
            .post(depositRequest);

        account = getAllAccounts(user).stream()
                                      .filter(accountModel ->
                                                  accountModel.getId() == idAccount)
                                      .findFirst().orElseThrow();
        assertIsEqualTo(account.getBalance(), CHECK_FIELD.formatted(BALANCE), 0f);

        AccountsDao accountsDB = selectFromAccountsById(idAccount);
        assertIsNotNull(CHECK_RECORD_EXIST.formatted(ACCOUNTS), accountsDB);
        assertIsEqualTo(accountsDB.getBalance(), CHECK_FIELD.formatted(BALANCE), 0f);

        List<TransactionsDao> transactionsDaoList = selectFromTransactionsByAccountId(idAccount);
        assertHasSize(CHECK_COUNT.formatted(TRANSACTIONS), transactionsDaoList, 0);
    }

    @Test
    @UserSession
    public void negativeDepositToNotExistAccountTest() {
        long notExistAccountId = 9999999999L;

        AccountsDao accountsDB = selectFromAccountsById(notExistAccountId);
        assertIsNull(CHECK_RECORD_NOT_EXIST.formatted(ACCOUNTS), accountsDB);

        CreateUserResponse user = UserContext.getUser(1);

        DepositRequest depositRequest = DepositRequest.builder()
                                                      .id(notExistAccountId)
                                                      .balance(1F)
                                                      .build();
        new CrudRequesterAsResponse(Endpoints.DEPOSIT, userSpec(user), forbiddenSpec(UNAUTHORIZED_ACCESS.getMessage()))
            .post(depositRequest);

        assertHasSize(CHECK_FIELD.formatted(ACCOUNTS), getAllAccounts(user), 0);

        List<AccountsDao> accountsDBList = selectFromAccountsByCustomerId(user.getId());
        assertHasSize(CHECK_COUNT.formatted(ACCOUNTS), accountsDBList, 0);
    }

    @Test
    @UserSession(countUsers = 2)
    public void negativeDepositToAnotherAccountTest() {
        CreateUserResponse userFirst = UserContext.getUser(1);
        AccountModel accountFirstUser = createAccount(userFirst);
        long idFirstAccount = accountFirstUser.getId();

        CreateUserResponse userSecond = UserContext.getUser(2);
        AccountModel accountSecondUser = createAccount(userSecond);
        long idSecondAccount = accountSecondUser.getId();

        DepositRequest depositRequest = DepositRequest.builder()
                                                      .id(idFirstAccount)
                                                      .balance(1F)
                                                      .build();
        new CrudRequesterAsResponse(Endpoints.DEPOSIT, userSpec(userSecond),
                                    forbiddenSpec(UNAUTHORIZED_ACCESS.getMessage()))
            .post(depositRequest);

        accountSecondUser = getAllAccounts(userSecond).stream()
                                                      .filter(accountModel ->
                                                                  accountModel.getId() == idSecondAccount)
                                                      .findFirst().orElseThrow();
        assertIsEqualTo(accountSecondUser.getBalance(), CHECK_FIELD.formatted(BALANCE), 0f);

        AccountsDao accountFirstUSerDB = selectFromAccountsById(idFirstAccount);
        assertIsNotNull(CHECK_RECORD_EXIST.formatted(ACCOUNTS), accountFirstUSerDB);
        assertIsEqualTo(accountFirstUSerDB.getBalance(), CHECK_FIELD.formatted(BALANCE), 0f);

        accountFirstUser = getAllAccounts(userFirst).stream()
                                                    .filter(accountModel ->
                                                                accountModel.getId() == idFirstAccount)
                                                    .findFirst().orElseThrow();
        assertIsEqualTo(accountFirstUser.getBalance(), CHECK_FIELD.formatted(BALANCE), 0f);

        AccountsDao accountSecondUSerDB = selectFromAccountsById(idSecondAccount);
        assertIsNotNull(CHECK_RECORD_EXIST.formatted(ACCOUNTS), accountSecondUSerDB);
        assertIsEqualTo(accountSecondUSerDB.getBalance(), CHECK_FIELD.formatted(BALANCE), 0f);
    }
}
