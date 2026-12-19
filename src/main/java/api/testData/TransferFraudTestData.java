package api.testData;

import api.dto.account.TransferModelRequest;
import api.dto.account.fraud.TransferModelFraudResponse;
import common.annotations.fraud.FraudCheckResponseMock;

public abstract class TransferFraudTestData {

    public static TransferModelFraudResponse createExpectedFraudTransferResponse(
        TransferModelRequest request,
        String message,
        FraudCheckResponseMock config) {

        return TransferModelFraudResponse.builder()
                                         .status(config.decision())
                                         .senderAccountId(request.getSenderAccountId())
                                         .receiverAccountId(request.getReceiverAccountId())
                                         .amount(request.getAmount())
                                         .fraudRiskScore(config.riskScore())
                                         .fraudReason(config.reason())
                                         .requiresManualReview(config.requiresManualReview())
                                         .requiresVerification(config.additionalVerificationRequired())
                                         .message(message)
                                         .build();
    }

}
