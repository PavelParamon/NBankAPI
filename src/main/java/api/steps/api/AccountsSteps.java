package api.steps.api;

import api.dto.account.AccountModel;
import api.dto.account.DepositRequest;
import api.dto.account.TransactionModel;
import api.dto.account.TransferModelRequest;
import api.dto.account.TransferModelResponse;
import api.dto.account.fraud.DepositForFraudRequest;
import api.dto.account.fraud.DepositForFraudResponse;
import api.dto.account.fraud.TransferModelFraudResponse;
import api.dto.admin.CreateUserResponse;
import api.requests.requesters.CrudRequesterAsModel;

import java.util.List;
import java.util.Map;

import static api.requests.endpoints.Endpoints.CREATE_ACCOUNT;
import static api.requests.endpoints.Endpoints.DEPOSIT;
import static api.requests.endpoints.Endpoints.DEPOSIT_FRAUD;
import static api.requests.endpoints.Endpoints.TRANSACTIONS;
import static api.requests.endpoints.Endpoints.TRANSFER;
import static api.requests.endpoints.Endpoints.TRANSFER_WITH_FRAUD;
import static api.specs.RequestSpecs.userSpec;
import static api.specs.ResponseSpecs.createdSpec;
import static api.specs.ResponseSpecs.successSpec;

public class AccountsSteps {
    public static AccountModel createAccount(CreateUserResponse user) {
        return new CrudRequesterAsModel<AccountModel>(CREATE_ACCOUNT, userSpec(user), createdSpec())
            .post();
    }

    public static AccountModel depositAccount(CreateUserResponse user, AccountModel accountModel, float deposit) {
        DepositRequest depositRequest = DepositRequest.builder()
                                                      .id(accountModel.getId())
                                                      .accountNumber(accountModel.getAccountNumber())
                                                      .balance(deposit)
                                                      .build();

        return new CrudRequesterAsModel<AccountModel>(DEPOSIT, userSpec(user), successSpec())
            .post(depositRequest);
    }

    public static TransferModelResponse transferAmountToAccount(CreateUserResponse user,
                                                                TransferModelRequest transferModelRequest) {
        return new CrudRequesterAsModel<TransferModelResponse>(TRANSFER, userSpec(user), successSpec())
            .post(transferModelRequest);
    }

    public static TransferModelFraudResponse transferAmountWithFraudCheck(CreateUserResponse user,
                                                                          TransferModelRequest transferModelRequest) {
        return new CrudRequesterAsModel<TransferModelFraudResponse>(TRANSFER_WITH_FRAUD, userSpec(user), successSpec())
            .post(transferModelRequest);
    }

    public static DepositForFraudResponse depositAccountForFraud(CreateUserResponse user,
                                                                 AccountModel accountModel, float deposit) {
        DepositForFraudRequest depositRequest = DepositForFraudRequest.builder()
                                                                      .accountId(accountModel.getId())
                                                                      .amount(deposit)
                                                                      .build();

        return new CrudRequesterAsModel<DepositForFraudResponse>(DEPOSIT_FRAUD, userSpec(user), successSpec())
            .post(depositRequest);
    }

    public static List<TransactionModel> getAllTransactions(CreateUserResponse user, long idAccount) {
        return new CrudRequesterAsModel<List<TransactionModel>>(TRANSACTIONS, userSpec(user), successSpec())
            .get(Map.of("accountId", String.valueOf(idAccount)));
    }
}
