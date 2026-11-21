package api.dto.account;

import api.dto.BaseModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AccountModel extends BaseModel {
    long id;
    String accountNumber;
    float balance;
    List<TransactionModel> transactions;
}
