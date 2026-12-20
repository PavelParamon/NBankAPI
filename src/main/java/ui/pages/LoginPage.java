package ui.pages;

import com.codeborne.selenide.Selectors;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Selenide.$;

public class LoginPage extends BasePage<LoginPage> {
    private final SelenideElement buttonLogin = $(Selectors.byXpath("//button[text()='Login']"));

    @Override
    public String url() {
        return "/login";
    }

    @Step("UI: Выполнить логин username: {0}")
    public LoginPage login(String userName, String password) {
        userInput.setValue(userName);
        passwordInput.setValue(password);
        buttonLogin.click();
        return this;
    }
}
