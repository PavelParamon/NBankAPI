package api.steps.db;

import api.dao.AccountsDao;
import api.utils.db.tables.AccountsTable;
import io.qameta.allure.Step;

import java.util.List;

import static api.utils.db.DataBaseUtils.PG_DSL;
import static api.utils.db.tables.AccountsTable.ACCOUNTS;

public abstract class AccountsSteps {

    @Step("БД: Получить account по id: {0}")
    public static AccountsDao selectFromAccountsById(long id) {
        return PG_DSL
            .selectFrom(ACCOUNTS)
            .where(AccountsTable.ID.eq(id))
            .fetchOneInto(AccountsDao.class);
    }

    @Step("БД: Получить account по customerId: {0}")
    public static List<AccountsDao> selectFromAccountsByCustomerId(long customerId) {
        return PG_DSL
            .selectFrom(ACCOUNTS)
            .where(AccountsTable.CUSTOMER_ID.eq(customerId))
            .fetchInto(AccountsDao.class);
    }
}
