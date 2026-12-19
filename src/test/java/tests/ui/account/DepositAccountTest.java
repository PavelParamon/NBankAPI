package tests.ui.account;

import api.dto.account.AccountModel;
import api.dto.account.TransactionModel;
import api.dto.admin.CreateUserResponse;
import common.annotations.UserSession;
import common.storage.UserContext;
import org.junit.jupiter.api.Test;
import tests.ui.BaseUITest;
import ui.pages.DepositPage;
import ui.pages.UserDashboard;

import java.util.List;

import static api.assertions.ConstantsAsserts.BALANCE;
import static api.assertions.ConstantsAsserts.CHECK_COUNT;
import static api.assertions.ConstantsAsserts.CHECK_FIELD;
import static api.assertions.ConstantsAsserts.TRANSACTIONS;
import static api.steps.api.AccountsSteps.createAccount;
import static api.steps.api.CustomerSteps.getAllAccounts;
import static common.CommonAssert.assertHasSize;
import static common.CommonAssert.assertIsEqualTo;
import static java.lang.Float.parseFloat;
import static ui.pages.AlertMessage.DEPOSIT_ERROR;
import static ui.pages.AlertMessage.DEPOSIT_SUCCESSFULLY;

public class DepositAccountTest extends BaseUITest {

    @Test
    @UserSession
    public void userCanDepositMoneyToAccountTest() {
        String deposit = "100.5";
        CreateUserResponse user = UserContext.getUser(1);
        AccountModel account = createAccount(user);
        String accountNumber = account.getAccountNumber();

        new UserDashboard().open()
                           .goToDepositMoney()
                           .depositMoney(accountNumber, deposit)
                           .checkAlertMessageAndAccept(DEPOSIT_SUCCESSFULLY.getMessage()
                                                                           .formatted(deposit, accountNumber))
                           .getPage(UserDashboard.class)
                           .verifyWelcomeTextAsDefaultName()
                           .getPage(DepositPage.class).open()
                           .verifyBalanceOnAccount(accountNumber, deposit);

        account = getAllAccounts(user).getFirst();
        assertIsEqualTo(account.getBalance(), CHECK_FIELD.formatted(BALANCE), parseFloat(deposit));
    }

    @Test
    @UserSession
    public void userCanNotDepositMoneyToAccountTest() {
        String deposit = "5001";
        CreateUserResponse user = UserContext.getUser(1);
        AccountModel account = createAccount(user);
        String accountNumber = account.getAccountNumber();

        new UserDashboard().open()
                           .goToDepositMoney()
                           .depositMoney(accountNumber, deposit)
                           .checkAlertMessageAndAccept(DEPOSIT_ERROR.getMessage().formatted(deposit, accountNumber))
                           .verifyBalanceOnAccount(accountNumber, "0");

        account = getAllAccounts(user).getFirst();
        assertIsEqualTo(account.getBalance(), CHECK_FIELD.formatted(BALANCE), 0f);
        List<TransactionModel> transactions = account.getTransactions();
        assertHasSize(CHECK_COUNT.formatted(TRANSACTIONS), transactions, 0);
    }
}
