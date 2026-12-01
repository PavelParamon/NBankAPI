package api.utils.db.tables;

import org.jooq.Field;
import org.jooq.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.table;

public class AccountsTable {

    public static final Table<?> ACCOUNTS = table("accounts");

    public static final Field<Long> ID = field("id", Long.class);
    public static final Field<String> ACCOUNT_NUMBER = field("account_number", String.class);
    public static final Field<Float> BALANCE = field("balance", Float.class);
    public static final Field<Long> CUSTOMER_ID = field("customer_id", Long.class);
    public static final Field<LocalDateTime> CREATED_AT = field("created_at", LocalDateTime.class);
    public static final Field<LocalDateTime> UPDATED_AT = field("updated_at", LocalDateTime.class);
}
