package ui.pages;

import api.configs.Config;
import api.dto.admin.CreateUserResponse;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.Selectors;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import common.storage.UserContext;
import io.qameta.allure.Step;
import org.openqa.selenium.Alert;
import ui.elements.BaseElement;

import java.util.List;
import java.util.function.Function;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.executeJavaScript;
import static com.codeborne.selenide.Selenide.switchTo;
import static common.CommonAssert.assertIsContains;

public abstract class BasePage<T extends BasePage> {
    private static final String SET_AUTH_TOKEN_JS = "localStorage.setItem('authToken', arguments[0]);";
    private static final String LOCAL_STORAGE_CLEAR_JS = "localStorage.clear();";
    private static final String SESSION_STORAGE_CLEAR_JS = "sessionStorage.clear();";
    protected final SelenideElement userInput = $(Selectors.byPlaceholder("Username"));
    protected final SelenideElement passwordInput = $(Selectors.byPlaceholder("Password"));
    protected final SelenideElement profileHeader = $(Selectors.byClassName("user-info"));

    public static void auth(CreateUserResponse createUserRequest) {
        Selenide.open("/");
        executeJavaScript(SET_AUTH_TOKEN_JS, UserContext.getToken(createUserRequest));
    }

    public static void authAsAdmin() {
        Selenide.open("/");
        executeJavaScript(SET_AUTH_TOKEN_JS, Config.getProperty("admin.token"));
    }

    public static void clearLocalStorage() {
        Selenide.open("/");
        executeJavaScript(LOCAL_STORAGE_CLEAR_JS);
        executeJavaScript(SESSION_STORAGE_CLEAR_JS);
    }

    protected abstract String url();

    public T open() {
        return Selenide.open(url(), (Class<? extends T>) this.getClass());
    }

    public <P extends BasePage> P getPage(Class<P> pageClass) {
        return Selenide.page(pageClass);
    }

    @Step("UI: Проверка alert содержит message: {0}")
    public T checkAlertMessageAndAccept(String message) {
        Alert alert = switchTo().alert();
        assertIsContains(alert.getText(), "", message);
        alert.accept();
        return (T) this;
    }

    public T acceptAlert() {
        Alert alert = switchTo().alert();
        alert.accept();
        return (T) this;
    }

    public <P extends BasePage> P auth(CreateUserResponse createUserRequest, Class<P> pageClass) {
        Selenide.open("/");
        executeJavaScript(SET_AUTH_TOKEN_JS, UserContext.getToken(createUserRequest));
        return getPage(pageClass);
    }

    public <T extends BaseElement> List<T> generatePageElement(ElementsCollection elementsCollection,
                                                               Function<SelenideElement, T> constructor) {
        return elementsCollection.stream().map(constructor).toList();
    }

    public ProfilePage openEditProfile() {
        profileHeader.click();
        return new ProfilePage();
    }
}
