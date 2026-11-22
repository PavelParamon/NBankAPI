package ui.pages;

import api.configs.Config;
import api.dto.admin.CreateUserRequest;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.Selectors;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import common.storage.UserContext;
import org.openqa.selenium.Alert;
import ui.elements.BaseElement;

import java.util.List;
import java.util.function.Function;

import static com.codeborne.selenide.Selenide.*;
import static common.CommonAssert.assertIsContains;

public abstract class BasePage<T extends BasePage> {
    private static final String SET_AUTH_TOKEN_JS = "localStorage.setItem('authToken', arguments[0]);";
    protected final SelenideElement userInput = $(Selectors.byAttribute("placeholder", "Username"));
    protected final SelenideElement passwordInput = $(Selectors.byAttribute("placeholder", "Password"));

    protected abstract String url();

    public T open() {
        return Selenide.open(url(), (Class<? extends T>) this.getClass());
    }

    public <P extends BasePage> P getPage(Class<P> pageClass) {
        return Selenide.page(pageClass);
    }

    public T checkAlertMessageAndAccept(String message) {
        Alert alert = switchTo().alert();
        assertIsContains(alert.getText(), "", message);
        alert.accept();
        return (T) this;
    }

    public static void auth(CreateUserRequest createUserRequest) {
        Selenide.open("/");
        executeJavaScript(SET_AUTH_TOKEN_JS, UserContext.getToken(createUserRequest));
    }

    public static void authAsAdmin() {
        Selenide.open("/");
        executeJavaScript(SET_AUTH_TOKEN_JS, Config.getProperty("admin.token"));
    }

    public <T extends BaseElement> List<T> generatePageElement(ElementsCollection elementsCollection, Function<SelenideElement, T> constructor){
        return elementsCollection.stream().map(constructor).toList();
    }
}
