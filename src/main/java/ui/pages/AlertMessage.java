package ui.pages;

import lombok.Getter;

@Getter
public enum AlertMessage {
    USER_CREATED_SUCCESSFULLY("✅ User created successfully!"),
    USER_MUST_BE_BETWEEN_3_15_CHARACTERS ("Username must be between 3 and 15 characters"),
    NEW_ACCOUNT_CREATED("New Account Created! Account Number: %s");


    private final String message;
    AlertMessage(String message) {
        this.message = message;
    }
}
