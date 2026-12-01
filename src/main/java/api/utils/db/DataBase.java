package api.utils.db;

import lombok.Getter;

import static api.configs.Config.getProperty;

@Getter
public enum DataBase {
    PG(
            getProperty("db.postgresql.url"),
            getProperty("db.postgresql.username"),
            getProperty("db.postgresql.password")
    );

    private final String database;
    private final String username;
    private final String password;

    DataBase(String database, String username, String password) {
        this.database = database;
        this.username = username;
        this.password = password;
    }
}
