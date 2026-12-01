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
public class DepositForFraudResponse extends BaseModel {
    long id;
    String accountNumber;
    float balance;
    float depositAmount;
    long transactionId;
}
