package support;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * A real PostgreSQL server for the tests, started once per test run (no Docker, no local install),
 * and reset to the project's sample data (dao/install_database_soins.sql) before each test.
 */
public final class TestDatabase {
    private static EmbeddedPostgres pg;

    private TestDatabase() {}

    public static synchronized void start() throws IOException {
        if (pg != null) return;
        pg = EmbeddedPostgres.start();
        // the app reads its connection settings from these properties (see dao.DBUtil)
        System.setProperty("db.host", "localhost");
        System.setProperty("db.port", String.valueOf(pg.getPort()));
        System.setProperty("db.name", "postgres");
        System.setProperty("db.user", "postgres");
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try { pg.close(); } catch (IOException ignored) { }
        }));
    }

    /** Drops and recreates the tables with the sample data. */
    public static void reset() throws Exception {
        String sql;
        try (InputStream in = TestDatabase.class.getClassLoader().getResourceAsStream("dao/install_database_soins.sql")) {
            sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        try (Connection c = connection(); Statement st = c.createStatement()) {
            st.execute(sql);
        }
    }

    public static Connection connection() throws SQLException {
        return pg.getPostgresDatabase().getConnection();
    }

    /** First column of the first row of a query, e.g. {@code scalar("select count(*) from patient")}. */
    public static Object scalar(String query, Object... params) throws SQLException {
        try (Connection c = connection(); var ps = c.prepareStatement(query)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getObject(1) : null;
            }
        }
    }

    public static long count(String query, Object... params) throws SQLException {
        return ((Number) scalar(query, params)).longValue();
    }
}
