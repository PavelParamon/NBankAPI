package steps;

import dto.models.AccountModel;
import dto.request.CreateUserRequest;
import requests.requesters.CrudRequesterAsModel;

import java.util.List;

import static requests.endpoints.Endpoints.CUSTOMER_GET_ACCOUNTS;
import static specs.RequestSpecs.userSpec;
import static specs.ResponseSpecs.successSpec;

public class CustomerSteps {
    public static List<AccountModel> getAllAccounts(CreateUserRequest request) {
        return new CrudRequesterAsModel<List<AccountModel>>(userSpec(request), successSpec(), CUSTOMER_GET_ACCOUNTS)
                .get();
    }
}
