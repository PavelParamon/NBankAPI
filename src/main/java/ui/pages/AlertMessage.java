package ui.pages;

import lombok.Getter;

@Getter
public enum AlertMessage {
    USER_CREATED_SUCCESSFULLY("✅ User created successfully!"),
    USER_MUST_BE_BETWEEN_3_15_CHARACTERS ("Username must be between 3 and 15 characters"),
    NEW_ACCOUNT_CREATED("New Account Created! Account Number: %s"),
    DEPOSIT_SUCCESSFULLY("Successfully deposited $%s to account %s"),
    DEPOSIT_ERROR("Please deposit less or equal to 5000$"),
    NAME_UPDATE_SUCCESSFULLY("Name updated successfully"),
    NAME_UPDATE_ERROR("Name must contain two words with letters only"),
    TRANSFER_SUCCESSFULLY("Successfully transferred $%s to account %s"),
    TRANSFER_ERROR("Invalid transfer: insufficient funds or invalid accounts"),
    REPEAT_TRANSFER_SUCCESSFULLY("Transfer of $%s successful from Account %s to %s");


    private final String message;
    AlertMessage(String message) {
        this.message = message;
    }
}
