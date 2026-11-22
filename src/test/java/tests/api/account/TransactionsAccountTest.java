package tests.api.account;

import api.dto.account.AccountModel;
import api.dto.account.TransactionModel;
import api.dto.account.TransferModelRequest;
import api.dto.account.TransferModelResponse;
import api.dto.account.expected.ExpectedTransaction;
import api.dto.admin.CreateUserRequest;
import api.dto.admin.CreateUserResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import api.requests.requesters.CrudRequesterAsResponse;
import tests.api.BaseTest;
import api.utils.RandomModelGenerator;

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
    public void getTransactionDepositAccountTest() {
        float deposit = 100f;

        CreateUserRequest createUserRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        createFirstUserResponse = createUser(createUserRequest);
        AccountModel account = createAccount(createUserRequest);
        long idAccount = account.getId();

        depositAccount(createUserRequest, idAccount, deposit);

        List<TransactionModel> transactions = getAllTransactions(createUserRequest, idAccount);
        TransactionModel transactionDeposit = transactions.stream()
                .filter(transactionModel -> transactionModel.getType() == DEPOSIT).findFirst().orElseThrow();

        assertTransactionAccount(transactionDeposit,
                new ExpectedTransaction(deposit, DEPOSIT, LocalDateTime.now(ZoneOffset.UTC), idAccount));
    }

    @Test
    public void getTransactionTransferAccountTest() {
        float amount = 0.1F;
        LocalDateTime expectedDate = LocalDateTime.now(ZoneOffset.UTC);

        CreateUserRequest createUserRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        createFirstUserResponse = createUser(createUserRequest);
        AccountModel firstAccount = createAccount(createUserRequest);
        long idFirstAccount = firstAccount.getId();
        depositAccount(createUserRequest, idFirstAccount, amount);

        AccountModel secondAccount = createAccount(createUserRequest);
        long idSecondAccount = secondAccount.getId();

        TransferModelRequest transferModelRequest = TransferModelRequest.builder()
                .senderAccountId(idFirstAccount)
                .receiverAccountId(idSecondAccount)
                .amount(amount)
                .build();

        TransferModelResponse transferAmountResponse = transferAmountToAccount(createUserRequest, transferModelRequest);
        assertTransferToAccount(transferModelRequest, transferAmountResponse);

        List<TransactionModel> transactions = getAllTransactions(createUserRequest, idFirstAccount);
        TransactionModel transactionOut = transactions.stream()
                .filter(transactionModel -> transactionModel.getType() == TRANSFER_OUT).findFirst().orElseThrow();
        assertTransactionAccount(transactionOut,
                new ExpectedTransaction(amount, TRANSFER_OUT, expectedDate, idSecondAccount));


        transactions = getAllTransactions(createUserRequest, idSecondAccount);
        TransactionModel transactionIn = transactions.stream()
                .filter(transactionModel -> transactionModel.getType() == TRANSFER_IN).findFirst().orElseThrow();
        assertTransactionAccount(transactionIn,
                new ExpectedTransaction(amount, TRANSFER_IN, expectedDate, idFirstAccount));
    }

    @Test
    public void negativeGetTransactionForNotExistAccountTest() {
        CreateUserRequest createUserRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        createFirstUserResponse = createUser(createUserRequest);

        new CrudRequesterAsResponse(TRANSACTIONS, userSpec(createUserRequest), forbiddenSpec("You do not have permission to access this account"))
                .get(Map.of("id", String.valueOf(99999999L)));
        new CrudRequesterAsResponse(TRANSACTIONS, userSpec(), forbiddenSpec(DO_NOT_HAVE_PERMISSION.getMessage()))
                .get(Map.of(PARAM_GET_TRANSACTION, String.valueOf(99999999L)));
    }

    @Test
    public void negativeGetTransactionForAnotherAccountTest() {
        CreateUserRequest createUserFirstRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        createFirstUserResponse = createUser(createUserFirstRequest);
        AccountModel accountFirstUser = createAccount(createUserFirstRequest);
        long idFirstUserAccount = accountFirstUser.getId();

        CreateUserRequest createUserSecondRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        createSecondUserResponse = createUser(createUserSecondRequest);
        createAccount(createUserSecondRequest);

        new CrudRequesterAsResponse(TRANSACTIONS, userSpec(createUserSecondRequest), forbiddenSpec("You do not have permission to access this account"))
                .get(Map.of("id", String.valueOf(idFirstUserAccount)));
        new CrudRequesterAsResponse(TRANSACTIONS, userSpec(), forbiddenSpec(DO_NOT_HAVE_PERMISSION.getMessage()))
                .get(Map.of(PARAM_GET_TRANSACTION, String.valueOf(idFirstUserAccount)));
    }
}
