package api.steps.db;

import api.dao.CustomersDao;
import api.utils.db.tables.CustomersTable;

import java.util.List;

import static api.utils.db.DataBaseUtils.PG_DSL;
import static api.utils.db.tables.CustomersTable.CUSTOMERS;

public abstract class CustomersSteps {

    public static CustomersDao selectFromCustomersById(long id){
        return PG_DSL
                .selectFrom(CUSTOMERS)
                .where(CustomersTable.ID.eq(id))
                .fetchOneInto(CustomersDao.class);
    }

    public static CustomersDao selectFromCustomersByUsername(String username){
        return PG_DSL
                .selectFrom(CUSTOMERS)
                .where(CustomersTable.USERNAME.eq(username))
                .fetchOneInto(CustomersDao.class);
    }

    public static List<CustomersDao> selectAllFromCustomersByUsername(String username){
        return PG_DSL
                .selectFrom(CUSTOMERS)
                .where(CustomersTable.USERNAME.eq(username))
                .fetchInto(CustomersDao.class);
    }

}
