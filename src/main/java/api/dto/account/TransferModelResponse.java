package api.dto.account;

import api.dto.BaseModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TransferModelResponse extends BaseModel {
    String message;
    long senderAccountId;
    long receiverAccountId;
    float amount;
}
