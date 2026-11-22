package ui.elements;

import com.codeborne.selenide.Selectors;
import com.codeborne.selenide.SelenideElement;
import lombok.Getter;
import ui.pages.TransferPage;

public class TransactionElement extends BaseElement {
    private SelenideElement repeatBtn;
    @Getter
    private String transactionType;

    public TransactionElement(SelenideElement element) {
        super(element);
        transactionType = element
                .getText()
                .split(" - ")[0];
        repeatBtn = element.$(Selectors.withText("Repeat"));
    }

    public TransferPage clickRepeatBtn() {
        repeatBtn.click();
        return new TransferPage();
    }

}
