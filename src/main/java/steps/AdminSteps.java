package steps;

import dto.account.customer.ProfileModel;
import dto.login.LoginUserRequest;
import dto.admin.CreateUserRequest;
import dto.admin.CreateUserResponse;
import io.restassured.response.ValidatableResponse;
import requests.requesters.CrudRequesterAsModel;
import requests.requesters.CrudRequesterAsResponse;
import specs.UserContext;

import java.util.List;
import java.util.Map;

import static org.apache.http.HttpHeaders.AUTHORIZATION;
import static requests.endpoints.Endpoints.*;
import static specs.RequestSpecs.adminSpec;
import static specs.RequestSpecs.unauthSpec;
import static specs.ResponseSpecs.createdSpec;
import static specs.ResponseSpecs.successSpec;

public abstract class AdminSteps {
    public static CreateUserResponse createUser(CreateUserRequest request) {
        CreateUserResponse createUserResponse = new CrudRequesterAsModel<CreateUserResponse>(CREATE_USER, adminSpec(), createdSpec())
                .post(request);

        LoginUserRequest loginUserRequest = LoginUserRequest.builder()
                .username(request.getUsername())
                .password(request.getPassword())
                .build();

        UserContext.setToken(new CrudRequesterAsResponse(LOGIN, unauthSpec(), successSpec())
                .post(loginUserRequest).extract().header(AUTHORIZATION));

        return createUserResponse;
    }

    public static List<ProfileModel> getAllUsers() {
        return new CrudRequesterAsModel<List<ProfileModel>>(GET_ALL_USERS, adminSpec(), successSpec())
                .get();
    }

    public static ValidatableResponse deleteUsersById(long id) {
        return new CrudRequesterAsResponse(DELETE_USER, adminSpec(), successSpec())
                .delete(Map.of("id", String.valueOf(id)));
    }
}
