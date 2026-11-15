package requests.endpoints;

import dto.models.AccountModel;
import dto.BaseModel;
import dto.request.CreateUserRequest;
import dto.request.LoginUserRequest;
import dto.response.CreateUserResponse;
import dto.response.LoginUserResponse;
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
    });

    private final String url;
    private final Class<? extends BaseModel> request;
    private final TypeRef<?> response;
}
