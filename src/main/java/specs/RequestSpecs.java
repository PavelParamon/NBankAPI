package specs;

import configs.Config;
import dto.request.CreateUserRequest;
import dto.request.LoginUserRequest;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import requests.requesters.CrudRequesterAsResponse;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static requests.endpoints.Endpoints.LOGIN;
import static specs.ResponseSpecs.successSpec;

public class RequestSpecs {
    private static final Map<String, String> tokens = new HashMap<>(Map.of("admin", Config.getProperty("admin.token")));

    private RequestSpecs() {
    }

    private static RequestSpecBuilder defaultRequestSpec() {
        return new RequestSpecBuilder()
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addFilters(
                        List.of(new RequestLoggingFilter(),
                                new ResponseLoggingFilter()))
                .setBaseUri(Config.getProperty("base.url") + Config.getProperty("apiVersion"));
    }

    public static RequestSpecification unauthSpec() {
        return defaultRequestSpec().build();
    }

    public static RequestSpecification adminSpec() {
        return defaultRequestSpec()
                .addHeader("Authorization", tokens.get("admin"))
                .build();
    }

    public static RequestSpecification userSpec(CreateUserRequest user) {
        if (!tokens.containsKey("user")) {
            LoginUserRequest loginUserRequest = LoginUserRequest.builder()
                    .username(user.getUsername())
                    .password(user.getPassword())
                    .build();
            String token = new CrudRequesterAsResponse(unauthSpec(), successSpec(), LOGIN)
                    .post(loginUserRequest).extract().header("Authorization");
            tokens.put("user", token);
            return defaultRequestSpec()
                    .addHeader("Authorization", token)
                    .build();
        } else {
            return defaultRequestSpec()
                    .addHeader("Authorization", tokens.get("user"))
                    .build();
        }

    }
}
