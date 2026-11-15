package steps;

import dto.models.AccountModel;
import dto.request.CreateUserRequest;
import dto.response.CreateUserResponse;
import requests.requesters.CrudRequesterAsModel;

import static requests.endpoints.Endpoints.CREATE_ACCOUNT;
import static requests.endpoints.Endpoints.CREATE_USER;
import static specs.RequestSpecs.adminSpec;
import static specs.RequestSpecs.userSpec;
import static specs.ResponseSpecs.createdSpec;

public class AccountsSteps {
    public static AccountModel createAccount(CreateUserRequest userRequest) {
        return new CrudRequesterAsModel<AccountModel>(userSpec(userRequest), createdSpec(), CREATE_ACCOUNT)
                .post();
    }
}
