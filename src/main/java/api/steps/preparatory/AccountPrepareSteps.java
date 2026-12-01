package api.steps.preparatory;

import api.dto.account.AccountModel;
import api.dto.account.fraud.DepositForFraudResponse;
import api.dto.admin.CreateUserResponse;
import common.storage.UserAccountContext;

import static api.assertions.AccountAssert.assertBalanceAccountDB;
import static api.assertions.ConstantsAsserts.BALANCE;
import static api.assertions.ConstantsAsserts.CHECK_FIELD;
import static api.steps.api.AccountsSteps.createAccount;
import static api.steps.api.AccountsSteps.depositAccountForFraud;
import static common.CommonAssert.assertIsEqualTo;

public abstract class AccountPrepareSteps {

    public static UserAccountContext prepareAccountForFraudTransfer(
            CreateUserResponse user,
            float depositAmount) {
        AccountModel account = createAccount(user);
        DepositForFraudResponse deposit = depositAccountForFraud(user, account, depositAmount);
        assertIsEqualTo(deposit.getBalance(), CHECK_FIELD.formatted(BALANCE), depositAmount);
        assertBalanceAccountDB(account, depositAmount);

        return new UserAccountContext(user, account);
    }

    public static UserAccountContext prepareAccountForFraudTransfer(
            CreateUserResponse user) {
        AccountModel account = createAccount(user);
        assertBalanceAccountDB(account, 0f);

        return new UserAccountContext(user, account);
    }

}
