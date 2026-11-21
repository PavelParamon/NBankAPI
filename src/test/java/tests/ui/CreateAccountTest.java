package tests.ui;

import api.dto.account.AccountModel;
import api.dto.admin.CreateUserRequest;
import api.utils.RandomModelGenerator;
import org.junit.jupiter.api.Test;
import ui.pages.UserDashboard;

import java.util.List;

import static api.steps.AdminSteps.createUser;
import static api.steps.AuthSteps.login;
import static api.steps.CustomerSteps.getAllAccounts;
import static common.CommonAssert.assertHasSize;
import static common.CommonAssert.assertIsEqualTo;
import static ui.pages.AlertMessage.NEW_ACCOUNT_CREATED;

public class CreateAccountTest extends BaseUITest {

    @Test
    public void userCanCreateAccountTest() {
        CreateUserRequest createUserRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        createUser(createUserRequest);
        auth(createUserRequest);

        new UserDashboard().open().createNewAccount();

        login(createUserRequest);
        List<AccountModel> accounts = getAllAccounts();
        assertHasSize("", accounts, 1);
        AccountModel account = accounts.getFirst();
        assertIsEqualTo(account.getBalance(), "", 0f);

        new UserDashboard().checkAlertMessageAndAccept(NEW_ACCOUNT_CREATED.getMessage().formatted(account.getAccountNumber()));
    }
}
