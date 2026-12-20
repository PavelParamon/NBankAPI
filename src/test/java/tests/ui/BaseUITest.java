package tests.ui;

import api.configs.Config;
import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.logevents.SelenideLogger;
import common.extensions.AdminSessionExtension;
import common.extensions.BrowserMatchExtension;
import common.extensions.UserSessionExtensionUI;
import io.qameta.allure.selenide.AllureSelenide;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.extension.ExtendWith;
import tests.api.BaseTest;

import java.util.Map;

@ExtendWith(AdminSessionExtension.class)
@ExtendWith(UserSessionExtensionUI.class)
@ExtendWith(BrowserMatchExtension.class)
public class BaseUITest extends BaseTest {

    @BeforeAll
    public static void setupSelenoid() {
        Configuration.remote = Config.getProperty("selenoid.url");
        Configuration.baseUrl = Config.getProperty("uibaseurl");
        Configuration.browserSize = Config.getProperty("ui.browserSize");
        Configuration.browser = Config.getProperty("ui.browser");
        Configuration.timeout = Long.parseLong(Config.getProperty("ui.timeout"));
        Configuration.pollingInterval = Long.parseLong(Config.getProperty("ui.pollingInterval"));
        Configuration.timeout = 10000;
        SelenideLogger.addListener("AllureSelenide", new AllureSelenide());

        Configuration.browserCapabilities.setCapability("selenoid:options", Map.of(
            "enableVNC", true, "enableLog", true, "sessionTimeout", "20m"
        ));
    }
}
