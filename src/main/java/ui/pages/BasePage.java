package ui.pages;

import com.codeborne.selenide.Selectors;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import org.openqa.selenium.Alert;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.switchTo;
import static common.CommonAssert.assertIsContains;
import static common.CommonAssert.assertIsEqualTo;
import static org.junit.jupiter.api.Assertions.assertEquals;

public abstract class BasePage<T extends BasePage> {
    protected final SelenideElement userInput = $(Selectors.byAttribute("placeholder", "Username"));
    protected final SelenideElement passwordInput = $(Selectors.byAttribute("placeholder", "Password"));

    protected abstract String url();

    public T open(){
        return Selenide.open(url(), (Class<? extends T>) this.getClass());
    }

    public <P extends BasePage> P getPage(Class<P> pageClass){
        return Selenide.page(pageClass);
    }

    public T checkAlertMessageAndAccept(String message){
        Alert alert = switchTo().alert();
        assertIsContains(alert.getText(), "", message);
        alert.accept();
        return (T) this;
    }
}
