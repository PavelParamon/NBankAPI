package tests;

import dto.UserRole;
import dto.models.AccountModel;
import dto.request.CreateUserRequest;
import io.restassured.common.mapper.TypeRef;
import org.junit.jupiter.api.Test;
import requests.account.AccountCreateRequestor;
import requests.admin.AdminCreateUserRequestor;
import requests.customer.GetUserAccountRequestor;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static specs.RequestSpecs.adminSpec;
import static specs.RequestSpecs.userSpec;
import static specs.ResponseSpecs.createdSpec;
import static specs.ResponseSpecs.successSpec;
import static utils.RandomData.getRandomPassword;
import static utils.RandomData.getRandomUsername;

public class CreateAccountTest extends BaseTest {

    @Test
    public void createAccountTest() {
        CreateUserRequest createUserRequest = CreateUserRequest.builder()
                .username(getRandomUsername())
                .password(getRandomPassword())
                .role(UserRole.USER.name())
                .build();

        String token = new AdminCreateUserRequestor(adminSpec(), createdSpec())
                .request(createUserRequest)
                .extract().header("Authorization");

        AccountModel createAccountResponse = new AccountCreateRequestor(userSpec(token), createdSpec())
                .request(null)
                .extract().as(AccountModel.class);

        softly.assertThat(createAccountResponse.getId()).isNotNull();
        softly.assertThat(createAccountResponse.getAccountNumber()).isNotNull();
        softly.assertThat(createAccountResponse.getBalance()).isEqualTo(0.0F);
        softly.assertThat(createAccountResponse.getTransactions()).isEmpty();

        List<AccountModel> accounts = new GetUserAccountRequestor(userSpec(token), successSpec())
                .request(null)
                .extract().as(new TypeRef<>() {
                });
        assertThat(accounts).isNotEmpty();

        softly.assertThat(accounts.getFirst().getId()).isEqualTo(createAccountResponse.getId());
        softly.assertThat(accounts.getFirst().getAccountNumber()).isEqualTo(createAccountResponse.getAccountNumber());
        softly.assertThat(accounts.getFirst().getBalance()).isEqualTo(createAccountResponse.getBalance());
        softly.assertThat(accounts.getFirst().getTransactions()).isEqualTo(createAccountResponse.getTransactions());
    }
}
