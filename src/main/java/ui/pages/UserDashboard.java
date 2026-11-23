package ui.pages;

import api.configs.Config;
import api.dto.account.AccountModel;
import api.dto.admin.CreateUserRequest;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selectors;
import com.codeborne.selenide.SelenideElement;
import common.storage.UserContext;
import lombok.Getter;
import org.openqa.selenium.Alert;

import java.util.List;

import static api.assertions.ConstantsAsserts.*;
import static api.assertions.ConstantsAsserts.BALANCE;
import static api.steps.CustomerSteps.getAllAccounts;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.switchTo;
import static common.CommonAssert.*;
import static ui.pages.AlertMessage.NEW_ACCOUNT_CREATED;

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

    public UserDashboard createNewAccount() {
        createNewAccountBtn.click();
        return this;
    }

    public DepositPage goToDepositMoney() {
        depositBtn.click();
        return new DepositPage();
    }

    public TransferPage goToTransferMoney() {
        transferBtn.click();
        return new TransferPage();
    }

    public UserDashboard verifyWelcomeTextAsDefaultName() {
        welcomeText.shouldBe(Condition.visible).shouldHave(Condition.text(WELCOME_TEXT.formatted(Config.getProperty("user.name.default"))));
        return new UserDashboard();
    }
}
