package ui.pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.Selectors;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import ui.elements.TransactionElement;

import java.util.List;

import static com.codeborne.selenide.CollectionCondition.sizeGreaterThan;
import static com.codeborne.selenide.Selenide.$;

public class TransferPage extends BasePage<TransferPage> {
    private final SelenideElement yourAccountInput =
        $(Selectors.byClassName("account-selector"));
    private final SelenideElement recipientNameInput =
        $(Selectors.byPlaceholder("Enter recipient name"));
    private final SelenideElement recipientAccountNumberInput =
        $(Selectors.byPlaceholder("Enter recipient account number"));
    private final SelenideElement amountInput =
        $(Selectors.byPlaceholder("Enter amount"));
    private final SelenideElement confirmCheckbox =
        $(Selectors.byId("confirmCheck"));
    private final SelenideElement sendTransferBtn =
        $(Selectors.withText("Send Transfer"));

    private final SelenideElement transferAgainBtn =
        $(Selectors.withText("Transfer Again"));

    private final SelenideElement selectorAccountForRepeat =
        $(Selectors.byClassName("modal-dialog")).$(Selectors.byTagName("select"));


    @Override
    protected String url() {
        return "/transfer";
    }

    @Step("UI: Выполнить transfer с fromAccountNumber: {0} на forAccountNumber: {2} на сумму: {3}")
    public TransferPage transferAmount(String fromAccountNumber, String forUserName,
                                       String forAccountNumber, String amount) {
        yourAccountInput.selectOptionContainingText(fromAccountNumber);
        recipientNameInput.setValue(forUserName);
        recipientAccountNumberInput.setValue(forAccountNumber);
        amountInput.setValue(amount);
        confirmCheckbox.setSelected(true);
        sendTransferBtn.click();
        return this;
    }

    @Step("UI: Клик по кнопке Transfer Again")
    public TransferPage clickTransferAgain() {
        transferAgainBtn.click();
        return this;
    }

    @Step("UI: Получить все трансферы")
    public List<TransactionElement> getAllTransaction() {
        ElementsCollection elementsCollection =
            $(Selectors.byXpath("//*[contains(text(), 'Matching Transactions')]/following-sibling::ul"))
                .findAll("li")
                .shouldBe(sizeGreaterThan(0));
        return generatePageElement(elementsCollection, TransactionElement::new);
    }

    @Step("UI: Повторить трансфер")
    public TransferPage repeatTransfer(String accountNumber) {
        selectorAccountForRepeat.selectOptionContainingText(accountNumber);
        confirmCheckbox.setSelected(true);
        sendTransferBtn.click();
        return this;
    }
}
