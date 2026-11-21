package api.steps;

import api.dto.account.AccountModel;
import api.dto.account.customer.ProfileModel;
import api.dto.account.customer.ProfileUpdateRequest;
import api.dto.account.customer.ProfileUpdateResponse;
import api.requests.requesters.CrudRequesterAsModel;

import java.util.List;

import static api.requests.endpoints.Endpoints.*;
import static api.specs.RequestSpecs.userSpec;
import static api.specs.ResponseSpecs.successSpec;

public abstract class CustomerSteps {
    public static List<AccountModel> getAllAccounts() {
        return new CrudRequesterAsModel<List<AccountModel>>(CUSTOMER_GET_ACCOUNTS, userSpec(), successSpec())
                .get();
    }

    public static ProfileModel getProfile() {
        return new CrudRequesterAsModel<ProfileModel>(GET_PROFILE, userSpec(), successSpec())
                .get();
    }

    public static ProfileUpdateResponse updateProfile(ProfileUpdateRequest request) {
        return new CrudRequesterAsModel<ProfileUpdateResponse>(UPD_PROFILE, userSpec(), successSpec())
                .update(request);
    }
}
