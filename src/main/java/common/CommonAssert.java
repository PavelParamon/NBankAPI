package common;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import org.hamcrest.Matchers;

import java.util.Collection;

import static org.assertj.core.api.Assertions.assertThat;

public abstract class CommonAssert {
    public static void assertResponseBodyIsEqual(ValidatableResponse response, String expectedText) {
        response.body(Matchers.containsString(expectedText));
    }

    @Step("{description}")
    public static <T> void assertIsEqualTo(T expected, String description, T actual) {
        assertThat(expected).isEqualTo(actual);
    }

    @Step("{description}")
    public static <T> void assertIsNotEqual(T expected, String description, T actual) {
        assertThat(expected).isNotEqualTo(actual);
    }

    @Step("{description}")
    public static void assertHasSize(String description, Collection<?> collection, int size) {
        assertThat(collection).hasSize(size);
    }

    @Step("{description}")
    public static void assertIsNull(String description, Object object) {
        assertThat(object).isNull();
    }

    @Step("{description}")
    public static void assertIsNotNull(String description, Object object) {
        assertThat(object).isNotNull();
    }

    @Step("{description}")
    public static void assertIsContains(String expected, String description, String actual) {
        assertThat(expected).contains(actual);
    }
}
