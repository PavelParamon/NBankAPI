package ui.pages;

import api.dto.admin.CreateUserRequest;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.Selectors;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;
import ui.elements.UserBadge;

import java.util.List;

import static com.codeborne.selenide.Selenide.$;

@Getter
public class AdminPanel extends BasePage<AdminPanel> {
    private final SelenideElement adminPanelText = $(Selectors.byText("Admin Panel"));
    private final SelenideElement addUserButton = $(Selectors.byXpath("//button[text()='Add User']"));

    @Override
    public String url() {
        return "/admin";
    }

    @Step("UI: Создать нового пользователя")
    public AdminPanel createNewUser(CreateUserRequest newUser) {
        userInput.setValue(newUser.getUsername());
        passwordInput.setValue(newUser.getPassword());
        addUserButton.click();
        return this;
    }

    private ElementsCollection getUserElements() {
        return $(Selectors.byText("All Users"))
            .parent()
            .findAll("li");
    }

    @Step("UI: Проверка отображения пользователя: {0}")
    public AdminPanel checkUserIsDisplayed(String username) {
        getUserElements()
            .findBy(Condition.text(username))
            .shouldBe(Condition.visible);

        return this;
    }

    @Step("UI: Получить всех пользователей на странице")
    public List<UserBadge> getAllUsers() {
        return generatePageElement(getUserElements(), UserBadge::new);
    }
}
