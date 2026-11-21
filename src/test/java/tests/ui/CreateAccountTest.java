package tests.ui;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selectors;
import com.codeborne.selenide.Selenide;
import api.dto.account.AccountModel;
import api.dto.admin.CreateUserRequest;
import api.dto.login.LoginUserRequest;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Alert;
import api.requests.requesters.CrudRequesterAsResponse;
import api.utils.RandomModelGenerator;

import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import static api.assertions.CommonAssert.assertHasSize;
import static api.assertions.CommonAssert.assertIsEqualTo;
import static com.codeborne.selenide.Selenide.*;
import static org.assertj.core.api.Assertions.assertThat;
import static api.requests.endpoints.Endpoints.LOGIN;
import static api.specs.RequestSpecs.unauthSpec;
import static api.specs.ResponseSpecs.successSpec;
import static api.steps.AdminSteps.createUser;
import static api.steps.AuthSteps.login;
import static api.steps.CustomerSteps.getAllAccounts;

public class CreateAccountTest {

    @BeforeAll
    public static void setupSelenoid() {
        Configuration.remote = "http://localhost:4444/wd/hub";
        Configuration.baseUrl = "http://172.30.112.1:3000";
        Configuration.browserSize = "1920x1080";
        Configuration.browser = "chrome";

        Configuration.browserCapabilities.setCapability("selenoid:options", Map.of(
                "enableVNC", true, "enableLog", true
        ));

    }

    @Test
    public void userCanCreateAccountTest() {
        CreateUserRequest createUserRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        createUser(createUserRequest);

        LoginUserRequest loginUserRequest = LoginUserRequest.builder()
                .username(createUserRequest.getUsername())
                .password(createUserRequest.getPassword())
                .build();

        String token = new CrudRequesterAsResponse(LOGIN, unauthSpec(), successSpec())
                .post(loginUserRequest).extract().header("Authorization");

        Selenide.open("/login");
        executeJavaScript("localStorage.setItem('authToken', arguments[0]);", token);

        Selenide.open("/dashboard");
        $(Selectors.withText("Create New Account")).click();

        Alert alert = switchTo().alert();

        assertThat(alert.getText()).contains("New Account Created! Account Number:");

        String createdAccountNumber = Pattern.compile("Account Number: (\\w+)")
                .matcher(alert.getText())
                .results()
                .findFirst()
                .map(match -> match.group(1))
                .orElseThrow(() -> new AssertionError("Account Number not found"));

        alert.accept();

        login(createUserRequest);
        List<AccountModel> accounts = getAllAccounts();
        assertHasSize("", accounts, 1);
        AccountModel account = accounts.getFirst();
        assertIsEqualTo(account.getAccountNumber(), "", createdAccountNumber);
        assertIsEqualTo(account.getBalance(), "", 0f);
    }
}
