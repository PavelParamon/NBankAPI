package api.assertions;

import api.dto.account.AccountModel;
import api.dto.account.TransactionModel;
import api.dto.account.TransferModelRequest;
import api.dto.account.TransferModelResponse;
import api.dto.account.expected.ExpectedAccount;
import api.dto.account.expected.ExpectedTransaction;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;

import static api.assertions.ConstantsAsserts.*;
import static api.assertions.ModelsAssert.assertThatModels;
import static org.assertj.core.api.Assertions.within;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static api.utils.Constants.DATE_FORMAT;

public abstract class AccountAssert {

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

    public static void assertTransactionAccount(TransactionModel transactionModel, ExpectedTransaction expectedResult) {
        assertSoftly(
                softly -> {
                    LocalDateTime actualDate = ZonedDateTime.parse(
                            transactionModel.getTimestamp(),
                            DATE_FORMAT
                    ).toLocalDateTime();

                    softly.assertThat(actualDate)
                            .as(CHECK_FIELD, "date")
                            .isCloseTo(expectedResult.date(), within(1, ChronoUnit.MINUTES));
                    assertThatModels(transactionModel, expectedResult).isEqual();
                }
        );
    }

    public static void assertTransferToAccount(TransferModelRequest transferModelRequest, TransferModelResponse transferModelResponse) {
        assertSoftly(
                softly -> {
                    softly.assertThat(transferModelResponse.getMessage()).isEqualTo("Transfer successful");
                    assertThatModels(transferModelRequest, transferModelResponse).isEqual();
                }
        );
    }
}
