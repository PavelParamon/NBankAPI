package api.steps.api;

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

import static api.requests.endpoints.Endpoints.CREATE_USER;
import static api.requests.endpoints.Endpoints.DELETE_USER;
import static api.requests.endpoints.Endpoints.GET_ALL_USERS;
import static api.requests.endpoints.Endpoints.LOGIN;
import static api.specs.RequestSpecs.adminSpec;
import static api.specs.RequestSpecs.unauthSpec;
import static api.specs.ResponseSpecs.createdSpec;
import static api.specs.ResponseSpecs.successSpec;
import static org.apache.http.HttpHeaders.AUTHORIZATION;

public abstract class AdminSteps {
    public static CreateUserResponse createUser(CreateUserRequest request) {
        CreateUserResponse createUserResponse = new CrudRequesterAsModel<CreateUserResponse>(CREATE_USER, adminSpec(),
                                                                                             createdSpec())
            .post(request);

        LoginUserRequest loginUserRequest = LoginUserRequest.builder()
                                                            .username(request.getUsername())
                                                            .password(request.getPassword())
                                                            .build();

        UserContext.setToken(createUserResponse, new CrudRequesterAsResponse(LOGIN, unauthSpec(), successSpec())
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
