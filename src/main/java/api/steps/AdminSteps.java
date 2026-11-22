package api.steps;

import api.dto.account.customer.ProfileModel;
import api.dto.admin.CreateUserRequest;
import api.dto.admin.CreateUserResponse;
import api.dto.login.LoginUserRequest;
import api.requests.requesters.CrudRequesterAsModel;
import api.requests.requesters.CrudRequesterAsResponse;
import common.storage.UserContext;
import io.restassured.response.ValidatableResponse;

import java.util.List;
import java.util.Map;

import static org.apache.http.HttpHeaders.AUTHORIZATION;
import static requests.endpoints.Endpoints.*;
import static specs.RequestSpecs.adminSpec;
import static specs.RequestSpecs.unauthSpec;
import static specs.ResponseSpecs.createdSpec;
import static specs.ResponseSpecs.successSpec;
import static api.requests.endpoints.Endpoints.*;
import static api.specs.RequestSpecs.adminSpec;
import static api.specs.RequestSpecs.unauthSpec;
import static api.specs.ResponseSpecs.createdSpec;
import static api.specs.ResponseSpecs.successSpec;

public abstract class AdminSteps {
    public static CreateUserResponse createUser(CreateUserRequest request) {
        CreateUserResponse createUserResponse = new CrudRequesterAsModel<CreateUserResponse>(CREATE_USER, adminSpec(), createdSpec())
                .post(request);

        LoginUserRequest loginUserRequest = LoginUserRequest.builder()
                .username(request.getUsername())
                .password(request.getPassword())
                .build();

        UserContext.setToken(request, new CrudRequesterAsResponse(LOGIN, unauthSpec(), successSpec())
                .post(loginUserRequest).extract().header("Authorization"));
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
