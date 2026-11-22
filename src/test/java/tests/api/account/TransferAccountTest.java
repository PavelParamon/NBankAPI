package tests.api.account;

import api.dto.account.AccountModel;
import api.dto.account.TransactionModel;
import api.dto.account.TransferModelRequest;
import api.dto.account.TransferModelResponse;
import api.dto.account.expected.ExpectedAccount;
import api.dto.account.expected.ExpectedTransaction;
import api.dto.admin.CreateUserRequest;
import api.dto.admin.CreateUserResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import api.requests.requesters.CrudRequesterAsResponse;
import tests.api.BaseTest;
import api.utils.RandomModelGenerator;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static api.assertions.AccountAssert.*;
import static common.CommonAssert.assertIsEqualTo;
import static api.assertions.ConstantsAsserts.CHECK_FIELD;
import static api.dto.account.TypeTransaction.TRANSFER_IN;
import static api.dto.account.TypeTransaction.TRANSFER_OUT;
import static api.requests.endpoints.Endpoints.TRANSFER;
import static api.specs.RequestSpecs.userSpec;
import static api.specs.ResponseSpecs.badRequestSpec;
import static api.steps.AccountsSteps.*;
import static api.steps.AdminSteps.createUser;
import static api.steps.AdminSteps.deleteUsersById;
import static api.steps.CustomerSteps.getAllAccounts;
import static assertions.AccountAssert.*;
import static assertions.CommonAssert.assertIsEqualTo;
import static assertions.ConstantsAsserts.BALANCE;
import static assertions.ConstantsAsserts.CHECK_FIELD;
import static dto.account.TypeTransaction.TRANSFER_IN;
import static dto.account.TypeTransaction.TRANSFER_OUT;
import static requests.endpoints.Endpoints.TRANSFER;
import static specs.RequestSpecs.userSpec;
import static specs.ResponseSpecs.badRequestSpec;
import static steps.AccountsSteps.*;
import static steps.AdminSteps.createUser;
import static steps.AdminSteps.deleteUsersById;
import static steps.AuthSteps.login;
import static steps.CustomerSteps.getAllAccounts;
import static utils.ErrorConstants.INVALID_TRANSFER;

public class TransferAccountTest extends BaseTest {

    private CreateUserResponse createFirstUserResponse;
    private CreateUserResponse createSecondUserResponse;

    @AfterEach
    void afterEach(TestInfo testInfo) {
        String methodName = testInfo.getTestMethod()
                .orElseThrow()
                .getName();

        if (methodName.equals("checkE2ETransferAmountToAnotherAccountTest")) {
            deleteUsersById(createFirstUserResponse.getId());
            deleteUsersById(createSecondUserResponse.getId());
        } else {
            deleteUsersById(createFirstUserResponse.getId());
        }
    }

    @Test
    public void checkE2ETransferAmountToAnotherAccountTest() {
        float transferAmount = 10000F;
        float depositAmount = transferAmount / 2;

        CreateUserRequest createUserFirstRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        createFirstUserResponse = createUser(createUserFirstRequest);
        AccountModel accountFirstUser = createAccount(createUserFirstRequest);
        long idFirstAccount = accountFirstUser.getId();
        accountFirstUser = depositAccount(createUserFirstRequest, idFirstAccount, depositAmount);
        accountFirstUser = depositAccount(createUserFirstRequest, idFirstAccount, depositAmount);
        assertIsEqualTo(accountFirstUser.getBalance(), CHECK_FIELD.formatted("balance"), transferAmount);
        accountFirstUser = depositAccount(idFirstAccount, depositAmount);
        accountFirstUser = depositAccount(idFirstAccount, depositAmount);
        assertIsEqualTo(accountFirstUser.getBalance(), CHECK_FIELD.formatted(BALANCE), transferAmount);

        CreateUserRequest createUserSecondRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        createSecondUserResponse= createUser(createUserSecondRequest);
        AccountModel accountSecondUser = createAccount(createUserSecondRequest);
        long idSecondAccount = accountSecondUser.getId();
        assertIsEqualTo(accountSecondUser.getBalance(), CHECK_FIELD.formatted(BALANCE), 0f);


        TransferModelRequest transferModelRequest = TransferModelRequest.builder()
                .senderAccountId(idFirstAccount)
                .receiverAccountId(idSecondAccount)
                .amount(transferAmount)
                .build();

        TransferModelResponse transferAmountResponse = transferAmountToAccount(createUserFirstRequest, transferModelRequest);
        assertTransferToAccount(transferModelRequest, transferAmountResponse);

        accountFirstUser = getAllAccounts(createUserFirstRequest).getFirst();
        assertIsEqualTo(accountFirstUser.getBalance(), CHECK_FIELD.formatted("balance"), 0f);
        accountFirstUser = getAllAccounts().getFirst();
        assertIsEqualTo(accountFirstUser.getBalance(), CHECK_FIELD.formatted(BALANCE), 0f);
        assertAccount(accountFirstUser, new ExpectedAccount(accountFirstUser.getId(), accountFirstUser.getAccountNumber()));

        TransactionModel transactionOut = accountFirstUser.getTransactions().stream()
                .filter(transactionModel -> transactionModel.getType() == TRANSFER_OUT).findFirst().orElseThrow();
        LocalDateTime expectedDate = LocalDateTime.now(ZoneOffset.UTC);
        assertTransactionAccount(transactionOut,
                new ExpectedTransaction(transferAmount, TRANSFER_OUT, expectedDate, idSecondAccount));

        List<TransactionModel> transactionModels = getAllTransactions(createUserFirstRequest, idFirstAccount);
        transactionOut = transactionModels.stream()
                .filter(transactionModel -> transactionModel.getType() == TRANSFER_OUT).findFirst().orElseThrow();
        assertTransactionAccount(transactionOut,
                new ExpectedTransaction(transferAmount, TRANSFER_OUT, expectedDate, idSecondAccount));

        accountSecondUser = getAllAccounts(createUserSecondRequest).getFirst();

        assertIsEqualTo(accountSecondUser.getBalance(), CHECK_FIELD.formatted(BALANCE), transferAmount);
        assertAccount(accountSecondUser, new ExpectedAccount(accountSecondUser.getId(), accountSecondUser.getAccountNumber()));

        TransactionModel transactionIn = accountSecondUser.getTransactions().stream()
                .filter(transactionModel -> transactionModel.getType() == TRANSFER_IN).findFirst().orElseThrow();
        expectedDate = LocalDateTime.now(ZoneOffset.UTC);
        assertTransactionAccount(transactionIn,
                new ExpectedTransaction(transferAmount, TRANSFER_IN, expectedDate, idFirstAccount));

        transactionModels = getAllTransactions(createUserSecondRequest, idSecondAccount);
        transactionIn = transactionModels.stream()
                .filter(transactionModel -> transactionModel.getType() == TRANSFER_IN).findFirst().orElseThrow();
        assertTransactionAccount(transactionIn,
                new ExpectedTransaction(transferAmount, TRANSFER_IN, expectedDate, idFirstAccount));
    }

    @Test
    public void transferAmountToMyAccountTest() {
        float amount = 0.1F;

        CreateUserRequest createUserRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        createFirstUserResponse = createUser(createUserRequest);
        AccountModel firstAccount = createAccount(createUserRequest);
        long idFirstAccount = firstAccount.getId();
        firstAccount = depositAccount(createUserRequest, idFirstAccount, amount);
        assertIsEqualTo(firstAccount.getBalance(), CHECK_FIELD.formatted("balance"), amount);
        firstAccount = depositAccount(idFirstAccount, amount);
        assertIsEqualTo(firstAccount.getBalance(), CHECK_FIELD.formatted(BALANCE), amount);

        AccountModel secondAccount = createAccount(createUserRequest);
        long idSecondAccount = secondAccount.getId();
        assertIsEqualTo(secondAccount.getBalance(), CHECK_FIELD.formatted(BALANCE), 0f);

        TransferModelRequest transferModelRequest = TransferModelRequest.builder()
                .senderAccountId(idFirstAccount)
                .receiverAccountId(idSecondAccount)
                .amount(amount)
                .build();

        TransferModelResponse transferAmountResponse = transferAmountToAccount(createUserRequest, transferModelRequest);
        assertTransferToAccount(transferModelRequest, transferAmountResponse);

        firstAccount = getAllAccounts(createUserRequest).stream()
                .filter(accountModel -> accountModel.getId() == idFirstAccount).findFirst().orElseThrow();

        assertIsEqualTo(firstAccount.getBalance(), CHECK_FIELD.formatted(BALANCE), 0f);
        assertAccount(firstAccount, new ExpectedAccount(firstAccount.getId(), firstAccount.getAccountNumber()));

        TransactionModel transactionOut = firstAccount.getTransactions().stream()
                .filter(transactionModel -> transactionModel.getType() == TRANSFER_OUT).findFirst().orElseThrow();
        LocalDateTime expectedDate = LocalDateTime.now(ZoneOffset.UTC);
        assertTransactionAccount(transactionOut,
                new ExpectedTransaction(amount, TRANSFER_OUT, expectedDate, idSecondAccount));


        secondAccount = getAllAccounts(createUserRequest).stream()
                .filter(accountModel -> accountModel.getId() == idSecondAccount).findFirst().orElseThrow();
        ;

        assertIsEqualTo(secondAccount.getBalance(), CHECK_FIELD.formatted(BALANCE), amount);
        assertAccount(secondAccount, new ExpectedAccount(secondAccount.getId(), secondAccount.getAccountNumber()));

        TransactionModel transactionIn = secondAccount.getTransactions().stream()
                .filter(transactionModel -> transactionModel.getType() == TRANSFER_IN).findFirst().orElseThrow();
        expectedDate = LocalDateTime.now(ZoneOffset.UTC);
        assertTransactionAccount(transactionIn,
                new ExpectedTransaction(amount, TRANSFER_IN, expectedDate, idFirstAccount));
    }

    @MethodSource("api.testData.TransferTestData#methodSourceForNegativeTransferAmount")
    @ParameterizedTest
    public void negativeTransferAmountTest(float amount, String error) {
        CreateUserRequest createUserRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        createFirstUserResponse = createUser(createUserRequest);
        AccountModel firstAccount = createAccount(createUserRequest);
        long idFirstAccount = firstAccount.getId();

        AccountModel secondAccount = createAccount(createUserRequest);
        long idSecondAccount = secondAccount.getId();

        TransferModelRequest transferModelRequest = TransferModelRequest.builder()
                .senderAccountId(idFirstAccount)
                .receiverAccountId(idSecondAccount)
                .amount(amount)
                .build();

        new CrudRequesterAsResponse(TRANSFER, userSpec(createUserRequest), badRequestSpec(error))
                .post(transferModelRequest);

        firstAccount = getAllAccounts().stream()
                .filter(accountModel -> accountModel.getId() == idFirstAccount).findFirst().orElseThrow();
        assertIsEqualTo(firstAccount.getBalance(), CHECK_FIELD.formatted(BALANCE), 0f);

        secondAccount = getAllAccounts().stream()
                .filter(accountModel -> accountModel.getId() == idSecondAccount).findFirst().orElseThrow();
        assertIsEqualTo(secondAccount.getBalance(), CHECK_FIELD.formatted(BALANCE), 0f);
    }

    @Test
    public void negativeTransferAmountMoreBalanceTest() {
        float amount = 100f;

        CreateUserRequest createUserRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        createFirstUserResponse = createUser(createUserRequest);
        AccountModel firstAccount = createAccount(createUserRequest);
        long idFirstAccount = firstAccount.getId();
        firstAccount = depositAccount(createUserRequest, idFirstAccount, amount);
        assertIsEqualTo(firstAccount.getBalance(), CHECK_FIELD.formatted("balance"), amount);
        firstAccount = depositAccount(idFirstAccount, amount);
        assertIsEqualTo(firstAccount.getBalance(), CHECK_FIELD.formatted(BALANCE), amount);

        AccountModel secondAccount = createAccount(createUserRequest);
        long idSecondAccount = secondAccount.getId();

        TransferModelRequest transferModelRequest = TransferModelRequest.builder()
                .senderAccountId(idFirstAccount)
                .receiverAccountId(idSecondAccount)
                .amount(amount + 0.01f)
                .build();

        new CrudRequesterAsResponse(TRANSFER, userSpec(), badRequestSpec(INVALID_TRANSFER.getMessage()))
        new CrudRequesterAsResponse(TRANSFER, userSpec(createUserRequest), badRequestSpec("Invalid transfer: insufficient funds or invalid accounts"))
                .post(transferModelRequest);

        firstAccount = getAllAccounts().stream()
                .filter(accountModel -> accountModel.getId() == idFirstAccount).findFirst().orElseThrow();
        assertIsEqualTo(firstAccount.getBalance(), CHECK_FIELD.formatted(BALANCE), amount);

        secondAccount = getAllAccounts().stream()
                .filter(accountModel -> accountModel.getId() == idSecondAccount).findFirst().orElseThrow();
        assertIsEqualTo(secondAccount.getBalance(), CHECK_FIELD.formatted(BALANCE), 0f);
    }

    @Test
    public void negativeTransferAmountToNotExistAccountTest() {
        float amount = 100f;

        CreateUserRequest createUserRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        createFirstUserResponse= createUser(createUserRequest);
        AccountModel firstAccount = createAccount(createUserRequest);
        long idFirstAccount = firstAccount.getId();
        firstAccount = depositAccount(createUserRequest, idFirstAccount, amount);
        assertIsEqualTo(firstAccount.getBalance(), CHECK_FIELD.formatted("balance"), amount);
        firstAccount = depositAccount(idFirstAccount, amount);
        assertIsEqualTo(firstAccount.getBalance(), CHECK_FIELD.formatted(BALANCE), amount);

        TransferModelRequest transferModelRequest = TransferModelRequest.builder()
                .senderAccountId(idFirstAccount)
                .receiverAccountId(99999999L)
                .amount(amount)
                .build();

        new CrudRequesterAsResponse(TRANSFER, userSpec(createUserRequest), badRequestSpec("Invalid transfer: insufficient funds or invalid accounts"))
        new CrudRequesterAsResponse(TRANSFER, userSpec(), badRequestSpec(INVALID_TRANSFER.getMessage()))
                .post(transferModelRequest);

        firstAccount = getAllAccounts().stream()
                .filter(accountModel -> accountModel.getId() == idFirstAccount).findFirst().orElseThrow();
        assertIsEqualTo(firstAccount.getBalance(), CHECK_FIELD.formatted(BALANCE), amount);
    }
}
