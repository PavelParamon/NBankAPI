package tests.api.account;

import api.dto.account.AccountModel;
import api.dto.account.TransactionModel;
import api.dto.account.TransferModelRequest;
import api.dto.account.TransferModelResponse;
import api.dto.account.expected.ExpectedTransaction;
import api.dto.admin.CreateUserRequest;
import api.requests.requesters.CrudRequesterAsResponse;
import common.annotations.UserSession;
import common.storage.UserContext;
import org.junit.jupiter.api.Test;
import tests.api.BaseTest;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;

import static api.assertions.AccountAssert.assertTransactionAccount;
import static api.assertions.AccountAssert.assertTransferToAccount;
import static api.dto.account.TypeTransaction.*;
import static api.requests.endpoints.Endpoints.TRANSACTIONS;
import static api.specs.RequestSpecs.userSpec;
import static api.specs.ResponseSpecs.forbiddenSpec;
import static api.steps.AccountsSteps.*;
import static api.steps.AdminSteps.createUser;
import static api.steps.AdminSteps.deleteUsersById;
import static assertions.AccountAssert.assertTransactionAccount;
import static assertions.AccountAssert.assertTransferToAccount;
import static dto.account.TypeTransaction.*;
import static requests.endpoints.Endpoints.TRANSACTIONS;
import static specs.RequestSpecs.userSpec;
import static specs.ResponseSpecs.forbiddenSpec;
import static steps.AccountsSteps.*;
import static steps.AdminSteps.createUser;
import static steps.AdminSteps.deleteUsersById;
import static utils.ErrorConstants.DO_NOT_HAVE_PERMISSION;

public class TransactionsAccountTest extends BaseTest {

    private CreateUserResponse createFirstUserResponse;
    private CreateUserResponse createSecondUserResponse;
    private final String PARAM_GET_TRANSACTION = "id";

    @AfterEach
    void afterEach(TestInfo testInfo) {
        String methodName = testInfo.getTestMethod()
                .orElseThrow()
                .getName();

        if (methodName.equals("negativeGetTransactionForAnotherAccountTest")) {
            deleteUsersById(createFirstUserResponse.getId());
            deleteUsersById(createSecondUserResponse.getId());
        } else {
            deleteUsersById(createFirstUserResponse.getId());
        }
    }

    @Test
    @UserSession
    public void getTransactionDepositAccountTest() {
        float deposit = 100f;

        CreateUserRequest user = UserContext.getUser(1);
        AccountModel account = createAccount(user);
        long idAccount = account.getId();

        depositAccount(user, idAccount, deposit);

        List<TransactionModel> transactions = getAllTransactions(user, idAccount);
        TransactionModel transactionDeposit = transactions.stream()
                .filter(transactionModel -> transactionModel.getType() == DEPOSIT).findFirst().orElseThrow();

        assertTransactionAccount(transactionDeposit,
                new ExpectedTransaction(deposit, DEPOSIT, LocalDateTime.now(ZoneOffset.UTC), idAccount));
    }

    @Test
    @UserSession
    public void getTransactionTransferAccountTest() {
        float amount = 0.1F;
        LocalDateTime expectedDate = LocalDateTime.now(ZoneOffset.UTC);

        CreateUserRequest user = UserContext.getUser(1);
        AccountModel firstAccount = createAccount(user);
        long idFirstAccount = firstAccount.getId();
        depositAccount(user, idFirstAccount, amount);

        AccountModel secondAccount = createAccount(user);
        long idSecondAccount = secondAccount.getId();

        TransferModelRequest transferModelRequest = TransferModelRequest.builder()
                .senderAccountId(idFirstAccount)
                .receiverAccountId(idSecondAccount)
                .amount(amount)
                .build();

        TransferModelResponse transferAmountResponse = transferAmountToAccount(user, transferModelRequest);
        assertTransferToAccount(transferModelRequest, transferAmountResponse);

        List<TransactionModel> transactions = getAllTransactions(user, idFirstAccount);
        TransactionModel transactionOut = transactions.stream()
                .filter(transactionModel -> transactionModel.getType() == TRANSFER_OUT).findFirst().orElseThrow();
        assertTransactionAccount(transactionOut,
                new ExpectedTransaction(amount, TRANSFER_OUT, expectedDate, idSecondAccount));


        transactions = getAllTransactions(user, idSecondAccount);
        TransactionModel transactionIn = transactions.stream()
                .filter(transactionModel -> transactionModel.getType() == TRANSFER_IN).findFirst().orElseThrow();
        assertTransactionAccount(transactionIn,
                new ExpectedTransaction(amount, TRANSFER_IN, expectedDate, idFirstAccount));
    }

    @Test
    @UserSession
    public void negativeGetTransactionForNotExistAccountTest() {
        CreateUserRequest user = UserContext.getUser(1);

        new CrudRequesterAsResponse(TRANSACTIONS, userSpec(user), forbiddenSpec("You do not have permission to access this account"))
                .get(Map.of("id", String.valueOf(99999999L)));
        new CrudRequesterAsResponse(TRANSACTIONS, userSpec(), forbiddenSpec(DO_NOT_HAVE_PERMISSION.getMessage()))
                .get(Map.of(PARAM_GET_TRANSACTION, String.valueOf(99999999L)));
    }

    @Test
    @UserSession(countUsers = 2)
    public void negativeGetTransactionForAnotherAccountTest() {
        CreateUserRequest createUserFirstRequest = UserContext.getUser(1);
        AccountModel accountFirstUser = createAccount(createUserFirstRequest);
        long idFirstUserAccount = accountFirstUser.getId();

        CreateUserRequest createUserSecondRequest = UserContext.getUser(2);
        createAccount(createUserSecondRequest);

        new CrudRequesterAsResponse(TRANSACTIONS, userSpec(createUserSecondRequest), forbiddenSpec("You do not have permission to access this account"))
                .get(Map.of("id", String.valueOf(idFirstUserAccount)));
        new CrudRequesterAsResponse(TRANSACTIONS, userSpec(), forbiddenSpec(DO_NOT_HAVE_PERMISSION.getMessage()))
                .get(Map.of(PARAM_GET_TRANSACTION, String.valueOf(idFirstUserAccount)));
    }
}
