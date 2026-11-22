package ui.pages;

import api.dto.admin.CreateUserRequest;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.Selectors;
import com.codeborne.selenide.SelenideElement;
import lombok.Getter;
import ui.elements.BaseElement;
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

    public AdminPanel createNewUser(CreateUserRequest newUser) {
        userInput.setValue(newUser.getUsername());
        passwordInput.setValue(newUser.getPassword());
        addUserButton.click();
        return this;
    }

    public List<UserBadge> getAllUsers() {
        ElementsCollection elementsCollection = $(Selectors.byText("All Users")).parent().findAll("li");
        return generatePageElement(elementsCollection, UserBadge::new);
    }
}
