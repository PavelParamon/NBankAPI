package api.steps.db;

import api.dao.TransactionsDao;
import api.utils.db.tables.TransactionsTable;
import io.qameta.allure.Step;

import java.util.List;

import static api.utils.db.DataBaseUtils.PG_DSL;
import static api.utils.db.tables.TransactionsTable.TRANSACTIONS;

public abstract class TransactionsSteps {

    @Step("БД: Получить transaction по accountId: {0}")
    public static List<TransactionsDao> selectFromTransactionsByAccountId(long accountId) {
        return PG_DSL
            .selectFrom(TRANSACTIONS)
            .where(TransactionsTable.ACCOUNT_ID.eq(accountId))
            .fetchInto(TransactionsDao.class);
    }
}
