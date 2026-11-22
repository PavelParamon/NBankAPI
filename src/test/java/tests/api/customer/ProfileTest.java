package tests.api.customer;

import api.dto.account.AccountModel;
import api.dto.account.TransactionModel;
import api.dto.account.customer.ProfileModel;
import api.dto.account.customer.ProfileUpdateRequest;
import api.dto.account.customer.ProfileUpdateResponse;
import api.dto.account.expected.ExpectedTransaction;
import api.dto.admin.CreateUserRequest;
import api.dto.admin.CreateUserResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import api.requests.requesters.CrudRequesterAsResponse;
import tests.api.BaseTest;
import api.utils.RandomModelGenerator;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static api.assertions.AccountAssert.assertTransactionAccount;
import static common.CommonAssert.*;
import static api.assertions.ConstantsAsserts.*;
import static api.assertions.ModelsAssert.assertThatModels;
import static api.dto.account.TypeTransaction.DEPOSIT;
import static api.requests.endpoints.Endpoints.UPD_PROFILE;
import static api.specs.RequestSpecs.userSpec;
import static api.specs.ResponseSpecs.badRequestSpec;
import static api.steps.AccountsSteps.createAccount;
import static api.steps.AccountsSteps.depositAccount;
import static api.steps.AdminSteps.createUser;
import static api.steps.AdminSteps.deleteUsersById;
import static api.steps.CustomerSteps.getProfile;
import static api.steps.CustomerSteps.updateProfile;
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

    private CreateUserResponse createUserResponse;

    @AfterEach
    void afterEach() {
        deleteUsersById(createUserResponse.getId());
    }

    @Test
    public void checkEmptyProfileTest() {
        CreateUserRequest createUserRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        createUserResponse = createUser(createUserRequest);

        ProfileModel profile = getProfile(createUserRequest);
        assertThatModels(profile, createUserResponse).isEqual();
        assertIsNull(CHECK_NOT_EXIST.formatted(NAME), profile.getName());
        assertHasSize(CHECK_FIELD.formatted(ACCOUNTS), profile.getAccounts(), 0);
    }

    @Test
    public void checkProfileWithEmptyAccountTest() {
        CreateUserRequest createUserRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        createUserResponse = createUser(createUserRequest);
        createAccount(createUserRequest);

        ProfileModel profile = getProfile(createUserRequest);
        assertThatModels(profile, createUserResponse).isEqual();
        assertIsNull(CHECK_NOT_EXIST.formatted(NAME), profile.getName());
        assertHasSize(CHECK_FIELD.formatted(ACCOUNTS), profile.getAccounts(), 1);
        assertHasSize(CHECK_FIELD.formatted(TRANSACTIONS), profile.getAccounts().getFirst().getTransactions(), 0);
    }

    @Test
    public void checkProfileWithTransactionTest() {
        CreateUserRequest createUserRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        createUserResponse = createUser(createUserRequest);
        AccountModel account = createAccount(createUserRequest);
        long idAccount = account.getId();
        float deposit = 100f;
        depositAccount(createUserRequest, idAccount, deposit);

        ProfileModel profile = getProfile(createUserRequest);
        assertThatModels(profile, createUserResponse).isEqual();
        assertIsNull(CHECK_NOT_EXIST.formatted(NAME), profile.getName());
        assertHasSize(CHECK_FIELD.formatted(ACCOUNTS), profile.getAccounts(), 1);
        List<TransactionModel> transactionList = profile.getAccounts().getFirst().getTransactions();
        assertHasSize(CHECK_FIELD.formatted(TRANSACTIONS), transactionList, 1);
        TransactionModel transaction = transactionList.getFirst();

        assertTransactionAccount(transaction,
                new ExpectedTransaction(deposit, DEPOSIT, LocalDateTime.now(ZoneOffset.UTC), idAccount));
    }

    @Test
    public void changeNameCustomerTest() {
        String newName = "FirstName SecondName";
        CreateUserRequest createUserRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        createUserResponse = createUser(createUserRequest);

        ProfileModel profile = getProfile(createUserRequest);
        assertThatModels(profile, createUserResponse).isEqual();
        assertIsNull(CHECK_NOT_EXIST.formatted(NAME), profile.getName());

        ProfileUpdateRequest profileUpdateRequest = ProfileUpdateRequest.builder()
                .name(newName)
                .build();
        ProfileUpdateResponse profileUpdateResponse = updateProfile(createUserRequest, profileUpdateRequest);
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
    public void negativeSetNameCustomerTest(String newName, String error) {
        CreateUserRequest createUserRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        createUserResponse = createUser(createUserRequest);

        ProfileUpdateRequest profileUpdateRequest = ProfileUpdateRequest.builder()
                .name(newName)
                .build();
        new CrudRequesterAsResponse(UPD_PROFILE, userSpec(createUserRequest), badRequestSpec(error))
                .update(profileUpdateRequest);

        ProfileModel profile = getProfile();
        assertIsNull(CHECK_NOT_EXIST.formatted(NAME), profile.getName());
    }

}
