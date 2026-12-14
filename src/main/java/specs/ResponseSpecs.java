package specs;

import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.specification.ResponseSpecification;
import org.apache.http.HttpStatus;
import org.hamcrest.Matchers;

import static org.apache.http.HttpHeaders.AUTHORIZATION;

public class ResponseSpecs {
    private ResponseSpecs() {
    }

    private static ResponseSpecBuilder defaultResponseBuilder() {
        return new ResponseSpecBuilder();
    }

    public static ResponseSpecification createdSpec() {
        return defaultResponseBuilder()
                .expectStatusCode(HttpStatus.SC_CREATED)
                .build();
    }

    public static ResponseSpecification successSpec() {
        return defaultResponseBuilder()
                .expectStatusCode(HttpStatus.SC_OK)
                .build();
    }

    public static ResponseSpecification badRequestSpec(String errorKey, String[] errorMessage) {
        return defaultResponseBuilder()
                .expectStatusCode(HttpStatus.SC_BAD_REQUEST)
                .expectBody(errorKey, Matchers.containsInAnyOrder(errorMessage))
                .build();
    }

    public static ResponseSpecification badRequestSpec(String error) {
        return defaultResponseBuilder()
                .expectStatusCode(HttpStatus.SC_BAD_REQUEST)
                .expectBody(Matchers.containsString(error))
                .build();
    }

    public static ResponseSpecification unAuthSpec(String errorKey, String errorMessage) {
        return defaultResponseBuilder()
                .expectStatusCode(HttpStatus.SC_UNAUTHORIZED)
                .expectBody(errorKey, Matchers.equalTo(errorMessage))
                .expectHeader(AUTHORIZATION, Matchers.emptyOrNullString())
                .build();
    }

    public static ResponseSpecification unAuthSpec() {
        return defaultResponseBuilder()
                .expectStatusCode(HttpStatus.SC_UNAUTHORIZED)
                .expectHeader(AUTHORIZATION, Matchers.emptyOrNullString())
                .build();
    }

    public static ResponseSpecification forbiddenSpec(String errorMessage) {
        return defaultResponseBuilder()
                .expectStatusCode(HttpStatus.SC_FORBIDDEN)
                .expectBody(Matchers.containsString(errorMessage))
                .build();
    }

    public static ResponseSpecification notFoundSpec(String error) {
        return defaultResponseBuilder()
                .expectStatusCode(HttpStatus.SC_NOT_FOUND)
                .expectBody(Matchers.containsString(error))
                .build();
    }

}
