package steps;

import dto.request.CreateUserRequest;
import dto.request.LoginUserRequest;
import dto.response.CreateUserResponse;
import dto.response.LoginUserResponse;
import requests.requesters.CrudRequesterAsModel;

import static requests.endpoints.Endpoints.CREATE_USER;
import static requests.endpoints.Endpoints.LOGIN;
import static specs.RequestSpecs.adminSpec;
import static specs.RequestSpecs.unauthSpec;
import static specs.ResponseSpecs.createdSpec;
import static specs.ResponseSpecs.successSpec;

public class AuthSteps {
    public static LoginUserResponse login(LoginUserRequest request) {
        return new CrudRequesterAsModel<LoginUserResponse>(unauthSpec(), successSpec(), LOGIN)
                .post(request);
    }
}
