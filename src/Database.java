import java.sql.*;

public class Database {
    private static final String URL = "jdbc:sqlite:aidflow.db";

    private Database() { }

    public static Connection getConnection() throws SQLException {
        try {
            // Force Java to load the SQLite driver
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new SQLException("SQLite JDBC Driver not found. Make sure the .jar is added.", e);
        }
        return DriverManager.getConnection(URL);
    }

    public static void initialize() {
        String[] ddl = {
                "CREATE TABLE IF NOT EXISTS neighborhoods (name TEXT PRIMARY KEY, situation TEXT NOT NULL, " +
                        "population INTEGER NOT NULL, danger TEXT NOT NULL, nearest_warehouse TEXT NOT NULL, " +
                        "road_open INTEGER NOT NULL DEFAULT 1)",
                "CREATE TABLE IF NOT EXISTS warehouses (name TEXT PRIMARY KEY, food INTEGER NOT NULL, " +
                        "water INTEGER NOT NULL, medical INTEGER NOT NULL)",
                "CREATE TABLE IF NOT EXISTS requests (id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "area_name TEXT NOT NULL, item TEXT NOT NULL, needed INTEGER NOT NULL, " +
                        "delivered INTEGER NOT NULL DEFAULT 0, sent_from TEXT DEFAULT '')"
        };
        try (Connection conn = getConnection(); Statement st = conn.createStatement()) {
            for (String sql : ddl) st.execute(sql);
        } catch (SQLException e) {
            e.printStackTrace();
            throw new DatabaseException("Cannot initialise schema", e);
        }
    }
}

class DatabaseException extends RuntimeException {
    public DatabaseException(String msg, Throwable cause) {
        super(msg, cause);
    }
}