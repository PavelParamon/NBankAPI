package api.utils.db;

import org.jooq.SQLDialect;
import org.jooq.impl.DataSourceConnectionProvider;
import org.jooq.impl.DefaultConfiguration;
import org.jooq.impl.DefaultDSLContext;
import org.postgresql.ds.PGSimpleDataSource;

import static api.utils.db.DataBase.PG;

public abstract class DataBaseUtils {
    public static final DefaultDSLContext PG_DSL = getPgDSL(PG);

    private static DefaultDSLContext getPgDSL(DataBase dataBase) {
        PGSimpleDataSource pgSimpleDataSource = new PGSimpleDataSource();
        pgSimpleDataSource.setURL(dataBase.getDatabase());
        pgSimpleDataSource.setUser(dataBase.getUsername());
        pgSimpleDataSource.setPassword(dataBase.getPassword());
        pgSimpleDataSource.setTcpKeepAlive(true);

        DefaultConfiguration configuration = new DefaultConfiguration();
        configuration.set(new DataSourceConnectionProvider(pgSimpleDataSource));
        configuration.set(SQLDialect.POSTGRES);
        return new DefaultDSLContext(configuration);
    }
}
