package tests.api.customer;

import api.dao.CustomersDao;
import api.dto.account.AccountModel;
import api.dto.account.TransactionModel;
import api.dto.account.customer.ProfileModel;
import api.dto.account.customer.ProfileUpdateRequest;
import api.dto.account.customer.ProfileUpdateResponse;
import api.dto.account.expected.ExpectedTransaction;
import api.dto.admin.CreateUserResponse;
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
import static api.assertions.ConstantsAsserts.ACCOUNTS;
import static api.assertions.ConstantsAsserts.CHECK_FIELD;
import static api.assertions.ConstantsAsserts.CHECK_NOT_EXIST;
import static api.assertions.ConstantsAsserts.MESSAGE;
import static api.assertions.ConstantsAsserts.NAME;
import static api.assertions.ConstantsAsserts.TRANSACTIONS;
import static api.assertions.ModelsAssert.assertThatModels;
import static api.dto.account.TypeTransaction.DEPOSIT;
import static api.requests.endpoints.Endpoints.UPD_PROFILE;
import static api.specs.RequestSpecs.userSpec;
import static api.specs.ResponseSpecs.badRequestSpec;
import static api.steps.api.AccountsSteps.createAccount;
import static api.steps.api.AccountsSteps.depositAccount;
import static api.steps.api.CustomerSteps.getProfile;
import static api.steps.api.CustomerSteps.updateProfile;
import static api.steps.db.CustomersSteps.selectFromCustomersById;
import static api.utils.constants.ErrorConstants.PROFILE_UPD_SUCCESSFULLY;
import static common.CommonAssert.assertHasSize;
import static common.CommonAssert.assertIsEqualTo;
import static common.CommonAssert.assertIsNull;

public class ProfileTest extends BaseTest {


    @Test
    @UserSession
    public void checkEmptyProfileTest() {
        CreateUserResponse user = UserContext.getUser(1);

        ProfileModel profile = getProfile(user);
        assertThatModels(profile, user).isEqual();
        assertIsNull(CHECK_NOT_EXIST.formatted(NAME), profile.getName());
        assertHasSize(CHECK_FIELD.formatted(ACCOUNTS), profile.getAccounts(), 0);

    }

    @Test
    @UserSession
    public void checkProfileWithEmptyAccountTest() {
        CreateUserResponse user = UserContext.getUser(1);
        createAccount(user);

        ProfileModel profile = getProfile(user);
        assertThatModels(profile, user).isEqual();
        assertIsNull(CHECK_NOT_EXIST.formatted(NAME), profile.getName());
        assertHasSize(CHECK_FIELD.formatted(ACCOUNTS), profile.getAccounts(), 1);
        assertHasSize(CHECK_FIELD.formatted(TRANSACTIONS), profile.getAccounts().getFirst().getTransactions(), 0);
    }

    @Test
    @UserSession
    public void checkProfileWithTransactionTest() {
        CreateUserResponse user = UserContext.getUser(1);
        AccountModel account = createAccount(user);
        long idAccount = account.getId();
        float deposit = 100f;
        depositAccount(user, account, deposit);

        ProfileModel profile = getProfile(user);
        assertIsNull(CHECK_NOT_EXIST.formatted(NAME), profile.getName());
        assertHasSize(CHECK_FIELD.formatted(ACCOUNTS), profile.getAccounts(), 1);
        assertThatModels(profile, user).isEqual();
        List<TransactionModel> transactionList = profile.getAccounts().getFirst().getTransactions();
        assertHasSize(CHECK_FIELD.formatted(TRANSACTIONS), transactionList, 1);
        TransactionModel transaction = transactionList.getFirst();

        assertTransactionAccount(transaction,
                                 new ExpectedTransaction(deposit, DEPOSIT,
                                                         LocalDateTime.now(ZoneOffset.UTC), idAccount));
    }

    @Test
    @UserSession
    public void changeNameCustomerTest() {
        String newName = "FirstName SecondName";
        CreateUserResponse user = UserContext.getUser(1);

        ProfileModel profile = getProfile(user);
        assertThatModels(profile, user).isEqual();
        assertIsNull(CHECK_NOT_EXIST.formatted(NAME), profile.getName());

        CustomersDao customersDB = selectFromCustomersById(user.getId());
        assertIsNull(CHECK_NOT_EXIST.formatted(NAME), customersDB.getName());

        ProfileUpdateResponse profileUpdateResponse = updateProfile(user, newName);
        profile = getProfile(user);
        assertIsEqualTo(profileUpdateResponse.getMessage(),
                        CHECK_FIELD.formatted(MESSAGE),
                        PROFILE_UPD_SUCCESSFULLY.getMessage());
        assertThatModels(profile, profileUpdateResponse.getCustomer()).isEqual();
        assertIsEqualTo(profile.getName(), CHECK_FIELD.formatted(NAME), newName);

        customersDB = selectFromCustomersById(user.getId());
        assertIsEqualTo(customersDB.getName(), CHECK_FIELD.formatted(NAME), newName);
    }

    @ParameterizedTest
    @MethodSource("api.testData.CustomerTestData#methodSourceForNegativeSetNameCustomer")
    @UserSession
    public void negativeSetNameCustomerTest(String newName, String error) {
        CreateUserResponse user = UserContext.getUser(1);

        ProfileUpdateRequest profileUpdateRequest = ProfileUpdateRequest.builder()
                                                                        .name(newName)
                                                                        .build();
        new CrudRequesterAsResponse(UPD_PROFILE, userSpec(user), badRequestSpec(error))
            .update(profileUpdateRequest);

        ProfileModel profile = getProfile(user);
        assertIsNull(CHECK_NOT_EXIST.formatted(NAME), profile.getName());

        CustomersDao customersDB = selectFromCustomersById(user.getId());
        assertIsNull(CHECK_NOT_EXIST.formatted(NAME), customersDB.getName());
    }

}
