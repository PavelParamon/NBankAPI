package api.steps.api;

import api.dto.account.AccountModel;
import api.dto.account.customer.ProfileModel;
import api.dto.account.customer.ProfileUpdateRequest;
import api.dto.account.customer.ProfileUpdateResponse;
import api.dto.admin.CreateUserResponse;
import api.requests.requesters.CrudRequesterAsModel;
import io.qameta.allure.Step;

import java.util.List;

import static api.requests.endpoints.Endpoints.CUSTOMER_GET_ACCOUNTS;
import static api.requests.endpoints.Endpoints.GET_PROFILE;
import static api.requests.endpoints.Endpoints.UPD_PROFILE;
import static api.specs.RequestSpecs.userSpec;
import static api.specs.ResponseSpecs.successSpec;
import static java.util.concurrent.TimeUnit.MILLISECONDS;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.awaitility.Awaitility.await;

public abstract class CustomerSteps {
    public static List<AccountModel> getAllAccounts(CreateUserResponse user) {
        return new CrudRequesterAsModel<List<AccountModel>>(CUSTOMER_GET_ACCOUNTS, userSpec(user), successSpec())
            .get();
    }

    public static ProfileModel getProfile(CreateUserResponse user) {
        return new CrudRequesterAsModel<ProfileModel>(GET_PROFILE, userSpec(user), successSpec())
            .get();
    }

    public static ProfileUpdateResponse updateProfile(CreateUserResponse user, String newName) {
        ProfileUpdateRequest profileUpdateRequest = ProfileUpdateRequest.builder()
                                                                        .name(newName)
                                                                        .build();

        return new CrudRequesterAsModel<ProfileUpdateResponse>(UPD_PROFILE, userSpec(user), successSpec())
            .update(profileUpdateRequest);
    }

    @Step("Ожидание создания аккаунта у пользователя")
    public static AccountModel waitForAccount(CreateUserResponse user) {
        return await()
            .pollInSameThread()
            .atMost(10, SECONDS)
            .pollInterval(100, MILLISECONDS)
            .until(
                () -> getAllAccounts(user),
                accounts -> !accounts.isEmpty()
            )
            .getFirst();
    }
}
