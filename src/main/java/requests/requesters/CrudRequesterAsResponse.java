package requests.requesters;

import dto.BaseModel;
import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import requests.HttpRequest;
import requests.endpoints.Endpoints;
import requests.interfaces.CrudInterface;

import static io.restassured.RestAssured.given;

public class CrudRequesterAsResponse extends HttpRequest implements CrudInterface{
    public CrudRequesterAsResponse(RequestSpecification requestSpecification, ResponseSpecification responseSpecification, Endpoints endpoint) {
        super(requestSpecification, responseSpecification, endpoint);
    }

    @Override
    public ValidatableResponse post(BaseModel model) {
        return given()
                .spec(requestSpecification)
                .body(model)
                .post(endpoint.getUrl())
                .then()
                .assertThat()
                .spec(responseSpecification);
    }

    @Override
    public ValidatableResponse post() {
        return given()
                .spec(requestSpecification)
                .post(endpoint.getUrl())
                .then()
                .assertThat()
                .spec(responseSpecification);
    }

    @Override
    public ValidatableResponse get() {
        return given()
                .spec(requestSpecification)
                .get(endpoint.getUrl())
                .then()
                .assertThat()
                .spec(responseSpecification);
    }

    @Override
    public ValidatableResponse update(BaseModel model) {
        return null;
    }

    @Override
    public ValidatableResponse create(BaseModel model) {
        return null;
    }
}
