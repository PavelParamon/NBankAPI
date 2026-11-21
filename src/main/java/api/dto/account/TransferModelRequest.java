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
public class TransferModelRequest extends BaseModel {
    long senderAccountId;
    long receiverAccountId;
    float amount;
}
