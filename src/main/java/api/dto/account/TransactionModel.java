package api.dto.account;

import api.dto.BaseModel;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TransactionModel extends BaseModel {
    long id;
    float amount;
    TypeTransaction type;
    String timestamp;
    String timestampAsString;
    long relatedAccountId;
    double amountAsDouble;
}
