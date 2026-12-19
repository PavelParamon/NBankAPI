package api.requests.interfaces;

import api.dto.BaseModel;

import java.util.Map;

public interface CrudInterface {
    Object post(BaseModel model);

    Object post();

    Object get(Map<String, String> pathParams);

    Object get();

    Object update(BaseModel model);

    Object delete(Map<String, String> pathParams);
}
