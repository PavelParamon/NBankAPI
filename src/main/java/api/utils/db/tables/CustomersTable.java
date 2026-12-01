package api.utils.db.tables;

import org.jooq.Field;
import org.jooq.Table;

import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.table;

public class CustomersTable {
    public static final Table<?> CUSTOMERS = table("customers");

    public static final Field<Long> ID = field("id", Long.class);
    public static final Field<String> USERNAME = field("username", String.class);
    public static final Field<String> PASSWORD = field("password", String.class);
    public static final Field<String> NAME = field("name", String.class);
    public static final Field<String> ROLE = field("role", String.class);
    public static final Field<java.sql.Timestamp> CREATED_AT =
            field("created_at", java.sql.Timestamp.class);
    public static final Field<java.sql.Timestamp> UPDATED_AT =
            field("updated_at", java.sql.Timestamp.class);
}
