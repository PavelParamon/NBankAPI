package ui.elements;

import com.codeborne.selenide.SelenideElement;
import lombok.Getter;

@Getter
public class UserBadge extends BaseElement {
    private final String username;
    private final String role;

    public UserBadge(SelenideElement element) {
        super(element);
        String[] userInfo = element.getText().split("\n");
        username = userInfo[0];
        role = userInfo[1];

    }
}
