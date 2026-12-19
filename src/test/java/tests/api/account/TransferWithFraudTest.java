package tests.api.account;

import org.junit.jupiter.api.Disabled;
import tests.api.BaseTest;

@Disabled
public class TransferWithFraudTest extends BaseTest {
    private final float amount = 5000f;

    /*@Test
    @FraudCheckMock
    @UserSession(countUsers = 2)
    @ResourceLock(FRAUD_TESTS)
    public void testSuccessTransferWithFraudCheck(FraudCheckResponseMock fraudCheckResponseMock) {
        UserAccountContext sender = prepareAccountForFraudTransfer(UserContext.getUser(1), amount);
        UserAccountContext receiver = prepareAccountForFraudTransfer(UserContext.getUser(2));

        TransferModelRequest transferModelRequest = TransferModelRequest.builder()
                .senderAccountId(sender.getAccount().getId())
                .receiverAccountId(receiver.getAccount().getId())
                .amount(amount)
                .build();

        TransferModelFraudResponse transferFraudResponse =
        transferAmountWithFraudCheck(sender.getUser(), transferModelRequest);
        TransferModelFraudResponse expectedResponse = createExpectedFraudTransferResponse(transferModelRequest,
                MESSAGE_SUCCESS_FRAUD_CHECK, fraudCheckResponseMock);
        assertThatModels(expectedResponse, transferFraudResponse).isEqual();

        assertBalanceAccountDB(sender.getAccount(), 0f);
        assertBalanceAccountDB(receiver.getAccount(), amount);
    }

    @Test
    @FraudCheckMock(
            response = @FraudCheckResponseMock(
                    status = STATUS_REJECTED_FRAUD_CHECK,
                    decision = DECISION_MANUAL_FRAUD_CHECK,
                    riskScore = 0.95,
                    reason = REASON_HIGH_FRAUD_CHECK,
                    requiresManualReview = true
            )
    )
    @UserSession(countUsers = 2)
    @ResourceLock(FRAUD_TESTS)
    public void testRejectedTransferWithFraudCheck(FraudCheckResponseMock fraudCheckResponseMock) {
        UserAccountContext sender = prepareAccountForFraudTransfer(UserContext.getUser(1), amount);
        UserAccountContext receiver = prepareAccountForFraudTransfer(UserContext.getUser(2));

        TransferModelRequest transferModelRequest = TransferModelRequest.builder()
                .senderAccountId(sender.getAccount().getId())
                .receiverAccountId(receiver.getAccount().getId())
                .amount(amount)
                .build();

        TransferModelFraudResponse transferFraudResponse =
        transferAmountWithFraudCheck(sender.getUser(), transferModelRequest);
        TransferModelFraudResponse expectedResponse = createExpectedFraudTransferResponse(transferModelRequest,
                MESSAGE_REJECTED_FRAUD_CHECK, fraudCheckResponseMock);
        assertThatModels(expectedResponse, transferFraudResponse).isEqual();

        assertBalanceAccountDB(sender.getAccount(), amount);
        assertBalanceAccountDB(receiver.getAccount(), 0f);
    }

    @Test
    @FraudCheckMock(
            response = @FraudCheckResponseMock(
                    decision = DECISION_VERIFICATION_FRAUD_CHECK,
                    additionalVerificationRequired = true
            )
    )
    @UserSession(countUsers = 2)
    @ResourceLock(FRAUD_TESTS)
    public void testVerificationTransferWithFraudCheck(FraudCheckResponseMock fraudCheckResponseMock) {
        UserAccountContext sender = prepareAccountForFraudTransfer(UserContext.getUser(1), amount);
        UserAccountContext receiver = prepareAccountForFraudTransfer(UserContext.getUser(2));

        TransferModelRequest transferModelRequest = TransferModelRequest.builder()
                .senderAccountId(sender.getAccount().getId())
                .receiverAccountId(receiver.getAccount().getId())
                .amount(amount)
                .build();

        TransferModelFraudResponse transferFraudResponse =
        transferAmountWithFraudCheck(sender.getUser(), transferModelRequest);
        TransferModelFraudResponse expectedResponse = createExpectedFraudTransferResponse(transferModelRequest,
                MESSAGE_VERIFICATION_FRAUD_CHECK, fraudCheckResponseMock);
        assertThatModels(expectedResponse, transferFraudResponse).isEqual();

        assertBalanceAccountDB(sender.getAccount(), amount);
        assertBalanceAccountDB(receiver.getAccount(), 0f);
    }

    @FraudCheckMock(
            settings = @FraudCheckSettingsMock(
                    httpStatus = 500
            )
    )
    @Test
    @UserSession(countUsers = 2)
    @ResourceLock(FRAUD_TESTS)
    public void testErrorHttpTransferWithFraudCheck() {
        UserAccountContext sender = prepareAccountForFraudTransfer(UserContext.getUser(1), amount);
        UserAccountContext receiver = prepareAccountForFraudTransfer(UserContext.getUser(2));

        TransferModelFraudResponse transferFraudResponse = transferAmountWithFraudCheck(sender.getUser(),
                TransferModelRequest.builder()
                        .senderAccountId(sender.getAccount().getId())
                        .receiverAccountId(receiver.getAccount().getId())
                        .amount(amount)
                        .build());

        assertIsContains(transferFraudResponse.getFraudReason(),
        CHECK_FIELD.formatted(FRAUD_REASON), SERVER_ERROR_FRAUD.getMessage());
        assertBalanceAccountDB(sender.getAccount(), amount);
        assertBalanceAccountDB(receiver.getAccount(), 0f);
    }*/

}
