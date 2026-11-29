package api.utils.db.tables;

import org.jooq.Field;
import org.jooq.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.table;

public class TransactionsTable {

    public static final Table<?> TRANSACTIONS = table("transactions");

    public static final Field<Long> ID = field("id", Long.class);
    public static final Field<BigDecimal> AMOUNT = field("amount", BigDecimal.class);
    public static final Field<String> TYPE = field("type", String.class);
    public static final Field<LocalDateTime> TIMESTAMP = field("timestamp", LocalDateTime.class);
    public static final Field<Long> ACCOUNT_ID = field("account_id", Long.class);
    public static final Field<Long> RELATED_ACCOUNT_ID = field("related_account_id", Long.class);
    public static final Field<LocalDateTime> CREATED_AT = field("created_at", LocalDateTime.class);
}
