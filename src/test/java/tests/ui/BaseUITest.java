package tests.ui;

import api.configs.Config;
import api.dto.admin.CreateUserRequest;
import api.dto.login.LoginUserRequest;
import api.requests.requesters.CrudRequesterAsResponse;
import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selenide;
import org.junit.jupiter.api.BeforeAll;
import tests.api.BaseTest;

import java.util.Map;

import static api.requests.endpoints.Endpoints.LOGIN;
import static api.specs.RequestSpecs.unauthSpec;
import static api.specs.ResponseSpecs.successSpec;
import static com.codeborne.selenide.Selenide.executeJavaScript;

public class BaseUITest extends BaseTest {

    @BeforeAll
    public static void setupSelenoid() {
        Configuration.remote = Config.getProperty("ui.remote");
        Configuration.baseUrl = Config.getProperty("ui.baseUrl");
        Configuration.browserSize = Config.getProperty("ui.browserSize");
        Configuration.browser = Config.getProperty("ui.browser");

        Configuration.browserCapabilities.setCapability("selenoid:options", Map.of(
                "enableVNC", true, "enableLog", true
        ));

    }

    public void auth(String username, String password) {
        Selenide.open("/");
        LoginUserRequest loginUserRequest = LoginUserRequest.builder()
                .username(username)
                .password(password)
                .build();

        String token = new CrudRequesterAsResponse(LOGIN, unauthSpec(), successSpec())
                .post(loginUserRequest).extract().header("Authorization");

        executeJavaScript("localStorage.setItem('authToken', arguments[0]);", token);
    }

    public void auth(CreateUserRequest createUserRequest) {
        auth(createUserRequest.getUsername(), createUserRequest.getPassword());
    }
}
