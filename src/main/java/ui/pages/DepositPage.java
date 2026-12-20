package ui.pages;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selectors;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Selenide.$;

public class DepositPage extends BasePage<DepositPage> {
    private final SelenideElement balanceInput = $(Selectors.byPlaceholder("Enter amount"));
    private final SelenideElement selectAccount = $(Selectors.byClassName("account-selector"));
    private final SelenideElement depositBtn = $(Selectors.withTagAndText("button", "Deposit"));

    @Override
    protected String url() {
        return "/deposit";
    }

    @Step("UI: Выполнить депозит: {1} на accountNumber: {0}")
    public DepositPage depositMoney(String accountNumber, String deposit) {
        selectAccount.selectOptionContainingText(accountNumber);
        balanceInput.setValue(deposit);
        depositBtn.click();
        return this;
    }

    @Step("UI: Проверить депозит: {1} на accountNumber: {0}")
    public DepositPage verifyBalanceOnAccount(String accountNumber, String deposit) {
        selectAccount.getOptions().findBy(Condition.text(accountNumber))
                     .shouldHave(Condition.text(deposit));
        return this;
    }
}
