package api.requests.requesters;

import api.dto.BaseModel;
import api.requests.HttpRequest;
import api.requests.endpoints.Endpoints;
import api.requests.interfaces.CrudInterface;
import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

import java.util.Map;

public class CrudRequesterAsModel<T> extends HttpRequest implements CrudInterface {
    CrudRequesterAsResponse crudRequester;

    public CrudRequesterAsModel(Endpoints endpoint, RequestSpecification requestSpecification,
                                ResponseSpecification responseSpecification) {
        super(endpoint, requestSpecification, responseSpecification);
        crudRequester = new CrudRequesterAsResponse(endpoint, requestSpecification, responseSpecification);
    }

    @Override
    public T post(BaseModel model) {
        return (T) crudRequester.post(model).extract().as(endpoint.getResponse());
    }

    @Override
    public T post() {
        return (T) crudRequester.post().extract().as(endpoint.getResponse());
    }

    @Override
    public T get() {
        return (T) crudRequester.get().extract().as(endpoint.getResponse());
    }

    @Override
    public T get(Map<String, String> pathParams) {
        return (T) crudRequester.get(pathParams).extract().as(endpoint.getResponse());
    }

    @Override
    public T update(BaseModel model) {
        return (T) crudRequester.update(model).extract().as(endpoint.getResponse());
    }

    @Override
    public ValidatableResponse delete(Map<String, String> pathParams) {
        return crudRequester.delete(pathParams);
    }
}
