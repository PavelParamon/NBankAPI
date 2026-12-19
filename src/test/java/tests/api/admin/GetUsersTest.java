package tests.api.admin;

import api.dto.account.AccountModel;
import api.dto.account.customer.ProfileModel;
import api.dto.account.expected.ExpectedTransaction;
import api.dto.admin.CreateUserResponse;
import common.annotations.UserSession;
import common.storage.UserContext;
import org.junit.jupiter.api.Test;
import tests.api.BaseTest;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Objects;

import static api.assertions.AccountAssert.assertTransactionAccount;
import static api.assertions.ConstantsAsserts.ACCOUNTS;
import static api.assertions.ConstantsAsserts.BALANCE;
import static api.assertions.ConstantsAsserts.CHECK_COUNT;
import static api.assertions.ConstantsAsserts.CHECK_FIELD;
import static api.assertions.ConstantsAsserts.TRANSACTIONS;
import static api.assertions.ModelsAssert.assertThatModels;
import static api.dto.account.TypeTransaction.DEPOSIT;
import static api.steps.api.AccountsSteps.createAccount;
import static api.steps.api.AccountsSteps.depositAccount;
import static api.steps.api.AdminSteps.getAllUsers;
import static common.CommonAssert.assertHasSize;
import static common.CommonAssert.assertIsEqualTo;

public class GetUsersTest extends BaseTest {
    @UserSession(countUsers = 3)
    @Test
    public void getAllUsersTest() {
        float deposit = 100f;
        LocalDateTime expectedDate = LocalDateTime.now(ZoneOffset.UTC);

        CreateUserResponse userFirst = UserContext.getUser(1);

        CreateUserResponse userSecond = UserContext.getUser(2);
        AccountModel accountSecondUser = createAccount(userSecond);

        CreateUserResponse userThird = UserContext.getUser(3);
        AccountModel accountThirdUser = createAccount(userThird);
        accountThirdUser = depositAccount(userThird, accountThirdUser, deposit);

        List<ProfileModel> profiles = getAllUsers();

        ProfileModel profileFirstUser = profiles.stream()
                                                .filter(profileModel ->
                                                            Objects.equals(profileModel.getUsername(),
                                                                           userFirst.getUsername()))
                                                .findFirst().orElseThrow();
        assertThatModels(profileFirstUser, userFirst).isEqual();
        assertHasSize(CHECK_FIELD.formatted(ACCOUNTS), profileFirstUser.getAccounts(), 0);

        ProfileModel profileSecondUser = profiles.stream()
                                                 .filter(profileModel ->
                                                             Objects.equals(profileModel.getUsername(),
                                                                            userSecond.getUsername()))
                                                 .findFirst().orElseThrow();
        assertThatModels(profileSecondUser, userSecond).isEqual();
        assertHasSize(CHECK_COUNT.formatted(ACCOUNTS), profileSecondUser.getAccounts(), 1);
        assertThatModels(accountSecondUser, profileSecondUser.getAccounts().getFirst()).isEqual();

        ProfileModel profileThirdUser = profiles.stream()
                                                .filter(profileModel ->
                                                            Objects.equals(profileModel.getUsername(),
                                                                           userThird.getUsername()))
                                                .findFirst().orElseThrow();
        assertThatModels(profileThirdUser, userThird).isEqual();
        assertHasSize(CHECK_FIELD.formatted(ACCOUNTS), profileThirdUser.getAccounts(), 1);
        assertThatModels(accountThirdUser, profileThirdUser.getAccounts().getFirst()).isEqual();
        assertIsEqualTo(accountThirdUser.getTransactions().getFirst().getId(),
                        CHECK_FIELD.formatted(BALANCE),
                        profileThirdUser.getAccounts().getFirst().getTransactions().getFirst().getId());
        accountThirdUser = profileThirdUser.getAccounts().getFirst();
        assertHasSize(CHECK_COUNT.formatted(TRANSACTIONS), accountThirdUser.getTransactions(), 1);
        assertTransactionAccount(accountThirdUser.getTransactions().getFirst(),
                                 new ExpectedTransaction(deposit, DEPOSIT, expectedDate, accountThirdUser.getId()));
    }
}
