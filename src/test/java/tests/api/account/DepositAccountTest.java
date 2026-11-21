package tests.api.account;

import dto.account.AccountModel;
import dto.account.DepositRequest;
import dto.account.expected.ExpectedAccount;
import dto.account.expected.ExpectedTransaction;
import dto.admin.CreateUserRequest;
import dto.admin.CreateUserResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import requests.endpoints.Endpoints;
import requests.requesters.CrudRequesterAsResponse;
import tests.api.BaseTest;
import utils.RandomModelGenerator;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static assertions.AccountAssert.assertAccount;
import static assertions.AccountAssert.assertTransactionAccount;
import static assertions.CommonAssert.assertHasSize;
import static assertions.ConstantsAsserts.CHECK_COUNT;
import static dto.account.TypeTransaction.DEPOSIT;
import static specs.RequestSpecs.userSpec;
import static specs.ResponseSpecs.badRequestSpec;
import static specs.ResponseSpecs.forbiddenSpec;
import static steps.AccountsSteps.createAccount;
import static steps.AccountsSteps.depositAccount;
import static steps.AdminSteps.createUser;
import static steps.AdminSteps.deleteUsersById;

public class DepositAccountTest extends BaseTest {

    private CreateUserResponse createFirstUserResponse;
    private CreateUserResponse createSecondUserResponse;

    @AfterEach
    void afterEach(TestInfo testInfo) {
        String methodName = testInfo.getTestMethod()
                .orElseThrow()
                .getName();

        if (methodName.equals("negativeDepositToAnotherAccountTest")) {
            deleteUsersById(createFirstUserResponse.getId());
            deleteUsersById(createSecondUserResponse.getId());
        } else {
            deleteUsersById(createFirstUserResponse.getId());
        }
    }

    @ParameterizedTest
    @MethodSource("testData.DepositTestData#methodSourceForPositiveAmountDeposit")
    public void depositAccountTest(float deposit) {
        CreateUserRequest createUserRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        createFirstUserResponse = createUser(createUserRequest);
        AccountModel account = createAccount();

        depositAccount(account.getId(), deposit);

        AccountModel accountAfterDeposits = depositAccount(account.getId(), deposit);
        assertAccount(accountAfterDeposits,
                new ExpectedAccount(account.getId(), account.getAccountNumber()));
        LocalDateTime expectedDate = LocalDateTime.now(ZoneOffset.UTC);

        assertTransactionAccount(accountAfterDeposits.getTransactions().getLast(),
                new ExpectedTransaction(deposit, DEPOSIT, expectedDate, account.getId()));

        assertHasSize(CHECK_COUNT.formatted("Transactions"), accountAfterDeposits.getTransactions(), 2);
    }

    @ParameterizedTest
    @MethodSource("testData.DepositTestData#methodSourceForNegativeAmountDeposit")
    public void negativeAmountDepositAccountTest(float deposit, String errorMessage) {
        CreateUserRequest createUserRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        createFirstUserResponse = createUser(createUserRequest);
        AccountModel account = createAccount();

        DepositRequest depositRequest = DepositRequest.builder()
                .id(account.getId())
                .balance(deposit)
                .build();
        new CrudRequesterAsResponse(Endpoints.DEPOSIT, userSpec(), badRequestSpec(errorMessage))
                .post(depositRequest);
    }

    @Test
    public void negativeDepositToNotExistAccountTest() {
        CreateUserRequest createUserRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        createFirstUserResponse = createUser(createUserRequest);

        DepositRequest depositRequest = DepositRequest.builder()
                .id(9999999999L)
                .balance(1F)
                .build();
        new CrudRequesterAsResponse(Endpoints.DEPOSIT, userSpec(), forbiddenSpec("Unauthorized access to account"))
                .post(depositRequest);
    }

    @Test
    public void negativeDepositToAnotherAccountTest() {
        CreateUserRequest createUserFirstRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        createFirstUserResponse = createUser(createUserFirstRequest);
        AccountModel accountFirstUser = createAccount();
        long idFirstAccount = accountFirstUser.getId();

        CreateUserRequest createUserSecondRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        createSecondUserResponse = createUser(createUserSecondRequest);
        createAccount();

        DepositRequest depositRequest = DepositRequest.builder()
                .id(idFirstAccount)
                .balance(1F)
                .build();
        new CrudRequesterAsResponse(Endpoints.DEPOSIT, userSpec(), forbiddenSpec("Unauthorized access to account"))
                .post(depositRequest);
    }
}
