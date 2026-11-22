package tests.ui.account;

import api.configs.Config;
import api.dto.account.AccountModel;
import api.dto.account.TransactionModel;
import api.dto.admin.CreateUserRequest;
import com.codeborne.selenide.Condition;
import common.annotations.UserSession;
import common.storage.UserContext;
import org.junit.jupiter.api.Test;
import tests.ui.BaseUITest;
import ui.pages.DepositPage;
import ui.pages.UserDashboard;

import java.util.List;

import static api.assertions.ConstantsAsserts.CHECK_COUNT;
import static api.assertions.ConstantsAsserts.CHECK_FIELD;
import static api.steps.AccountsSteps.createAccount;
import static api.steps.CustomerSteps.getAllAccounts;
import static common.CommonAssert.assertHasSize;
import static common.CommonAssert.assertIsEqualTo;
import static java.lang.Float.parseFloat;
import static ui.pages.AlertMessage.DEPOSIT_ERROR;
import static ui.pages.AlertMessage.DEPOSIT_SUCCESSFULLY;
import static ui.pages.UserDashboard.WELCOME_TEXT;

public class DepositAccountTest extends BaseUITest {

    @Test
    @UserSession
    public void userCanDepositMoneyToAccountTest() {
        String deposit = "100.5";
        CreateUserRequest user = UserContext.getUser(1);
        createAccount(user);

        new UserDashboard().open().goToDepositMoney();

        List<AccountModel> accounts = getAllAccounts(user);
        assertHasSize(CHECK_COUNT.formatted("Accounts"), accounts, 1);
        AccountModel account = accounts.getFirst();
        String accountNumber = account.getAccountNumber();

        new DepositPage()
                .depositMoney(accountNumber, deposit)
                .checkAlertMessageAndAccept(DEPOSIT_SUCCESSFULLY.getMessage().formatted(deposit, accountNumber));

        new UserDashboard()
                .getWelcomeText().shouldBe(Condition.visible).shouldHave(Condition.text(WELCOME_TEXT.formatted(Config.getProperty("user.name.default"))));

        //тут я не понял как еще можно через UI проверить баланс аккаунта, кроме как првоерять его через <select>
        new DepositPage()
                .open()
                .verifyBalanceOnAccount(accountNumber, deposit);

        account = getAllAccounts(user).getFirst();
        assertIsEqualTo(account.getBalance(), CHECK_FIELD.formatted("balance"), parseFloat(deposit));
    }

    @Test
    @UserSession
    public void userCanNotDepositMoneyToAccountTest() {
        String deposit = "5001";
        CreateUserRequest user = UserContext.getUser(1);
        createAccount(user);

        new UserDashboard()
                .open()
                .goToDepositMoney();

        List<AccountModel> accounts = getAllAccounts(user);
        assertHasSize(CHECK_COUNT.formatted("Accounts"), accounts, 1);
        AccountModel account = accounts.getFirst();
        String accountNumber = account.getAccountNumber();

        new DepositPage().depositMoney(accountNumber, deposit).checkAlertMessageAndAccept(DEPOSIT_ERROR.getMessage().formatted(deposit, accountNumber))
                //тут я не понял как еще можно через UI проверить баланс аккаунта, кроме как првоерять его через <select>
                .verifyBalanceOnAccount(accountNumber, "0");

        account = getAllAccounts(user).getFirst();
        assertIsEqualTo(account.getBalance(), CHECK_FIELD.formatted("balance"), 0f);
        List<TransactionModel> transactions = account.getTransactions();
        assertHasSize(CHECK_COUNT.formatted("Transactions"), transactions, 0);

    }
}
