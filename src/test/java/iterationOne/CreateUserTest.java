package iterationOne;

import io.restassured.RestAssured;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import org.apache.http.HttpStatus;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static io.restassured.RestAssured.given;

public class CreateUserTest {

    @BeforeAll
    public static void setupRestAssured() {
        RestAssured.filters(
                List.of(new RequestLoggingFilter(),
                        new ResponseLoggingFilter())
        );
    }

    @Test
    public void createUserTest() {
        String userName = "User_" + UUID.randomUUID().toString().substring(0, 10);
        String password = "Abc123%!";
        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Authorization", "Basic YWRtaW46YWRtaW4=")
                .body("""
                        {
                          "username": "%s",
                          "password": "%s",
                          "role": "USER"
                        }
                        """.formatted(userName, password))
                .post("http://localhost:4111/api/v1/admin/users")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_CREATED)
                .body("username", Matchers.equalTo(userName))
                .body("password", Matchers.not(Matchers.equalTo(password)))
                .body("role", Matchers.equalTo("USER"));
    }

    private static Stream<Arguments> methodSourceForNegativeCreateUser() {
        return Stream.of(Arguments.of(
                        "   ", "Abc123%!", "USER", "username",
                        new String[]{"Username cannot be blank", "Username must contain only letters, digits, dashes, underscores, and dots"}),
                Arguments.of(
                        "", "Abc123%!", "USER", "username",
                        new String[]{"Username cannot be blank", "Username must contain only letters, digits, dashes, underscores, and dots", "Username must be between 3 and 15 characters"}),
                Arguments.of(
                        "ab", "Abc123%!", "USER", "username",
                        new String[]{"Username must be between 3 and 15 characters"}),
                Arguments.of(
                        "123456789abcdefg", "Abc123%!", "USER", "username",
                        new String[]{"Username must be between 3 and 15 characters"}),
                Arguments.of(
                        "abc%", "Abc123%!", "USER", "username",
                        new String[]{"Username must contain only letters, digits, dashes, underscores, and dots"}),
                Arguments.of(
                        "abcd1", "", "USER", "password",
                        new String[]{"Password cannot be blank", "Password must contain at least one digit, one lower case, one upper case, one special character, no spaces, and be at least 8 characters long"}),
                Arguments.of(
                        "abcd1", "1aA%123", "USER", "password",
                        new String[]{"Password must contain at least one digit, one lower case, one upper case, one special character, no spaces, and be at least 8 characters long"}),
                Arguments.of(
                        "abcd1", "1aa%123a", "USER", "password",
                        new String[]{"Password must contain at least one digit, one lower case, one upper case, one special character, no spaces, and be at least 8 characters long"}),
                Arguments.of(
                        "abcd1", "1AA%1231", "USER", "password",
                        new String[]{"Password must contain at least one digit, one lower case, one upper case, one special character, no spaces, and be at least 8 characters long"}),
                Arguments.of(
                        "abcd1", "xAaA%hgA", "USER", "password",
                        new String[]{"Password must contain at least one digit, one lower case, one upper case, one special character, no spaces, and be at least 8 characters long"}),
                Arguments.of(
                        "abcd1", "AaAs1hgA", "USER", "password",
                        new String[]{"Password must contain at least one digit, one lower case, one upper case, one special character, no spaces, and be at least 8 characters long"}),
                Arguments.of(
                        "abcd1", "AaAs1hgA%", "user", "role",
                        new String[]{"Role must be either 'ADMIN' or 'USER'"}));
    }

    @ParameterizedTest
    @MethodSource("methodSourceForNegativeCreateUser")
    public void negativeCreateUserTest(String userName, String password, String role, String keyError, String[] errorMessage) {
        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Authorization", "Basic YWRtaW46YWRtaW4=")
                .body("""
                        {
                          "username": "%s",
                          "password": "%s",
                          "role": "%s"
                        }
                        """.formatted(userName, password, role))
                .post("http://localhost:4111/api/v1/admin/users")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_BAD_REQUEST)
                .body(keyError, Matchers.containsInAnyOrder(errorMessage));
    }

    @Test
    public void createDuplicateUserTest() {
        String userName = "User_" + UUID.randomUUID().toString().substring(0, 10);
        String password = "Abc123%!";
        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Authorization", "Basic YWRtaW46YWRtaW4=")
                .body("""
                        {
                          "username": "%s",
                          "password": "%s",
                          "role": "USER"
                        }
                        """.formatted(userName, password))
                .post("http://localhost:4111/api/v1/admin/users")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_CREATED);

        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Authorization", "Basic YWRtaW46YWRtaW4=")
                .body("""
                        {
                          "username": "%s",
                          "password": "%s",
                          "role": "USER"
                        }
                        """.formatted(userName, password))
                .post("http://localhost:4111/api/v1/admin/users")
                .then()
                .assertThat()
                .statusCode(HttpStatus.SC_BAD_REQUEST)
                .body(Matchers.containsString("Error: Username '%s' already exists.".formatted(userName)));

    }
}
