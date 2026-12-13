package api.specs;

import api.configs.Config;
import api.dto.admin.CreateUserRequest;
import api.dto.admin.CreateUserResponse;
import common.storage.UserContext;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

import java.util.List;

import static org.apache.http.HttpHeaders.AUTHORIZATION;

public class RequestSpecs {
    private RequestSpecs() {
    }

    private static RequestSpecBuilder defaultRequestSpec() {
        return new RequestSpecBuilder()
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addFilters(
                        List.of(new RequestLoggingFilter(),
                                new ResponseLoggingFilter()))
                .setBaseUri(Config.getProperty("api.base.url") + Config.getProperty("apiVersion"));
    }

    public static RequestSpecification unauthSpec() {
        return defaultRequestSpec().build();
    }

    public static RequestSpecification adminSpec() {
        return defaultRequestSpec()
                .addHeader(AUTHORIZATION, Config.getProperty("admin.token"))
                .build();
    }

    public static RequestSpecification userSpec(CreateUserResponse user) {
        if (UserContext.getToken(user).isEmpty()) {
            throw new IllegalStateException("User is not authenticated. Authentication token is missing.");
        } else
            return defaultRequestSpec()
                    .addHeader(AUTHORIZATION, UserContext.getToken(user))
                    .build();
    }
}
