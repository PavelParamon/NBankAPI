package tests.ui.account;

import api.dto.account.AccountModel;
import api.dto.account.TransferModelRequest;
import api.dto.admin.CreateUserResponse;
import common.annotations.UserSession;
import common.storage.UserContext;
import org.junit.jupiter.api.Test;
import tests.ui.BaseUITest;
import ui.pages.DepositPage;
import ui.pages.TransferPage;
import ui.pages.UserDashboard;

import java.util.List;
import java.util.Objects;

import static api.assertions.ConstantsAsserts.BALANCE;
import static api.assertions.ConstantsAsserts.CHECK_FIELD;
import static api.dto.account.TypeTransaction.TRANSFER_IN;
import static api.steps.api.AccountsSteps.createAccount;
import static api.steps.api.AccountsSteps.depositAccount;
import static api.steps.api.AccountsSteps.transferAmountToAccount;
import static api.steps.api.CustomerSteps.getAllAccounts;
import static api.steps.api.CustomerSteps.updateProfile;
import static common.CommonAssert.assertIsEqualTo;
import static java.lang.Float.parseFloat;
import static ui.pages.AlertMessage.REPEAT_TRANSFER_SUCCESSFULLY;
import static ui.pages.AlertMessage.TRANSFER_ERROR;
import static ui.pages.AlertMessage.TRANSFER_SUCCESSFULLY;

public class TransferTest extends BaseUITest {

    @Test
    @UserSession
    public void userCanTransferYourselfTest() {
        String deposit = "100";
        String newName = "NewName User";
        CreateUserResponse user = UserContext.getUser(1);
        updateProfile(user, newName);

        AccountModel accountFirst = createAccount(user);
        String accountNumberFirst = accountFirst.getAccountNumber();
        depositAccount(user, accountFirst, parseFloat(deposit));

        AccountModel accountSecond = createAccount(user);
        String accountNumberSecond = accountSecond.getAccountNumber();

        new UserDashboard().open()
                           .goToTransferMoney()
                           .transferAmount(accountNumberFirst, newName, accountNumberSecond, deposit)
                           .checkAlertMessageAndAccept(TRANSFER_SUCCESSFULLY.getMessage()
                                                                            .formatted(deposit, accountNumberSecond))
                           .getPage(DepositPage.class).open()
                           .verifyBalanceOnAccount(accountNumberFirst, "0")
                           .verifyBalanceOnAccount(accountNumberSecond, deposit);

        List<AccountModel> accounts = getAllAccounts(user);
        accountFirst = accounts.stream()
                               .filter(accountModel ->
                                           Objects.equals(accountModel.getAccountNumber(), accountNumberFirst))
                               .findFirst().orElseThrow();
        assertIsEqualTo(accountFirst.getBalance(), CHECK_FIELD.formatted(BALANCE), 0f);

        accountSecond = accounts.stream()
                                .filter(accountModel ->
                                            Objects.equals(accountModel.getAccountNumber(), accountNumberSecond))
                                .findFirst().orElseThrow();
        assertIsEqualTo(accountSecond.getBalance(), CHECK_FIELD.formatted(BALANCE), parseFloat(deposit));
    }

    @Test
    @UserSession(countUsers = 2)
    public void userCanTransferOtherUserTest() {
        String deposit = "100";
        String newNameSecond = "NewName UserSecond";

        CreateUserResponse userFirst = UserContext.getUser(1);

        CreateUserResponse userSecond = UserContext.getUser(2);
        updateProfile(userSecond, newNameSecond);

        AccountModel accountFirst = createAccount(userFirst);
        String accountNumberFirst = accountFirst.getAccountNumber();
        depositAccount(userFirst, accountFirst, parseFloat(deposit));

        AccountModel accountSecond = createAccount(userSecond);
        String accountNumberSecond = accountSecond.getAccountNumber();

        new UserDashboard()
            .open()
            .goToTransferMoney()
            .transferAmount(accountNumberFirst, newNameSecond, accountNumberSecond, deposit)
            .checkAlertMessageAndAccept(TRANSFER_SUCCESSFULLY.getMessage().formatted(deposit, accountNumberSecond))
            .getPage(DepositPage.class).open()
            .verifyBalanceOnAccount(accountNumberFirst, "0")
            .auth(userSecond, DepositPage.class).open()
            .verifyBalanceOnAccount(accountNumberSecond, deposit);

        List<AccountModel> accounts = getAllAccounts(userFirst);
        accountFirst = accounts.stream()
                               .filter(accountModel ->
                                           Objects.equals(accountModel.getAccountNumber(), accountNumberFirst))
                               .findFirst().orElseThrow();
        assertIsEqualTo(accountFirst.getBalance(), CHECK_FIELD.formatted(BALANCE), 0f);

        accounts = getAllAccounts(userSecond);
        accountSecond = accounts.stream()
                                .filter(accountModel ->
                                            Objects.equals(accountModel.getAccountNumber(), accountNumberSecond))
                                .findFirst().orElseThrow();
        assertIsEqualTo(accountSecond.getBalance(), CHECK_FIELD.formatted(BALANCE), parseFloat(deposit));
    }

    @Test
    @UserSession
    public void userCanNotTransferYourselfTest() {
        String deposit = "100";
        String newName = "NewName User";
        CreateUserResponse user = UserContext.getUser(1);
        updateProfile(user, newName);

        AccountModel accountFirst = createAccount(user);
        String accountNumberFirst = accountFirst.getAccountNumber();
        depositAccount(user, accountFirst, parseFloat(deposit));

        AccountModel accountSecond = createAccount(user);
        String accountNumberSecond = accountSecond.getAccountNumber();

        new UserDashboard().open()
                           .goToTransferMoney()
                           .transferAmount(accountNumberFirst, newName, accountNumberSecond, deposit + ",1")
                           .checkAlertMessageAndAccept(TRANSFER_ERROR.getMessage()
                                                                     .formatted(deposit, accountNumberSecond))
                           .getPage(DepositPage.class).open()
                           .verifyBalanceOnAccount(accountNumberFirst, deposit)
                           .verifyBalanceOnAccount(accountNumberSecond, "0");

        List<AccountModel> accounts = getAllAccounts(user);
        accountFirst = accounts.stream()
                               .filter(accountModel ->
                                           Objects.equals(accountModel.getAccountNumber(), accountNumberFirst))
                               .findFirst().orElseThrow();
        assertIsEqualTo(accountFirst.getBalance(), CHECK_FIELD.formatted(BALANCE), parseFloat(deposit));

        accountSecond = accounts.stream()
                                .filter(accountModel ->
                                            Objects.equals(accountModel.getAccountNumber(), accountNumberSecond))
                                .findFirst().orElseThrow();
        assertIsEqualTo(accountSecond.getBalance(), CHECK_FIELD.formatted(BALANCE), 0f);
    }

    @Test
    @UserSession
    public void userCanRepeatTransferTest() {
        String deposit = "100";
        String newName = "NewName User";
        CreateUserResponse user = UserContext.getUser(1);
        updateProfile(user, newName);

        AccountModel accountFirst = createAccount(user);
        String accountNumberFirst = accountFirst.getAccountNumber();
        long idFirstAccount = accountFirst.getId();
        depositAccount(user, accountFirst, parseFloat(deposit) * 2);

        AccountModel accountSecond = createAccount(user);
        long idSecondAccount = accountSecond.getId();
        String accountNumberSecond = accountSecond.getAccountNumber();

        TransferModelRequest transferModelRequest = TransferModelRequest.builder()
                                                                        .senderAccountId(idFirstAccount)
                                                                        .receiverAccountId(idSecondAccount)
                                                                        .amount(parseFloat(deposit))
                                                                        .build();

        transferAmountToAccount(user, transferModelRequest);

        new TransferPage().open()
                          .clickTransferAgain()
                          .getAllTransaction().stream().filter(transactionElement ->
                                                                   transactionElement.getTransactionType()
                                                                                     .equals(TRANSFER_IN.toString()))
                          .findFirst().orElseThrow()
                          .clickRepeatBtn()
                          .repeatTransfer(accountNumberFirst)
                          .checkAlertMessageAndAccept(REPEAT_TRANSFER_SUCCESSFULLY.getMessage()
                                                                                  .formatted(deposit, idFirstAccount,
                                                                                             idSecondAccount))
                          .getPage(DepositPage.class).open()
                          .verifyBalanceOnAccount(accountNumberFirst, "0")
                          .verifyBalanceOnAccount(accountNumberSecond, String.valueOf(parseFloat(deposit) * 2));

        List<AccountModel> accounts = getAllAccounts(user);
        accountFirst = accounts.stream()
                               .filter(accountModel ->
                                           Objects.equals(accountModel.getAccountNumber(), accountNumberFirst))
                               .findFirst().orElseThrow();
        assertIsEqualTo(accountFirst.getBalance(), CHECK_FIELD.formatted(BALANCE), 0f);

        accountSecond = accounts.stream()
                                .filter(accountModel ->
                                            Objects.equals(accountModel.getAccountNumber(), accountNumberSecond))
                                .findFirst().orElseThrow();
        assertIsEqualTo(accountSecond.getBalance(), CHECK_FIELD.formatted(BALANCE), parseFloat(deposit) * 2);
    }
}
