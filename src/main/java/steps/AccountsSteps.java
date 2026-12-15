package steps;

import dto.account.*;
import requests.requesters.CrudRequesterAsModel;

import java.util.List;
import java.util.Map;

import static requests.endpoints.Endpoints.*;
import static specs.RequestSpecs.userSpec;
import static specs.ResponseSpecs.createdSpec;
import static specs.ResponseSpecs.successSpec;

public class AccountsSteps {
    public static AccountModel createAccount() {
        return new CrudRequesterAsModel<AccountModel>(CREATE_ACCOUNT, userSpec(), createdSpec())
                .post();
    }

    public static AccountModel depositAccount(long accountId, float deposit) {
        DepositRequest depositRequest = DepositRequest.builder()
                .id(accountId)
                .balance(deposit)
                .build();

        return new CrudRequesterAsModel<AccountModel>(DEPOSIT, userSpec(), successSpec())
                .post(depositRequest);
    }

    public static TransferModelResponse transferAmountToAccount(TransferModelRequest transferModelRequest) {
        return new CrudRequesterAsModel<TransferModelResponse>(TRANSFER, userSpec(), successSpec())
                .post(transferModelRequest);
    }

    public static TransferModelResponse transferAmountToAccount(long senderAccountId, long receiverAccountId, float amount) {
        TransferModelRequest transferModelRequest = TransferModelRequest.builder()
                .senderAccountId(senderAccountId)
                .receiverAccountId(receiverAccountId)
                .amount(amount)
                .build();

        return new CrudRequesterAsModel<TransferModelResponse>(TRANSFER, userSpec(), successSpec())
                .post(transferModelRequest);
    }

    public static List<TransactionModel> getAllTransactions(long idAccount) {
        return new CrudRequesterAsModel<List<TransactionModel>>(TRANSACTIONS, userSpec(), successSpec())
                .get(Map.of("id", String.valueOf(idAccount)));
    }
}
