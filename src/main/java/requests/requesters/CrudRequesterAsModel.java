package requests.requesters;

import dto.BaseModel;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import requests.HttpRequest;
import requests.endpoints.Endpoints;
import requests.interfaces.CrudInterface;

public class CrudRequesterAsModel<T> extends HttpRequest implements CrudInterface {
    CrudRequesterAsResponse crudRequester;

    public CrudRequesterAsModel(RequestSpecification requestSpecification, ResponseSpecification responseSpecification, Endpoints endpoint) {
        super(requestSpecification, responseSpecification, endpoint);
        crudRequester = new CrudRequesterAsResponse(requestSpecification, responseSpecification, endpoint);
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
    public BaseModel update(BaseModel model) {
        return null;
    }

    @Override
    public BaseModel create(BaseModel model) {
        return null;
    }
}
