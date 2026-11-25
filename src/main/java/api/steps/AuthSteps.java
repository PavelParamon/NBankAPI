package api.steps;

import api.dto.admin.CreateUserRequest;
import api.dto.login.LoginUserRequest;
import api.dto.login.LoginUserResponse;
import api.requests.requesters.CrudRequesterAsModel;
import api.requests.requesters.CrudRequesterAsResponse;
import common.storage.UserContext;

import static api.requests.endpoints.Endpoints.LOGIN;
import static api.specs.RequestSpecs.unauthSpec;
import static api.specs.ResponseSpecs.successSpec;
import static org.apache.http.HttpHeaders.AUTHORIZATION;

public abstract class AuthSteps {
    public static LoginUserResponse login(LoginUserRequest request) {
        return new CrudRequesterAsModel<LoginUserResponse>(LOGIN, unauthSpec(), successSpec())
                .post(request);
    }

    public static void login(CreateUserRequest request) {
        LoginUserRequest loginUserRequest = LoginUserRequest.builder()
                .username(request.getUsername())
                .password(request.getPassword())
                .build();

        UserContext.setToken(request, new CrudRequesterAsResponse(LOGIN, unauthSpec(), successSpec())
                .post(loginUserRequest).extract().header(AUTHORIZATION));
    }
}
