package tests.ui.account;

import api.dto.account.AccountModel;
import api.dto.admin.CreateUserResponse;
import common.annotations.UserSession;
import common.storage.UserContext;
import org.junit.jupiter.api.Test;
import tests.ui.BaseUITest;
import ui.pages.UserDashboard;

import java.util.List;

import static api.assertions.ConstantsAsserts.ACCOUNTS;
import static api.assertions.ConstantsAsserts.BALANCE;
import static api.assertions.ConstantsAsserts.CHECK_COUNT;
import static api.assertions.ConstantsAsserts.CHECK_FIELD;
import static api.steps.api.CustomerSteps.getAllAccounts;
import static api.steps.api.CustomerSteps.waitForAccount;
import static common.CommonAssert.assertHasSize;
import static common.CommonAssert.assertIsEqualTo;
import static ui.pages.AlertMessage.NEW_ACCOUNT_CREATED;

public class CreateAccountTest extends BaseUITest {

    @Test
    @UserSession
    public void userCanCreateAccountTest() {
        CreateUserResponse user = UserContext.getUser(1);
        new UserDashboard().open()
                           .createNewAccount()
                           .checkAlertMessageAndAccept(NEW_ACCOUNT_CREATED.getMessage()
                                                                          .formatted(waitForAccount(user)
                                                                                         .getAccountNumber()));

        List<AccountModel> accounts = getAllAccounts(user);
        assertHasSize(CHECK_COUNT.formatted(ACCOUNTS), accounts, 1);
        AccountModel account = accounts.getFirst();
        assertIsEqualTo(account.getBalance(), CHECK_FIELD.formatted(BALANCE), 0f);
    }
}