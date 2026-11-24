package tests.api.admin;

import api.dto.account.AccountModel;
import api.dto.account.customer.ProfileModel;
import api.dto.account.expected.ExpectedTransaction;
import api.dto.admin.CreateUserRequest;
import common.annotations.UserSession;
import common.storage.UserContext;
import org.junit.jupiter.api.Test;
import tests.api.BaseTest;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Objects;

import static assertions.AccountAssert.assertTransactionAccount;
import static assertions.CommonAssert.assertHasSize;
import static assertions.ConstantsAsserts.*;
import static assertions.ModelsAssert.assertThatModels;
import static dto.account.TypeTransaction.DEPOSIT;
import static steps.AccountsSteps.createAccount;
import static steps.AccountsSteps.depositAccount;
import static steps.AdminSteps.*;
import static api.assertions.AccountAssert.assertTransactionAccount;
import static api.assertions.ConstantsAsserts.CHECK_COUNT;
import static api.assertions.ModelsAssert.assertThatModels;
import static api.dto.account.TypeTransaction.DEPOSIT;
import static api.steps.AccountsSteps.createAccount;
import static api.steps.AccountsSteps.depositAccount;
import static api.steps.AdminSteps.getAllUsers;
import static common.CommonAssert.assertHasSize;

public class GetUsersTest extends BaseTest {
    @UserSession(countUsers = 3)
    @Test
    public void getAllUsersTest() {
        float deposit = 100f;
        LocalDateTime expectedDate = LocalDateTime.now(ZoneOffset.UTC);

        CreateUserRequest createFirstUserRequest = UserContext.getUser(1);

        CreateUserRequest createSecondUserRequest = UserContext.getUser(2);
        AccountModel accountSecondUser = createAccount(createSecondUserRequest);

        CreateUserRequest createThirdUserRequest = UserContext.getUser(3);
        AccountModel accountThirdUser = createAccount(createThirdUserRequest);
        accountThirdUser = depositAccount(createThirdUserRequest, accountThirdUser.getId(), deposit);

        List<ProfileModel> profiles = getAllUsers();

        ProfileModel profileFirstUser = profiles.stream()
                .filter(profileModel -> Objects.equals(profileModel.getUsername(), createFirstUserRequest.getUsername()))
                .findFirst().orElseThrow();
        assertThatModels(profileFirstUser, createFirstUserRequest).isEqual();
        assertHasSize(CHECK_COUNT.formatted("Accounts"), profileFirstUser.getAccounts(), 0);
        assertThatModels(profileFirstUser, createUserFirstResponse).isEqual();
        assertHasSize(CHECK_FIELD.formatted(ACCOUNTS), profileFirstUser.getAccounts(), 0);

        ProfileModel profileSecondUser = profiles.stream()
                .filter(profileModel -> Objects.equals(profileModel.getUsername(), createSecondUserRequest.getUsername()))
                .findFirst().orElseThrow();
        assertThatModels(profileSecondUser, createSecondUserRequest).isEqual();
        assertHasSize(CHECK_COUNT.formatted("Accounts"), profileSecondUser.getAccounts(), 1);
        assertThatModels(profileSecondUser, createUserSecondResponse).isEqual();
        assertHasSize(CHECK_FIELD.formatted(ACCOUNTS), profileSecondUser.getAccounts(), 1);
        assertThatModels(accountSecondUser, profileSecondUser.getAccounts().getFirst()).isEqual();

        ProfileModel profileThirdUser = profiles.stream()
                .filter(profileModel -> Objects.equals(profileModel.getUsername(), createThirdUserRequest.getUsername()))
                .findFirst().orElseThrow();
        assertThatModels(profileThirdUser, createThirdUserRequest).isEqual();
        assertHasSize(CHECK_COUNT.formatted("Accounts"), profileThirdUser.getAccounts(), 1);
        assertThatModels(profileThirdUser, createUserThirdResponse).isEqual();
        assertHasSize(CHECK_FIELD.formatted(ACCOUNTS), profileThirdUser.getAccounts(), 1);
        assertThatModels(accountThirdUser, profileThirdUser.getAccounts().getFirst()).isEqual();
        accountThirdUser = profileThirdUser.getAccounts().getFirst();
        assertHasSize(CHECK_COUNT.formatted(TRANSACTIONS), accountThirdUser.getTransactions(), 1);
        assertTransactionAccount(accountThirdUser.getTransactions().getFirst(),
                new ExpectedTransaction(deposit, DEPOSIT, expectedDate, accountThirdUser.getId()));
    }
}
