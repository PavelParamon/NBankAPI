package tests.api.customer;

import api.dto.account.AccountModel;
import api.dto.account.TransactionModel;
import api.dto.account.customer.ProfileModel;
import api.dto.account.customer.ProfileUpdateRequest;
import api.dto.account.customer.ProfileUpdateResponse;
import api.dto.account.expected.ExpectedTransaction;
import api.dto.admin.CreateUserRequest;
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

import static api.assertions.AccountAssert.assertTransactionAccount;
import static api.assertions.ConstantsAsserts.*;
import static api.assertions.ModelsAssert.assertThatModels;
import static api.dto.account.TypeTransaction.DEPOSIT;
import static api.requests.endpoints.Endpoints.UPD_PROFILE;
import static api.specs.RequestSpecs.userSpec;
import static api.specs.ResponseSpecs.badRequestSpec;
import static api.steps.AccountsSteps.createAccount;
import static api.steps.AccountsSteps.depositAccount;
import static api.steps.CustomerSteps.getProfile;
import static api.steps.CustomerSteps.updateProfile;
import static common.CommonAssert.*;
import static assertions.AccountAssert.assertTransactionAccount;
import static assertions.CommonAssert.*;
import static assertions.ConstantsAsserts.*;
import static assertions.ModelsAssert.assertThatModels;
import static dto.account.TypeTransaction.DEPOSIT;
import static requests.endpoints.Endpoints.UPD_PROFILE;
import static specs.RequestSpecs.userSpec;
import static specs.ResponseSpecs.badRequestSpec;
import static steps.AccountsSteps.createAccount;
import static steps.AccountsSteps.depositAccount;
import static steps.AdminSteps.createUser;
import static steps.AdminSteps.deleteUsersById;
import static steps.CustomerSteps.getProfile;
import static steps.CustomerSteps.updateProfile;
import static utils.ErrorConstants.PROFILE_UPD_SUCCESSFULLY;

public class ProfileTest extends BaseTest {


    @Test
    @UserSession
    public void checkEmptyProfileTest() {
        CreateUserRequest createUserRequest = UserContext.getUser(1);

        ProfileModel profile = getProfile(createUserRequest);
        assertThatModels(profile, createUserRequest).isEqual();
        assertIsNull(CHECK_NOT_EXIST.formatted("name"), profile.getName());
        assertHasSize(CHECK_COUNT.formatted("Accounts"), profile.getAccounts(), 0);
        assertThatModels(profile, createUserResponse).isEqual();
        assertIsNull(CHECK_NOT_EXIST.formatted(NAME), profile.getName());
        assertHasSize(CHECK_FIELD.formatted(ACCOUNTS), profile.getAccounts(), 0);
    }

    @Test
    @UserSession
    public void checkProfileWithEmptyAccountTest() {
        CreateUserRequest createUserRequest = UserContext.getUser(1);
        createAccount(createUserRequest);

        ProfileModel profile = getProfile(createUserRequest);
        assertThatModels(profile, createUserRequest).isEqual();
        assertIsNull(CHECK_NOT_EXIST.formatted("name"), profile.getName());
        assertHasSize(CHECK_COUNT.formatted("Accounts"), profile.getAccounts(), 1);
        assertHasSize(CHECK_COUNT.formatted("Transactions"), profile.getAccounts().getFirst().getTransactions(), 0);
        assertThatModels(profile, createUserResponse).isEqual();
        assertIsNull(CHECK_NOT_EXIST.formatted(NAME), profile.getName());
        assertHasSize(CHECK_FIELD.formatted(ACCOUNTS), profile.getAccounts(), 1);
        assertHasSize(CHECK_FIELD.formatted(TRANSACTIONS), profile.getAccounts().getFirst().getTransactions(), 0);
    }

    @Test
    @UserSession
    public void checkProfileWithTransactionTest() {
        CreateUserRequest createUserRequest = UserContext.getUser(1);
        AccountModel account = createAccount(createUserRequest);
        long idAccount = account.getId();
        float deposit = 100f;
        depositAccount(createUserRequest, idAccount, deposit);

        ProfileModel profile = getProfile(createUserRequest);
        assertThatModels(profile, createUserResponse).isEqual();
        assertIsNull(CHECK_NOT_EXIST.formatted(NAME), profile.getName());
        assertHasSize(CHECK_FIELD.formatted(ACCOUNTS), profile.getAccounts(), 1);
        assertThatModels(profile, createUserRequest).isEqual();
        assertIsNull(CHECK_NOT_EXIST.formatted("name"), profile.getName());
        assertHasSize(CHECK_COUNT.formatted("Accounts"), profile.getAccounts(), 1);
        List<TransactionModel> transactionList = profile.getAccounts().getFirst().getTransactions();
        assertHasSize(CHECK_FIELD.formatted(TRANSACTIONS), transactionList, 1);
        TransactionModel transaction = transactionList.getFirst();

        assertTransactionAccount(transaction,
                new ExpectedTransaction(deposit, DEPOSIT, LocalDateTime.now(ZoneOffset.UTC), idAccount));
    }

    @Test
    @UserSession
    public void changeNameCustomerTest() {
        String newName = "FirstName SecondName";
        CreateUserRequest createUserRequest = UserContext.getUser(1);

        ProfileModel profile = getProfile(createUserRequest);
        assertThatModels(profile, createUserRequest).isEqual();
        assertIsNull(CHECK_NOT_EXIST.formatted("name"), profile.getName());
        assertThatModels(profile, createUserResponse).isEqual();
        assertIsNull(CHECK_NOT_EXIST.formatted(NAME), profile.getName());

        ProfileUpdateResponse profileUpdateResponse = updateProfile(createUserRequest, newName);
        profile = getProfile(createUserRequest);
        assertIsEqualTo(profileUpdateResponse.getMessage(), CHECK_FIELD.formatted("Message"), "Profile updated successfully");
        ProfileUpdateResponse profileUpdateResponse = updateProfile(profileUpdateRequest);
        profile = getProfile();
        assertIsEqualTo(profileUpdateResponse.getMessage(), CHECK_FIELD.formatted(MESSAGE), PROFILE_UPD_SUCCESSFULLY.getMessage());
        assertThatModels(profile, profileUpdateResponse.getCustomer()).isEqual();
        assertIsEqualTo(profile.getName(), CHECK_NOT_EXIST.formatted(NAME), newName);
    }

    @ParameterizedTest
    @MethodSource("api.testData.CustomerTestData#methodSourceForNegativeSetNameCustomer")
    @UserSession
    public void negativeSetNameCustomerTest(String newName, String error) {
        CreateUserRequest createUserRequest = UserContext.getUser(1);

        ProfileUpdateRequest profileUpdateRequest = ProfileUpdateRequest.builder()
                .name(newName)
                .build();
        new CrudRequesterAsResponse(UPD_PROFILE, userSpec(createUserRequest), badRequestSpec(error))
                .update(profileUpdateRequest);

        ProfileModel profile = getProfile();
        assertIsNull(CHECK_NOT_EXIST.formatted(NAME), profile.getName());
    }

}
