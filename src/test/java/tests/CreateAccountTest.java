package tests;

import assertions.ModelsAssert;
import dto.models.AccountModel;
import dto.request.CreateUserRequest;
import org.junit.jupiter.api.Test;
import utils.RandomModelGenerator;

import java.util.List;

import static assertions.AccountAssert.assertCreatedAccount;
import static steps.AccountsSteps.createAccount;
import static steps.AdminSteps.createUser;
import static steps.CustomerSteps.getAllAccounts;


public class CreateAccountTest extends BaseTest {

    @Test
    public void createAccountTest() {
        CreateUserRequest createUserRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        createUser(createUserRequest);

        AccountModel createAccountResponse = createAccount(createUserRequest);
        assertCreatedAccount(createAccountResponse);

        List<AccountModel> accounts = getAllAccounts(createUserRequest);
        ModelsAssert.assertThatModels(accounts.getFirst(), createAccountResponse).compare();
    }
}
