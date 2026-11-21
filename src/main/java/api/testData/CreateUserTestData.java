package api.testData;

import api.dto.UserRole;
import org.junit.jupiter.params.provider.Arguments;

import java.util.stream.Stream;

public abstract class CreateUserTestData {
    public static Stream<Arguments> methodSourceForNegativeCreateUser() {
        return Stream.of(Arguments.of(
                        "   ", "Abc123%!", UserRole.USER.name(), "username",
                        new String[]{"Username cannot be blank", "Username must contain only letters, digits, dashes, underscores, and dots"}),
                Arguments.of(
                        "", "Abc123%!", UserRole.USER.name(), "username",
                        new String[]{"Username cannot be blank", "Username must contain only letters, digits, dashes, underscores, and dots", "Username must be between 3 and 15 characters"}),
                Arguments.of(
                        "ab", "Abc123%!", UserRole.USER.name(), "username",
                        new String[]{"Username must be between 3 and 15 characters"}),
                Arguments.of(
                        "123456789abcdefg", "Abc123%!", UserRole.USER.name(), "username",
                        new String[]{"Username must be between 3 and 15 characters"}),
                Arguments.of(
                        "abc%", "Abc123%!", UserRole.USER.name(), "username",
                        new String[]{"Username must contain only letters, digits, dashes, underscores, and dots"}),
                Arguments.of(
                        "abcd1", "", UserRole.USER.name(), "password",
                        new String[]{"Password cannot be blank", "Password must contain at least one digit, one lower case, one upper case, one special character, no spaces, and be at least 8 characters long"}),
                Arguments.of(
                        "abcd1", "1aA%123", UserRole.USER.name(), "password",
                        new String[]{"Password must contain at least one digit, one lower case, one upper case, one special character, no spaces, and be at least 8 characters long"}),
                Arguments.of(
                        "abcd1", "1aa%123a", UserRole.USER.name(), "password",
                        new String[]{"Password must contain at least one digit, one lower case, one upper case, one special character, no spaces, and be at least 8 characters long"}),
                Arguments.of(
                        "abcd1", "1AA%1231", UserRole.USER.name(), "password",
                        new String[]{"Password must contain at least one digit, one lower case, one upper case, one special character, no spaces, and be at least 8 characters long"}),
                Arguments.of(
                        "abcd1", "xAaA%hgA", UserRole.USER.name(), "password",
                        new String[]{"Password must contain at least one digit, one lower case, one upper case, one special character, no spaces, and be at least 8 characters long"}),
                Arguments.of(
                        "abcd1", "AaAs1hgA", UserRole.USER.name(), "password",
                        new String[]{"Password must contain at least one digit, one lower case, one upper case, one special character, no spaces, and be at least 8 characters long"}),
                Arguments.of(
                        "abcd1", "AaAs1hgA%", "user", "role",
                        new String[]{"Role must be either 'ADMIN' or 'USER'"}));
    }
}
