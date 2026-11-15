package assertions;

import dto.models.AccountModel;

import static org.assertj.core.api.SoftAssertions.assertSoftly;

public abstract class AccountAssert {

    public static void assertCreatedAccount(AccountModel accountModel) {
        assertSoftly(
                softly -> {
                    softly.assertThat(accountModel.getId()).isNotNull();
                    softly.assertThat(accountModel.getAccountNumber()).isNotNull();
                    softly.assertThat(accountModel.getBalance()).isEqualTo(0.0F);
                    softly.assertThat(accountModel.getTransactions()).isEmpty();
                }
        );
    }
}
