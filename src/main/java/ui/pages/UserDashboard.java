package ui.pages;

import com.codeborne.selenide.Selectors;
import com.codeborne.selenide.SelenideElement;
import lombok.Getter;

import static com.codeborne.selenide.Selenide.$;

@Getter
public class UserDashboard extends BasePage<UserDashboard> {

    private final SelenideElement welcomeText = $(Selectors.byClassName("welcome-text"));
    private final SelenideElement createNewAccountBtn = $(Selectors.withText("Create New Account"));

    @Override
    protected String url() {
        return "/dashboard";
    }

    public UserDashboard createNewAccount() {
        createNewAccountBtn.click();
        return this;
    }
}
