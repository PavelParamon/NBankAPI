package api.steps;

import api.dto.account.*;
import api.dto.admin.CreateUserRequest;
import api.requests.requesters.CrudRequesterAsModel;

import java.util.List;
import java.util.Map;

import static api.requests.endpoints.Endpoints.*;
import static api.specs.RequestSpecs.userSpec;
import static api.specs.ResponseSpecs.createdSpec;
import static api.specs.ResponseSpecs.successSpec;

public class AccountsSteps {
    public static AccountModel createAccount(CreateUserRequest user) {
        return new CrudRequesterAsModel<AccountModel>(CREATE_ACCOUNT, userSpec(user), createdSpec())
                .post();
    }

    public static AccountModel depositAccount(CreateUserRequest user, long accountId, float deposit) {
        DepositRequest depositRequest = DepositRequest.builder()
                .id(accountId)
                .balance(deposit)
                .build();

        return new CrudRequesterAsModel<AccountModel>(DEPOSIT, userSpec(user), successSpec())
                .post(depositRequest);
    }

    public static TransferModelResponse transferAmountToAccount(CreateUserRequest user, TransferModelRequest transferModelRequest) {
        return new CrudRequesterAsModel<TransferModelResponse>(TRANSFER, userSpec(user), successSpec())
                .post(transferModelRequest);
    }

    public static TransferModelResponse transferAmountToAccount(CreateUserRequest user, long senderAccountId, long receiverAccountId, float amount) {
        TransferModelRequest transferModelRequest = TransferModelRequest.builder()
                .senderAccountId(senderAccountId)
                .receiverAccountId(receiverAccountId)
                .amount(amount)
                .build();

        return new CrudRequesterAsModel<TransferModelResponse>(TRANSFER, userSpec(user), successSpec())
                .post(transferModelRequest);
    }

    public static List<TransactionModel> getAllTransactions(CreateUserRequest user, long idAccount) {
        return new CrudRequesterAsModel<List<TransactionModel>>(TRANSACTIONS, userSpec(user), successSpec())
                .get(Map.of("id", String.valueOf(idAccount)));
    }
}
