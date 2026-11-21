package tests.ui;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selectors;
import com.codeborne.selenide.Selenide;
import dto.admin.CreateUserRequest;
import dto.admin.CreateUserResponse;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import utils.RandomModelGenerator;

import java.util.Map;

import static com.codeborne.selenide.Selenide.$;
import static steps.AdminSteps.createUser;

public class LoginUserTest {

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
    public void adminCanLoginWithCorrectDateTest() {

        CreateUserRequest admin = CreateUserRequest.builder()
                .username("admin")
                .password("admin")
                .build();
        Selenide.open("/login");

        $(Selectors.byAttribute("placeholder", "Username")).setValue(admin.getUsername());
        $(Selectors.byAttribute("placeholder", "Password")).setValue(admin.getPassword());
        $(Selectors.byXpath("//button[text()='Login']")).click();

        $(Selectors.byText("Admin Panel")).shouldBe(Condition.visible);

    }

    @Test
    public void userCanLoginWithCorrectDateTest() {

        CreateUserRequest createUserRequest = RandomModelGenerator.generate(CreateUserRequest.class);
        createUser(createUserRequest);
        Selenide.open("/login");

        $(Selectors.byAttribute("placeholder", "Username")).setValue(createUserRequest.getUsername());
        $(Selectors.byAttribute("placeholder", "Password")).setValue(createUserRequest.getPassword());
        $(Selectors.byXpath("//button[text()='Login']")).click();

        $(Selectors.byClassName("welcome-text")).shouldBe(Condition.visible).shouldBe(Condition.text("Welcome, noname!"));

    }
}
