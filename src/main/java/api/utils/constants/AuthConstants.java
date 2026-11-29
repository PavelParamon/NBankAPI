package api.utils.constants;

import lombok.Getter;

@Getter
public enum AuthConstants {
    ADMIN("admin", "admin"),
    NOT_EXIST_USER("notExistName", "notExistPassword123");

    private final String username;
    private final String password;

    AuthConstants(String username, String password) {
        this.username = username;
        this.password = password;
    }
}
