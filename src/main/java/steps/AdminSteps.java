package steps;

import dto.request.CreateUserRequest;
import dto.response.CreateUserResponse;
import io.restassured.response.ValidatableResponse;
import requests.requesters.CrudRequesterAsModel;
import requests.requesters.CrudRequesterAsResponse;

import static requests.endpoints.Endpoints.CREATE_USER;
import static specs.RequestSpecs.adminSpec;
import static specs.ResponseSpecs.createdSpec;

public class AdminSteps {
    public static CreateUserResponse createUser(CreateUserRequest request) {
        return new CrudRequesterAsModel<CreateUserResponse>(adminSpec(), createdSpec(), CREATE_USER)
                .post(request);
    }
}
