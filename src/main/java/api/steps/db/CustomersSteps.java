package api.steps.db;

import api.dao.CustomersDao;
import api.utils.db.tables.CustomersTable;
import io.qameta.allure.Step;

import java.util.List;

import static api.utils.db.DataBaseUtils.PG_DSL;
import static api.utils.db.tables.CustomersTable.CUSTOMERS;

public abstract class CustomersSteps {

    @Step("БД: Получить customer по id: {0}")
    public static CustomersDao selectFromCustomersById(long id) {
        return PG_DSL
            .selectFrom(CUSTOMERS)
            .where(CustomersTable.ID.eq(id))
            .fetchOneInto(CustomersDao.class);
    }

    @Step("БД: Получить customer по userName: {0}")
    public static CustomersDao selectFromCustomersByUsername(String username) {
        return PG_DSL
            .selectFrom(CUSTOMERS)
            .where(CustomersTable.USERNAME.eq(username))
            .fetchOneInto(CustomersDao.class);
    }

    @Step("БД: Получить всех customer по userName: {0}")
    public static List<CustomersDao> selectAllFromCustomersByUsername(String username) {
        return PG_DSL
            .selectFrom(CUSTOMERS)
            .where(CustomersTable.USERNAME.eq(username))
            .fetchInto(CustomersDao.class);
    }

}
