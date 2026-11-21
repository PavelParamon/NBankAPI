package tests.ui;

import com.codeborne.selenide.*;
import dto.account.customer.ProfileModel;
import dto.admin.CreateUserRequest;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import utils.RandomModelGenerator;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import static assertions.CommonAssert.assertIsEqualTo;
import static assertions.CommonAssert.assertIsNull;
import static assertions.ModelsAssert.assertThatModels;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.switchTo;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static steps.AdminSteps.getAllUsers;

public class CreateUserTest {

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
    public void adminCanCreateUserTest() {

        CreateUserRequest admin = CreateUserRequest.builder()
                .username("admin")
                .password("admin")
                .build();
        Selenide.open("/login");

        $(Selectors.byAttribute("placeholder", "Username")).setValue(admin.getUsername());
        $(Selectors.byAttribute("placeholder", "Password")).setValue(admin.getPassword());
        $(Selectors.byXpath("//button[text()='Login']")).click();

        $(Selectors.byText("Admin Panel")).shouldBe(Condition.visible);

        CreateUserRequest newUser = RandomModelGenerator.generate(CreateUserRequest.class);
        $(Selectors.byAttribute("placeholder", "Username")).setValue(newUser.getUsername());
        $(Selectors.byAttribute("placeholder", "Password")).setValue(newUser.getPassword());
        $(Selectors.byXpath("//button[text()='Add User']")).click();

        Alert alert = switchTo().alert();
        assertEquals(alert.getText(), "✅ User created successfully!");
        alert.accept();

        //$(Selectors.byText("All Users")).parent().find(By.xpath(".//*[contains(text(), '%s')]".formatted(newUser.getUsername()))).shouldBe(Condition.visible);
        $(Selectors.byText("All Users")).parent().findAll("li").findBy(Condition.exactText(newUser.getUsername() + "\nUSER")).shouldBe(Condition.visible);

        List<ProfileModel> profiles = getAllUsers();

        ProfileModel profileFirstUser = profiles.stream()
                .filter(profileModel -> Objects.equals(profileModel.getUsername(), newUser.getUsername()))
                .findFirst().orElseThrow();
        assertThatModels(profileFirstUser, newUser).isEqual();
    }

    @Test
    public void adminCanNotCreateUserTest() {

        CreateUserRequest admin = CreateUserRequest.builder()
                .username("admin")
                .password("admin")
                .build();
        Selenide.open("/login");

        $(Selectors.byAttribute("placeholder", "Username")).setValue(admin.getUsername());
        $(Selectors.byAttribute("placeholder", "Password")).setValue(admin.getPassword());
        $(Selectors.byXpath("//button[text()='Login']")).click();

        $(Selectors.byText("Admin Panel")).shouldBe(Condition.visible);

        CreateUserRequest newUser = RandomModelGenerator.generate(CreateUserRequest.class);
        newUser.setUsername("a");
        $(Selectors.byAttribute("placeholder", "Username")).setValue(newUser.getUsername());
        $(Selectors.byAttribute("placeholder", "Password")).setValue(newUser.getPassword());
        $(Selectors.byXpath("//button[text()='Add User']")).click();

        Alert alert = switchTo().alert();
        assertThat(alert.getText()).contains("Username must be between 3 and 15 characters");
        alert.accept();

        //$(Selectors.byText("All Users")).parent().find(By.xpath(".//*[contains(text(), '%s')]".formatted(newUser.getUsername()))).shouldBe(Condition.visible);
        $(Selectors.byText("All Users")).parent().findAll("li").findBy(Condition.exactText(newUser.getUsername() + "\nUSER")).shouldNotBe(Condition.exist);

        List<ProfileModel> profiles = getAllUsers();

        boolean notExistUSer = profiles.stream()
                .filter(profileModel -> Objects.equals(profileModel.getUsername(), newUser.getUsername()))
                .findFirst().isEmpty();
        assertIsEqualTo(notExistUSer, "", true);
    }
}
