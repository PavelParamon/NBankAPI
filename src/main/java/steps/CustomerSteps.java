package steps;

import dto.account.AccountModel;
import dto.account.customer.ProfileModel;
import dto.account.customer.ProfileUpdateRequest;
import dto.account.customer.ProfileUpdateResponse;
import requests.requesters.CrudRequesterAsModel;

import java.util.List;

import static requests.endpoints.Endpoints.*;
import static specs.RequestSpecs.userSpec;
import static specs.ResponseSpecs.successSpec;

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
