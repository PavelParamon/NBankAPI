package ui.pages;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selectors;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Selenide.$;

public class ProfilePage extends BasePage<ProfilePage> {
    protected final SelenideElement editInput = $(Selectors.byPlaceholder("Enter new name"));
    protected final SelenideElement saveBtn = $(Selectors.withText("Save Changes"));

    @Override
    protected String url() {
        return "/edit-profile";
    }

    @Step("UI: Изменить username: {0}")
    public ProfilePage editProfile(String newName) {
        editInput.shouldBe(Condition.visible, Condition.enabled);
        editInput.click();
        editInput.clear();
        editInput.sendKeys(newName);
        editInput.shouldHave(Condition.value(newName));
        saveBtn.click();
        return this;
    }
}
