package api.assertions;

import api.dao.AccountsDao;
import api.dto.account.AccountModel;
import api.dto.account.TransactionModel;
import api.dto.account.TransferModelRequest;
import api.dto.account.TransferModelResponse;
import api.dto.account.expected.ExpectedAccount;
import api.dto.account.expected.ExpectedTransaction;
import io.qameta.allure.Step;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import static api.assertions.ConstantsAsserts.ACCOUNTS;
import static api.assertions.ConstantsAsserts.BALANCE;
import static api.assertions.ConstantsAsserts.CHECK_EXIST;
import static api.assertions.ConstantsAsserts.CHECK_FIELD;
import static api.assertions.ConstantsAsserts.CHECK_NOT_EXIST;
import static api.assertions.ConstantsAsserts.CHECK_RECORD_EXIST;
import static api.assertions.ModelsAssert.assertThatModels;
import static api.steps.db.AccountsSteps.selectFromAccountsById;
import static api.utils.constants.Constants.DATE_FORMAT_NEW;
import static common.CommonAssert.assertIsEqualTo;
import static common.CommonAssert.assertIsNotNull;
import static org.assertj.core.api.Assertions.within;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

public abstract class AccountAssert {

    @Step("Валидация созданного пустого account")
    public static void assertCreatedAccount(AccountModel accountModel) {
        assertSoftly(
            softly -> {
                softly.assertThat(accountModel.getId())
                      .as(CHECK_EXIST, "accountId")
                      .isNotNull();
                softly.assertThat(accountModel.getAccountNumber())
                      .as(CHECK_EXIST, "accountNumber")
                      .isNotNull();
                softly.assertThat(accountModel.getBalance())
                      .as(CHECK_FIELD, "balance")
                      .isEqualTo(0.0F);
                softly.assertThat(accountModel.getTransactions())
                      .as(CHECK_NOT_EXIST, "transactions")
                      .isEmpty();
            }
        );
    }

    @Step("Валидация account")
    public static void assertAccount(AccountModel accountModel, ExpectedAccount expectedResult) {
        assertSoftly(
            softly -> {
                softly.assertThat(accountModel.getTransactions())
                      .as(CHECK_EXIST, "transactions")
                      .isNotEmpty();
                float balance = accountModel.getTransactions().stream()
                                            .map(transaction -> switch (transaction.getType()) {
                                                case DEPOSIT, TRANSFER_IN -> transaction.getAmount();
                                                case TRANSFER_OUT -> -transaction.getAmount();
                                            })
                                            .reduce(0f, Float::sum);
                softly.assertThat(accountModel.getBalance())
                      .as(CHECK_FIELD, "balance")
                      .isEqualTo(balance);
                assertThatModels(accountModel, expectedResult).isEqual();
            }
        );
    }

    @Step("Валидация transaction")
    public static void assertTransactionAccount(TransactionModel transactionModel, ExpectedTransaction expectedResult) {
        assertSoftly(
            softly -> {
                LocalDateTime actualDate = LocalDateTime.parse(
                    transactionModel.getTimestamp(),
                    DATE_FORMAT_NEW
                );

                softly.assertThat(actualDate)
                      .as(CHECK_FIELD, "date")
                      .isCloseTo(expectedResult.date(), within(1, ChronoUnit.MINUTES));
                assertThatModels(transactionModel, expectedResult).isEqual();
            }
        );
    }

    @Step("Валидация transfer")
    public static void assertTransferToAccount(TransferModelRequest transferModelRequest,
                                               TransferModelResponse transferModelResponse) {
        assertSoftly(
            softly -> {
                softly.assertThat(transferModelResponse.getMessage()).isEqualTo("Transfer successful");
                assertThatModels(transferModelRequest, transferModelResponse).isEqual();
            }
        );
    }

    @Step("Валидация баланса на account через БД")
    public static void assertBalanceAccountDB(AccountModel account, float balance) {
        AccountsDao accountsDao = selectFromAccountsById(account.getId());
        assertIsNotNull(CHECK_RECORD_EXIST.formatted(ACCOUNTS), accountsDao);
        assertIsEqualTo(accountsDao.getBalance(), CHECK_FIELD.formatted(BALANCE), balance);
    }
}
