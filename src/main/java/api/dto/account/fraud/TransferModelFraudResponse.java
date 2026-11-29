package api.dto.account.fraud;

import api.dto.BaseModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TransferModelFraudResponse extends BaseModel {
    private long receiverAccountId;
    private double fraudRiskScore;
    private boolean requiresManualReview;
    private long transactionId;
    private String fraudReason;
    private long senderAccountId;
    private String status;
    private double amount;
    private String message;
    private boolean requiresVerification;
}
