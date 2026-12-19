package api.utils.constants;

import lombok.Getter;

@Getter
public enum ErrorConstants {
    UNAUTHORIZED_ACCESS("Unauthorized access to account"),
    DO_NOT_HAVE_PERMISSION("You do not have permission to access this account"),
    INVALID_TRANSFER("Invalid transfer: insufficient funds or invalid accounts"),
    USER_ALREADY_EXIST("Error: Username '%s' already exists."),
    USER_DELETED_SUCCESSFULLY("User with ID %s deleted successfully."),
    USER_NOT_FOUND("Error: User with ID %s not found."),
    INVALID_CRED("error", "Invalid username or password"),
    PROFILE_UPD_SUCCESSFULLY("Profile updated successfully"),
    SERVER_ERROR_FRAUD("Unexpected error during fraud check: 500 Server Error");

    private final String message;
    private final String errorKey;

    ErrorConstants(String message) {
        this.errorKey = "";
        this.message = message;
    }

    ErrorConstants(String errorKey, String message) {
        this.errorKey = errorKey;
        this.message = message;
    }
}
