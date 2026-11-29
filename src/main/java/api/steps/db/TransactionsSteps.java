package api.steps.db;

import api.dao.CustomersDao;
import api.dao.TransactionsDao;
import api.utils.db.tables.TransactionsTable;

import java.util.List;

import static api.utils.db.DataBaseUtils.PG_DSL;
import static api.utils.db.tables.TransactionsTable.TRANSACTIONS;

public abstract class TransactionsSteps {

    public static List<TransactionsDao> selectFromTransactionsByAccountId(long accountId){
        return PG_DSL
                .selectFrom(TRANSACTIONS)
                .where(TransactionsTable.ACCOUNT_ID.eq(accountId))
                .fetchInto(TransactionsDao.class);
    }
}
