package tests.ui.account;

import api.dto.account.AccountModel;
import common.annotations.UserSession;
import common.storage.UserContext;
import org.junit.jupiter.api.Test;
import tests.ui.BaseUITest;
import ui.pages.UserDashboard;

import java.util.List;

import static api.assertions.ConstantsAsserts.CHECK_COUNT;
import static api.assertions.ConstantsAsserts.CHECK_FIELD;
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
        assertHasSize(CHECK_COUNT.formatted("Accounts"), accounts, 1);
        AccountModel account = accounts.getFirst();
        assertIsEqualTo(account.getBalance(), CHECK_FIELD.formatted("balance"), 0f);

        new UserDashboard()
                .checkAlertMessageAndAccept(NEW_ACCOUNT_CREATED.getMessage().formatted(account.getAccountNumber()));
    }
}
