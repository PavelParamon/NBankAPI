package tests.api.account;

import api.dto.account.AccountModel;
import api.dto.account.DepositRequest;
import api.dto.account.expected.ExpectedAccount;
import api.dto.account.expected.ExpectedTransaction;
import api.dto.admin.CreateUserRequest;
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

import static api.assertions.AccountAssert.assertAccount;
import static api.assertions.AccountAssert.assertTransactionAccount;
import static api.assertions.ConstantsAsserts.CHECK_COUNT;
import static api.dto.account.TypeTransaction.DEPOSIT;
import static api.specs.RequestSpecs.userSpec;
import static api.specs.ResponseSpecs.badRequestSpec;
import static api.specs.ResponseSpecs.forbiddenSpec;
import static api.steps.AccountsSteps.createAccount;
import static api.steps.AccountsSteps.depositAccount;
import static common.CommonAssert.assertHasSize;
import static api.steps.AdminSteps.createUser;
import static api.steps.AdminSteps.deleteUsersById;
import static assertions.AccountAssert.assertAccount;
import static assertions.AccountAssert.assertTransactionAccount;
import static assertions.CommonAssert.assertHasSize;
import static assertions.CommonAssert.assertIsEqualTo;
import static assertions.ConstantsAsserts.*;
import static dto.account.TypeTransaction.DEPOSIT;
import static specs.RequestSpecs.userSpec;
import static specs.ResponseSpecs.badRequestSpec;
import static specs.ResponseSpecs.forbiddenSpec;
import static steps.AccountsSteps.createAccount;
import static steps.AccountsSteps.depositAccount;
import static steps.AdminSteps.createUser;
import static steps.AdminSteps.deleteUsersById;
import static steps.AuthSteps.login;
import static steps.CustomerSteps.getAllAccounts;
import static utils.ErrorConstants.UNAUTHORIZED_ACCESS;

public class DepositAccountTest extends BaseTest {

    @ParameterizedTest
    @MethodSource("api.testData.DepositTestData#methodSourceForPositiveAmountDeposit")
    @UserSession
    public void depositAccountTest(float deposit) {
        CreateUserRequest user = UserContext.getUser(1);
        AccountModel account = createAccount(user);

        depositAccount(user, account.getId(), deposit);

        AccountModel accountAfterDeposits = depositAccount(user, account.getId(), deposit);
        assertAccount(accountAfterDeposits,
                new ExpectedAccount(account.getId(), account.getAccountNumber()));
        LocalDateTime expectedDate = LocalDateTime.now(ZoneOffset.UTC);

        assertTransactionAccount(accountAfterDeposits.getTransactions().getLast(),
                new ExpectedTransaction(deposit, DEPOSIT, expectedDate, account.getId()));

        assertHasSize(CHECK_FIELD.formatted(TRANSACTIONS), accountAfterDeposits.getTransactions(), 2);
    }

    @ParameterizedTest
    @MethodSource("api.testData.DepositTestData#methodSourceForNegativeAmountDeposit")
    @UserSession
    public void negativeAmountDepositAccountTest(float deposit, String errorMessage) {
        CreateUserRequest user = UserContext.getUser(1);
        AccountModel account = createAccount(user);
        CreateUserRequest createUserRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        createFirstUserResponse = createUser(createUserRequest);
        AccountModel account = createAccount();
        long idAccount = account.getId();
        AccountModel account = createAccount(createUserRequest);

        DepositRequest depositRequest = DepositRequest.builder()
                .id(account.getId())
                .balance(deposit)
                .build();
        new CrudRequesterAsResponse(Endpoints.DEPOSIT, userSpec(user), badRequestSpec(errorMessage))
                .post(depositRequest);

        account = getAllAccounts().stream()
                .filter(accountModel -> accountModel.getId() == idAccount).findFirst().orElseThrow();
        assertIsEqualTo(account.getBalance(), CHECK_FIELD.formatted(BALANCE), 0f);
    }

    @Test
    @UserSession
    public void negativeDepositToNotExistAccountTest() {
        CreateUserRequest user = UserContext.getUser(1);

        DepositRequest depositRequest = DepositRequest.builder()
                .id(9999999999L)
                .balance(1F)
                .build();
        new CrudRequesterAsResponse(Endpoints.DEPOSIT, userSpec(user), forbiddenSpec("Unauthorized access to account"))
        new CrudRequesterAsResponse(Endpoints.DEPOSIT, userSpec(createUserRequest), forbiddenSpec("Unauthorized access to account"))
        new CrudRequesterAsResponse(Endpoints.DEPOSIT, userSpec(), forbiddenSpec(UNAUTHORIZED_ACCESS.getMessage()))
                .post(depositRequest);

        assertHasSize(CHECK_FIELD.formatted(ACCOUNTS), getAllAccounts(), 0);
    }

    @Test
    @UserSession(countUsers = 2)
    public void negativeDepositToAnotherAccountTest() {
        CreateUserRequest userFirst = UserContext.getUser(1);
        AccountModel accountFirstUser = createAccount(userFirst);
        long idFirstAccount = accountFirstUser.getId();

        CreateUserRequest userSecond = UserContext.getUser(2);
        createAccount(userSecond);
        CreateUserRequest createUserSecondRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        createSecondUserResponse = createUser(createUserSecondRequest);
        createAccount(createUserSecondRequest);
        AccountModel accountSecondUser = createAccount();
        long idSecondAccount = accountSecondUser.getId();

        DepositRequest depositRequest = DepositRequest.builder()
                .id(idFirstAccount)
                .balance(1F)
                .build();
        new CrudRequesterAsResponse(Endpoints.DEPOSIT, userSpec(userSecond), forbiddenSpec("Unauthorized access to account"))
        new CrudRequesterAsResponse(Endpoints.DEPOSIT, userSpec(), forbiddenSpec(UNAUTHORIZED_ACCESS.getMessage()))
        new CrudRequesterAsResponse(Endpoints.DEPOSIT, userSpec(createUserSecondRequest), forbiddenSpec("Unauthorized access to account"))
                .post(depositRequest);

        accountSecondUser = getAllAccounts().stream()
                .filter(accountModel -> accountModel.getId() == idSecondAccount).findFirst().orElseThrow();
        assertIsEqualTo(accountSecondUser.getBalance(), CHECK_FIELD.formatted(BALANCE), 0f);

        login(createUserFirstRequest);
        accountFirstUser = getAllAccounts().stream()
                .filter(accountModel -> accountModel.getId() == idFirstAccount).findFirst().orElseThrow();
        assertIsEqualTo(accountFirstUser.getBalance(), CHECK_FIELD.formatted(BALANCE), 0f);
    }
}
