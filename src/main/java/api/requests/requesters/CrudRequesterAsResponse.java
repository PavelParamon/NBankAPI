package api.requests.requesters;

import api.configs.Config;
import api.dto.BaseModel;
import api.requests.HttpRequest;
import api.requests.endpoints.Endpoints;
import api.requests.interfaces.CrudInterface;
import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class CrudRequesterAsResponse extends HttpRequest implements CrudInterface {
    private final String url;
    private final String apiVersion = Config.getProperty("apiVersion");

    public CrudRequesterAsResponse(Endpoints endpoint, RequestSpecification requestSpecification,
                                   ResponseSpecification responseSpecification) {
        super(endpoint, requestSpecification, responseSpecification);
        url = endpoint.getUrl();
    }

    @Override
    @Step("POST запрос {this.endpoint} | url = {this.url}")
    public ValidatableResponse post(BaseModel model) {
        return given()
            .spec(requestSpecification)
            .body(model)
            .post(apiVersion + url)
            .then()
            .assertThat()
            .spec(responseSpecification);
    }

    @Override
    @Step("POST запрос {this.endpoint} | url = {this.url}")
    public ValidatableResponse post() {
        return given()
            .spec(requestSpecification)
            .post(apiVersion + url)
            .then()
            .assertThat()
            .spec(responseSpecification);
    }

    @Override
    @Step("GET запрос {this.endpoint} | url = {this.url}")
    public ValidatableResponse get() {
        return given()
            .spec(requestSpecification)
            .get(apiVersion + url)
            .then()
            .assertThat()
            .spec(responseSpecification);
    }

    @Override
    @Step("GET запрос {this.endpoint} | url = {this.url}")
    public ValidatableResponse get(Map<String, String> pathParams) {
        return given()
            .spec(requestSpecification)
            .pathParams(pathParams)
            .get(apiVersion + url)
            .then()
            .assertThat()
            .spec(responseSpecification);
    }

    @Override
    @Step("PUT запрос {this.endpoint} | url = {this.url}")
    public ValidatableResponse update(BaseModel model) {
        return given()
            .spec(requestSpecification)
            .body(model)
            .put(apiVersion + url)
            .then()
            .assertThat()
            .spec(responseSpecification);
    }

    @Override
    @Step("DELETE запрос {this.endpoint} | url = {this.url}")
    public ValidatableResponse delete(Map<String, String> pathParams) {
        return given()
            .spec(requestSpecification)
            .pathParams(pathParams)
            .delete(apiVersion + url)
            .then()
            .assertThat()
            .spec(responseSpecification);
    }
}
