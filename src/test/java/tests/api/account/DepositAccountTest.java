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
import static api.assertions.ConstantsAsserts.*;
import static api.dto.account.TypeTransaction.DEPOSIT;
import static api.specs.RequestSpecs.userSpec;
import static api.specs.ResponseSpecs.badRequestSpec;
import static api.specs.ResponseSpecs.forbiddenSpec;
import static api.steps.AccountsSteps.createAccount;
import static api.steps.AccountsSteps.depositAccount;
import static api.steps.AuthSteps.login;
import static api.steps.CustomerSteps.getAllAccounts;
import static common.CommonAssert.assertHasSize;
import static common.CommonAssert.assertIsEqualTo;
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
        long idAccount = account.getId();

        DepositRequest depositRequest = DepositRequest.builder()
                .id(account.getId())
                .balance(deposit)
                .build();
        new CrudRequesterAsResponse(Endpoints.DEPOSIT, userSpec(user), badRequestSpec(errorMessage))
                .post(depositRequest);

        account = getAllAccounts(user).stream()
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
        new CrudRequesterAsResponse(Endpoints.DEPOSIT, userSpec(user), forbiddenSpec(UNAUTHORIZED_ACCESS.getMessage()))
                .post(depositRequest);

        assertHasSize(CHECK_FIELD.formatted(ACCOUNTS), getAllAccounts(user), 0);
    }

    @Test
    @UserSession(countUsers = 2)
    public void negativeDepositToAnotherAccountTest() {
        CreateUserRequest userFirst = UserContext.getUser(1);
        AccountModel accountFirstUser = createAccount(userFirst);
        long idFirstAccount = accountFirstUser.getId();

        CreateUserRequest userSecond = UserContext.getUser(2);
        AccountModel accountSecondUser = createAccount(userSecond);
        long idSecondAccount = accountSecondUser.getId();

        DepositRequest depositRequest = DepositRequest.builder()
                .id(idFirstAccount)
                .balance(1F)
                .build();
        new CrudRequesterAsResponse(Endpoints.DEPOSIT, userSpec(userSecond), forbiddenSpec(UNAUTHORIZED_ACCESS.getMessage()))
                .post(depositRequest);

        accountSecondUser = getAllAccounts(userSecond).stream()
                .filter(accountModel -> accountModel.getId() == idSecondAccount).findFirst().orElseThrow();
        assertIsEqualTo(accountSecondUser.getBalance(), CHECK_FIELD.formatted(BALANCE), 0f);

        login(userFirst);
        accountFirstUser = getAllAccounts(userFirst).stream()
                .filter(accountModel -> accountModel.getId() == idFirstAccount).findFirst().orElseThrow();
        assertIsEqualTo(accountFirstUser.getBalance(), CHECK_FIELD.formatted(BALANCE), 0f);
    }
}
