package tests.ui;

import api.dto.account.AccountModel;
import common.annotations.UserSession;
import common.storage.UserContext;
import org.junit.jupiter.api.Test;
import ui.pages.UserDashboard;

import java.util.List;

import static api.steps.CustomerSteps.getAllAccounts;
import static common.CommonAssert.assertHasSize;
import static common.CommonAssert.assertIsEqualTo;
import static ui.pages.AlertMessage.NEW_ACCOUNT_CREATED;

public class CreateAccountTest extends BaseUITest {

    @Test
    @UserSession
    public void userCanCreateAccountTest() {
        new UserDashboard().open().createNewAccount();

        List<AccountModel> accounts = getAllAccounts(UserContext.getUser(1));
        assertHasSize("", accounts, 1);
        AccountModel account = accounts.getFirst();
        assertIsEqualTo(account.getBalance(), "", 0f);

        new UserDashboard().checkAlertMessageAndAccept(NEW_ACCOUNT_CREATED.getMessage().formatted(account.getAccountNumber()));
    }
}
