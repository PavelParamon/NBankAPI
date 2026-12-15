package steps;

import dto.login.LoginUserRequest;
import dto.login.LoginUserResponse;
import dto.admin.CreateUserRequest;
import requests.requesters.CrudRequesterAsModel;
import requests.requesters.CrudRequesterAsResponse;
import specs.UserContext;

import static org.apache.http.HttpHeaders.AUTHORIZATION;
import static requests.endpoints.Endpoints.LOGIN;
import static specs.RequestSpecs.unauthSpec;
import static specs.ResponseSpecs.successSpec;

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

        UserContext.setToken(new CrudRequesterAsResponse(LOGIN, unauthSpec(), successSpec())
                .post(loginUserRequest).extract().header(AUTHORIZATION));
    }
}
