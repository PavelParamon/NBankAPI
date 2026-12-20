package api.requests.endpoints;

import api.dto.BaseModel;
import api.dto.account.AccountModel;
import api.dto.account.DepositRequest;
import api.dto.account.TransactionModel;
import api.dto.account.TransferModelRequest;
import api.dto.account.TransferModelResponse;
import api.dto.account.customer.ProfileModel;
import api.dto.account.customer.ProfileUpdateRequest;
import api.dto.account.customer.ProfileUpdateResponse;
import api.dto.account.fraud.DepositForFraudRequest;
import api.dto.account.fraud.DepositForFraudResponse;
import api.dto.account.fraud.TransferModelFraudResponse;
import api.dto.admin.CreateUserRequest;
import api.dto.admin.CreateUserResponse;
import api.dto.login.LoginUserRequest;
import api.dto.login.LoginUserResponse;
import io.restassured.common.mapper.TypeRef;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@AllArgsConstructor
@Getter
public enum Endpoints {
    LOGIN("/auth/login", LoginUserRequest.class, new TypeRef<LoginUserResponse>() {
    }),
    CREATE_USER("/admin/users", CreateUserRequest.class, new TypeRef<CreateUserResponse>() {
    }),
    CUSTOMER_GET_ACCOUNTS("/customer/accounts", null, new TypeRef<List<AccountModel>>() {
    }),
    CREATE_ACCOUNT("/accounts", null, new TypeRef<AccountModel>() {
    }),
    DELETE_USER("/admin/users/{id}", null, null),
    GET_ALL_USERS("/admin/users", null, new TypeRef<List<ProfileModel>>() {
    }),
    DEPOSIT("/accounts/deposit", DepositRequest.class, new TypeRef<AccountModel>() {
    }),
    DEPOSIT_FRAUD("/accounts/deposit", DepositForFraudRequest.class, new TypeRef<DepositForFraudResponse>() {
    }),
    TRANSFER("/accounts/transfer", TransferModelRequest.class, new TypeRef<TransferModelResponse>() {
    }),
    TRANSFER_WITH_FRAUD(
        "/accounts/transfer-with-fraud-check",
        TransferModelRequest.class,
        new TypeRef<TransferModelFraudResponse>() {
        }
    ),
    TRANSACTIONS("/accounts/{accountId}/transactions", null, new TypeRef<List<TransactionModel>>() {
    }),
    GET_PROFILE("/customer/profile", null, new TypeRef<ProfileModel>() {
    }),
    UPD_PROFILE("/customer/profile", ProfileUpdateRequest.class, new TypeRef<ProfileUpdateResponse>() {
    });

    private final String url;
    private final Class<? extends BaseModel> request;
    private final TypeRef<?> response;
}
