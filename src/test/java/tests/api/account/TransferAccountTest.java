package tests.api.account;

import api.dao.AccountsDao;
import api.dao.TransactionsDao;
import api.dao.expected.ExpectedAccountDB;
import api.dao.expected.ExpectedTransactionDB;
import api.dto.account.AccountModel;
import api.dto.account.TransactionModel;
import api.dto.account.TransferModelRequest;
import api.dto.account.TransferModelResponse;
import api.dto.account.expected.ExpectedAccount;
import api.dto.account.expected.ExpectedTransaction;
import api.dto.admin.CreateUserResponse;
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

import static api.assertions.AccountAssert.assertAccount;
import static api.assertions.AccountAssert.assertTransactionAccount;
import static api.assertions.AccountAssert.assertTransferToAccount;
import static api.assertions.ConstantsAsserts.ACCOUNTS;
import static api.assertions.ConstantsAsserts.BALANCE;
import static api.assertions.ConstantsAsserts.CHECK_COUNT;
import static api.assertions.ConstantsAsserts.CHECK_FIELD;
import static api.assertions.ConstantsAsserts.CHECK_RECORD_EXIST;
import static api.assertions.ConstantsAsserts.CHECK_RECORD_NOT_EXIST;
import static api.assertions.ConstantsAsserts.TRANSACTIONS;
import static api.assertions.ModelsAssert.assertThatModels;
import static api.dto.account.TypeTransaction.TRANSFER_IN;
import static api.dto.account.TypeTransaction.TRANSFER_OUT;
import static api.requests.endpoints.Endpoints.TRANSFER;
import static api.specs.RequestSpecs.userSpec;
import static api.specs.ResponseSpecs.badRequestSpec;
import static api.steps.api.AccountsSteps.createAccount;
import static api.steps.api.AccountsSteps.depositAccount;
import static api.steps.api.AccountsSteps.getAllTransactions;
import static api.steps.api.AccountsSteps.transferAmountToAccount;
import static api.steps.api.CustomerSteps.getAllAccounts;
import static api.steps.db.AccountsSteps.selectFromAccountsById;
import static api.steps.db.TransactionsSteps.selectFromTransactionsByAccountId;
import static api.utils.constants.ErrorConstants.INVALID_TRANSFER;
import static common.CommonAssert.assertHasSize;
import static common.CommonAssert.assertIsEqualTo;
import static common.CommonAssert.assertIsNotNull;
import static common.CommonAssert.assertIsNull;

public class TransferAccountTest extends BaseTest {

    @Test
    @UserSession(countUsers = 2)
    public void checkE2ETransferAmountToAnotherAccountTest() {
        float transferAmount = 10000F;
        float depositAmount = transferAmount / 2;

        CreateUserResponse userFirst = UserContext.getUser(1);
        AccountModel accountFirstUser = createAccount(userFirst);
        long idFirstAccount = accountFirstUser.getId();
        accountFirstUser = depositAccount(userFirst, accountFirstUser, depositAmount);
        accountFirstUser = depositAccount(userFirst, accountFirstUser, depositAmount);
        assertIsEqualTo(accountFirstUser.getBalance(), CHECK_FIELD.formatted(BALANCE), transferAmount);

        AccountsDao accountFirstDB = selectFromAccountsById(idFirstAccount);
        assertIsNotNull(CHECK_RECORD_EXIST.formatted(ACCOUNTS), accountFirstDB);
        assertThatModels(new ExpectedAccountDB(transferAmount, accountFirstUser.getAccountNumber(),
                                               userFirst.getId()), accountFirstDB).isEqual();

        CreateUserResponse userSecond = UserContext.getUser(2);
        AccountModel accountSecondUser = createAccount(userSecond);
        long idSecondAccount = accountSecondUser.getId();
        assertIsEqualTo(accountSecondUser.getBalance(), CHECK_FIELD.formatted(BALANCE), 0f);

        AccountsDao accountSecondDB = selectFromAccountsById(idSecondAccount);
        assertIsNotNull(CHECK_RECORD_EXIST.formatted(ACCOUNTS), accountSecondDB);
        assertThatModels(new ExpectedAccountDB(0f, accountSecondUser.getAccountNumber(),
                                               userSecond.getId()), accountSecondDB).isEqual();

        TransferModelRequest transferModelRequest = TransferModelRequest.builder()
                                                                        .senderAccountId(idFirstAccount)
                                                                        .receiverAccountId(idSecondAccount)
                                                                        .amount(transferAmount)
                                                                        .build();

        TransferModelResponse transferAmountResponse = transferAmountToAccount(userFirst, transferModelRequest);
        assertTransferToAccount(transferModelRequest, transferAmountResponse);

        accountFirstUser = getAllAccounts(userFirst).getFirst();
        assertIsEqualTo(accountFirstUser.getBalance(), CHECK_FIELD.formatted(BALANCE), 0f);
        assertAccount(accountFirstUser, new ExpectedAccount(accountFirstUser.getId(),
                                                            accountFirstUser.getAccountNumber()));

        accountFirstDB = selectFromAccountsById(idFirstAccount);
        assertIsEqualTo(accountFirstDB.getBalance(), CHECK_FIELD.formatted(BALANCE), 0f);

        TransactionModel transactionOut = accountFirstUser.getTransactions().stream()
                                                          .filter(transactionModel ->
                                                                      transactionModel.getType() == TRANSFER_OUT)
                                                          .findFirst().orElseThrow();
        LocalDateTime expectedDate = LocalDateTime.now(ZoneOffset.UTC);
        assertTransactionAccount(transactionOut,
                                 new ExpectedTransaction(transferAmount, TRANSFER_OUT, expectedDate, idSecondAccount));

        List<TransactionModel> transactionModels = getAllTransactions(userFirst, idFirstAccount);
        transactionOut = transactionModels.stream()
                                          .filter(transactionModel ->
                                                      transactionModel.getType() == TRANSFER_OUT)
                                          .findFirst().orElseThrow();
        assertTransactionAccount(transactionOut,
                                 new ExpectedTransaction(transferAmount, TRANSFER_OUT, expectedDate, idSecondAccount));

        List<TransactionsDao> transactionsDaoList = selectFromTransactionsByAccountId(idFirstAccount);
        assertHasSize(CHECK_COUNT.formatted(TRANSACTIONS), transactionsDaoList, 3);
        TransactionsDao transactionFirstUserDB =
            transactionsDaoList.stream()
                               .filter(transactionsDao ->
                                           transactionsDao.getType()
                                                          .equals(TRANSFER_OUT.name()))
                               .findFirst().orElseThrow();
        assertThatModels(new ExpectedTransactionDB(transferAmount, TRANSFER_OUT.name(),
                                                   idFirstAccount, idSecondAccount), transactionFirstUserDB).isEqual();

        accountSecondUser = getAllAccounts(userSecond).getFirst();
        assertIsEqualTo(accountSecondUser.getBalance(), CHECK_FIELD.formatted(BALANCE), transferAmount);
        assertAccount(accountSecondUser, new ExpectedAccount(accountSecondUser.getId(),
                                                             accountSecondUser.getAccountNumber()));

        accountSecondDB = selectFromAccountsById(idSecondAccount);
        assertIsEqualTo(accountSecondDB.getBalance(), CHECK_FIELD.formatted(BALANCE), transferAmount);

        TransactionModel transactionIn = accountSecondUser.getTransactions().stream()
                                                          .filter(transactionModel ->
                                                                      transactionModel.getType() == TRANSFER_IN)
                                                          .findFirst().orElseThrow();
        expectedDate = LocalDateTime.now(ZoneOffset.UTC);
        assertTransactionAccount(transactionIn,
                                 new ExpectedTransaction(transferAmount, TRANSFER_IN, expectedDate, idFirstAccount));

        transactionModels = getAllTransactions(userSecond, idSecondAccount);
        transactionIn = transactionModels.stream()
                                         .filter(transactionModel ->
                                                     transactionModel.getType() == TRANSFER_IN)
                                         .findFirst().orElseThrow();
        assertTransactionAccount(transactionIn,
                                 new ExpectedTransaction(transferAmount, TRANSFER_IN, expectedDate, idFirstAccount));

        transactionsDaoList = selectFromTransactionsByAccountId(idSecondAccount);
        assertHasSize(CHECK_COUNT.formatted(TRANSACTIONS), transactionsDaoList, 1);
        TransactionsDao transactionSecondUserDB =
            transactionsDaoList.stream()
                               .filter(transactionsDao ->
                                           transactionsDao.getType().equals(TRANSFER_IN.name()))
                               .findFirst().orElseThrow();
        assertThatModels(new ExpectedTransactionDB(transferAmount, TRANSFER_IN.name(),
                                                   idSecondAccount, idFirstAccount), transactionSecondUserDB).isEqual();
    }

    @Test
    @UserSession
    public void transferAmountToMyAccountTest() {
        float amount = 0.1F;

        CreateUserResponse user = UserContext.getUser(1);
        AccountModel firstAccount = createAccount(user);
        long idFirstAccount = firstAccount.getId();
        firstAccount = depositAccount(user, firstAccount, amount);
        assertIsEqualTo(firstAccount.getBalance(), CHECK_FIELD.formatted(BALANCE), amount);

        AccountsDao accountFirstDB = selectFromAccountsById(idFirstAccount);
        assertIsEqualTo(accountFirstDB.getBalance(), CHECK_FIELD.formatted(BALANCE), amount);

        AccountModel secondAccount = createAccount(user);
        long idSecondAccount = secondAccount.getId();
        assertIsEqualTo(secondAccount.getBalance(), CHECK_FIELD.formatted(BALANCE), 0f);

        AccountsDao accountSecondDB = selectFromAccountsById(idSecondAccount);
        assertIsEqualTo(accountSecondDB.getBalance(), CHECK_FIELD.formatted(BALANCE), 0f);

        TransferModelRequest transferModelRequest = TransferModelRequest.builder()
                                                                        .senderAccountId(idFirstAccount)
                                                                        .receiverAccountId(idSecondAccount)
                                                                        .amount(amount)
                                                                        .build();

        TransferModelResponse transferAmountResponse = transferAmountToAccount(user, transferModelRequest);
        assertTransferToAccount(transferModelRequest, transferAmountResponse);

        firstAccount = getAllAccounts(user).stream()
                                           .filter(accountModel ->
                                                       accountModel.getId() == idFirstAccount)
                                           .findFirst().orElseThrow();

        assertIsEqualTo(firstAccount.getBalance(), CHECK_FIELD.formatted(BALANCE), 0f);
        assertAccount(firstAccount, new ExpectedAccount(firstAccount.getId(), firstAccount.getAccountNumber()));

        accountFirstDB = selectFromAccountsById(idFirstAccount);
        assertIsEqualTo(accountFirstDB.getBalance(), CHECK_FIELD.formatted(BALANCE), 0f);

        TransactionModel transactionOut = firstAccount.getTransactions().stream()
                                                      .filter(transactionModel ->
                                                                  transactionModel.getType() == TRANSFER_OUT)
                                                      .findFirst().orElseThrow();
        LocalDateTime expectedDate = LocalDateTime.now(ZoneOffset.UTC);
        assertTransactionAccount(transactionOut,
                                 new ExpectedTransaction(amount, TRANSFER_OUT, expectedDate, idSecondAccount));

        List<TransactionsDao> transactionsDaoList = selectFromTransactionsByAccountId(idFirstAccount);
        assertHasSize(CHECK_COUNT.formatted(TRANSACTIONS), transactionsDaoList, 2);
        TransactionsDao transactionFirstUserDB =
            transactionsDaoList.stream()
                               .filter(transactionsDao ->
                                           transactionsDao.getType().equals(TRANSFER_OUT.name()))
                               .findFirst().orElseThrow();
        assertThatModels(new ExpectedTransactionDB(amount, TRANSFER_OUT.name(),
                                                   idFirstAccount, idSecondAccount), transactionFirstUserDB).isEqual();


        secondAccount = getAllAccounts(user).stream()
                                            .filter(accountModel ->
                                                        accountModel.getId() == idSecondAccount)
                                            .findFirst().orElseThrow();

        assertIsEqualTo(secondAccount.getBalance(), CHECK_FIELD.formatted(BALANCE), amount);
        assertAccount(secondAccount, new ExpectedAccount(secondAccount.getId(), secondAccount.getAccountNumber()));

        accountSecondDB = selectFromAccountsById(idSecondAccount);
        assertIsEqualTo(accountSecondDB.getBalance(), CHECK_FIELD.formatted(BALANCE), amount);

        TransactionModel transactionIn = secondAccount.getTransactions().stream()
                                                      .filter(transactionModel ->
                                                                  transactionModel.getType() == TRANSFER_IN)
                                                      .findFirst().orElseThrow();
        expectedDate = LocalDateTime.now(ZoneOffset.UTC);
        assertTransactionAccount(transactionIn,
                                 new ExpectedTransaction(amount, TRANSFER_IN, expectedDate, idFirstAccount));

        transactionsDaoList = selectFromTransactionsByAccountId(idSecondAccount);
        assertHasSize(CHECK_COUNT.formatted(TRANSACTIONS), transactionsDaoList, 1);
        TransactionsDao transactionSecondUserDB =
            transactionsDaoList.stream()
                               .filter(transactionsDao ->
                                           transactionsDao.getType()
                                                          .equals(TRANSFER_IN.name()))
                               .findFirst().orElseThrow();
        assertThatModels(new ExpectedTransactionDB(amount, TRANSFER_IN.name(), idSecondAccount,
                                                   idFirstAccount), transactionSecondUserDB).isEqual();
    }

    @MethodSource("api.testData.TransferTestData#methodSourceForNegativeTransferAmount")
    @ParameterizedTest
    @UserSession
    public void negativeTransferAmountTest(float amount, String error) {
        CreateUserResponse user = UserContext.getUser(1);
        AccountModel firstAccount = createAccount(user);
        long idFirstAccount = firstAccount.getId();

        AccountModel secondAccount = createAccount(user);
        long idSecondAccount = secondAccount.getId();

        TransferModelRequest transferModelRequest = TransferModelRequest.builder()
                                                                        .senderAccountId(idFirstAccount)
                                                                        .receiverAccountId(idSecondAccount)
                                                                        .amount(amount)
                                                                        .build();

        new CrudRequesterAsResponse(TRANSFER, userSpec(user), badRequestSpec(error))
            .post(transferModelRequest);

        firstAccount = getAllAccounts(user).stream()
                                           .filter(accountModel ->
                                                       accountModel.getId() == idFirstAccount)
                                           .findFirst().orElseThrow();
        assertIsEqualTo(firstAccount.getBalance(), CHECK_FIELD.formatted(BALANCE), 0f);

        AccountsDao accountFirstDB = selectFromAccountsById(idFirstAccount);
        assertIsEqualTo(accountFirstDB.getBalance(), CHECK_FIELD.formatted(BALANCE), 0f);

        secondAccount = getAllAccounts(user).stream()
                                            .filter(accountModel ->
                                                        accountModel.getId() == idSecondAccount)
                                            .findFirst().orElseThrow();
        assertIsEqualTo(secondAccount.getBalance(), CHECK_FIELD.formatted(BALANCE), 0f);

        AccountsDao accountSecondDB = selectFromAccountsById(idSecondAccount);
        assertIsEqualTo(accountSecondDB.getBalance(), CHECK_FIELD.formatted(BALANCE), 0f);
    }

    @Test
    @UserSession
    public void negativeTransferAmountMoreBalanceTest() {
        float amount = 100f;

        CreateUserResponse user = UserContext.getUser(1);
        AccountModel firstAccount = createAccount(user);
        long idFirstAccount = firstAccount.getId();
        firstAccount = depositAccount(user, firstAccount, amount);
        assertIsEqualTo(firstAccount.getBalance(), CHECK_FIELD.formatted(BALANCE), amount);

        AccountsDao accountFirstDB = selectFromAccountsById(idFirstAccount);
        assertIsEqualTo(accountFirstDB.getBalance(), CHECK_FIELD.formatted(BALANCE), amount);

        AccountModel secondAccount = createAccount(user);
        long idSecondAccount = secondAccount.getId();

        AccountsDao accountSecondDB = selectFromAccountsById(idSecondAccount);
        assertIsEqualTo(accountSecondDB.getBalance(), CHECK_FIELD.formatted(BALANCE), 0f);

        TransferModelRequest transferModelRequest = TransferModelRequest.builder()
                                                                        .senderAccountId(idFirstAccount)
                                                                        .receiverAccountId(idSecondAccount)
                                                                        .amount(amount + 0.01f)
                                                                        .build();

        new CrudRequesterAsResponse(TRANSFER, userSpec(user), badRequestSpec(INVALID_TRANSFER.getMessage()))
            .post(transferModelRequest);


        firstAccount = getAllAccounts(user).stream()
                                           .filter(accountModel ->
                                                       accountModel.getId() == idFirstAccount)
                                           .findFirst().orElseThrow();
        assertIsEqualTo(firstAccount.getBalance(), CHECK_FIELD.formatted(BALANCE), amount);

        accountFirstDB = selectFromAccountsById(idFirstAccount);
        assertIsEqualTo(accountFirstDB.getBalance(), CHECK_FIELD.formatted(BALANCE), amount);

        secondAccount = getAllAccounts(user).stream()
                                            .filter(accountModel ->
                                                        accountModel.getId() == idSecondAccount)
                                            .findFirst().orElseThrow();
        assertIsEqualTo(secondAccount.getBalance(), CHECK_FIELD.formatted(BALANCE), 0f);

        accountSecondDB = selectFromAccountsById(idSecondAccount);
        assertIsEqualTo(accountSecondDB.getBalance(), CHECK_FIELD.formatted(BALANCE), 0f);
    }

    @Test
    @UserSession
    public void negativeTransferAmountToNotExistAccountTest() {
        float amount = 100f;
        long notExistAccountId = 99999999L;

        CreateUserResponse user = UserContext.getUser(1);
        AccountModel firstAccount = createAccount(user);
        long idFirstAccount = firstAccount.getId();
        firstAccount = depositAccount(user, firstAccount, amount);
        assertIsEqualTo(firstAccount.getBalance(), CHECK_FIELD.formatted(BALANCE), amount);

        AccountsDao accountFirstDB = selectFromAccountsById(idFirstAccount);
        assertIsEqualTo(accountFirstDB.getBalance(), CHECK_FIELD.formatted(BALANCE), amount);

        AccountsDao accountNotExistDB = selectFromAccountsById(notExistAccountId);
        assertIsNull(CHECK_RECORD_NOT_EXIST.formatted(ACCOUNTS), accountNotExistDB);

        TransferModelRequest transferModelRequest = TransferModelRequest.builder()
                                                                        .senderAccountId(idFirstAccount)
                                                                        .receiverAccountId(notExistAccountId)
                                                                        .amount(amount)
                                                                        .build();

        new CrudRequesterAsResponse(TRANSFER, userSpec(user), badRequestSpec(INVALID_TRANSFER.getMessage()))
            .post(transferModelRequest);

        firstAccount = getAllAccounts(user).stream()
                                           .filter(accountModel ->
                                                       accountModel.getId() == idFirstAccount)
                                           .findFirst().orElseThrow();
        assertIsEqualTo(firstAccount.getBalance(), CHECK_FIELD.formatted(BALANCE), amount);

        accountFirstDB = selectFromAccountsById(idFirstAccount);
        assertIsEqualTo(accountFirstDB.getBalance(), CHECK_FIELD.formatted(BALANCE), amount);

        accountNotExistDB = selectFromAccountsById(notExistAccountId);
        assertIsNull(CHECK_RECORD_NOT_EXIST.formatted(ACCOUNTS), accountNotExistDB);
    }
}
