package requests.interfaces;

import dto.BaseModel;

public interface CrudInterface {
    Object post(BaseModel model);
    Object post();
    Object get();
    Object update(BaseModel model);
    Object create(BaseModel model);
}
