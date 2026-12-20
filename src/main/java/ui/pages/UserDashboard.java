package ui.pages;

import api.configs.Config;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selectors;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;

import static com.codeborne.selenide.Selenide.$;

@Getter
public class UserDashboard extends BasePage<UserDashboard> {
    public static final String WELCOME_TEXT = "Welcome, %s!";

    private final SelenideElement welcomeText = $(Selectors.byClassName("welcome-text"));
    private final SelenideElement createNewAccountBtn = $(Selectors.withText("Create New Account"));
    private final SelenideElement depositBtn = $(Selectors.withText("Deposit Money"));
    private final SelenideElement transferBtn = $(Selectors.withText("Make a Transfer"));

    @Override
    protected String url() {
        return "/dashboard";
    }

    @Step("UI: Создать новый аккаунт")
    public UserDashboard createNewAccount() {
        createNewAccountBtn.click();
        return this;
    }

    @Step("UI: Клик по Deposit Money")
    public DepositPage goToDepositMoney() {
        depositBtn.click();
        return new DepositPage();
    }

    @Step("UI: Клик по Make a Transfer")
    public TransferPage goToTransferMoney() {
        transferBtn.click();
        return new TransferPage();
    }

    @Step("UI: Проверить дефолтное имя пользователя")
    public UserDashboard verifyWelcomeTextAsDefaultName() {
        welcomeText.shouldBe(Condition.visible)
                   .shouldHave(Condition.text(WELCOME_TEXT.formatted(Config.getProperty("user.name.default"))));
        return new UserDashboard();
    }
}
