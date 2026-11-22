package tests.api.admin;

import api.dto.account.AccountModel;
import api.dto.account.customer.ProfileModel;
import api.dto.account.expected.ExpectedTransaction;
import api.dto.admin.CreateUserRequest;
import api.dto.admin.CreateUserResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import tests.api.BaseTest;
import api.utils.RandomModelGenerator;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static assertions.AccountAssert.assertTransactionAccount;
import static assertions.CommonAssert.assertHasSize;
import static assertions.ConstantsAsserts.*;
import static assertions.ModelsAssert.assertThatModels;
import static dto.account.TypeTransaction.DEPOSIT;
import static steps.AccountsSteps.createAccount;
import static steps.AccountsSteps.depositAccount;
import static steps.AdminSteps.*;
import static api.assertions.AccountAssert.assertTransactionAccount;
import static common.CommonAssert.assertHasSize;
import static api.assertions.ConstantsAsserts.CHECK_COUNT;
import static api.assertions.ModelsAssert.assertThatModels;
import static api.dto.account.TypeTransaction.DEPOSIT;
import static api.steps.AccountsSteps.createAccount;
import static api.steps.AccountsSteps.depositAccount;
import static api.steps.AdminSteps.*;

public class GetUsersTest extends BaseTest {

    private CreateUserResponse createUserFirstResponse;
    private CreateUserResponse createUserSecondResponse;
    private CreateUserResponse createUserThirdResponse;

    @AfterEach
    void afterEach() {
        deleteUsersById(createUserFirstResponse.getId());
        deleteUsersById(createUserSecondResponse.getId());
        deleteUsersById(createUserThirdResponse.getId());
    }
    @Test
    public void getAllUsersTest() {
        float deposit = 100f;
        LocalDateTime expectedDate = LocalDateTime.now(ZoneOffset.UTC);

        CreateUserRequest createFirstUserRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        createUserFirstResponse = createUser(createFirstUserRequest);

        CreateUserRequest createSecondUserRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        createUserSecondResponse = createUser(createSecondUserRequest);
        AccountModel accountSecondUser = createAccount(createSecondUserRequest);

        CreateUserRequest createThirdUserRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        createUserThirdResponse = createUser(createThirdUserRequest);
        AccountModel accountThirdUser = createAccount(createThirdUserRequest);
        accountThirdUser = depositAccount(createThirdUserRequest, accountThirdUser.getId(), deposit);

        List<ProfileModel> profiles = getAllUsers();

        ProfileModel profileFirstUser = profiles.stream()
                .filter(profileModel -> profileModel.getId() == createUserFirstResponse.getId())
                .findFirst().orElseThrow();
        assertThatModels(profileFirstUser, createUserFirstResponse).isEqual();
        assertHasSize(CHECK_FIELD.formatted(ACCOUNTS), profileFirstUser.getAccounts(), 0);

        ProfileModel profileSecondUser = profiles.stream()
                .filter(profileModel -> profileModel.getId() == createUserSecondResponse.getId())
                .findFirst().orElseThrow();
        assertThatModels(profileSecondUser, createUserSecondResponse).isEqual();
        assertHasSize(CHECK_FIELD.formatted(ACCOUNTS), profileSecondUser.getAccounts(), 1);
        assertThatModels(accountSecondUser, profileSecondUser.getAccounts().getFirst()).isEqual();

        ProfileModel profileThirdUser = profiles.stream()
                .filter(profileModel -> profileModel.getId() == createUserThirdResponse.getId())
                .findFirst().orElseThrow();
        assertThatModels(profileThirdUser, createUserThirdResponse).isEqual();
        assertHasSize(CHECK_FIELD.formatted(ACCOUNTS), profileThirdUser.getAccounts(), 1);
        assertThatModels(accountThirdUser, profileThirdUser.getAccounts().getFirst()).isEqual();
        accountThirdUser = profileThirdUser.getAccounts().getFirst();
        assertHasSize(CHECK_COUNT.formatted(TRANSACTIONS), accountThirdUser.getTransactions(), 1);
        assertTransactionAccount(accountThirdUser.getTransactions().getFirst(),
                new ExpectedTransaction(deposit, DEPOSIT, expectedDate, accountThirdUser.getId()));
    }
}
