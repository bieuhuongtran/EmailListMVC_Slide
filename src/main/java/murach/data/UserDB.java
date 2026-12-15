package murach.data;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import murach.business.User;

/** PostgreSQL persistence using a bounded HikariCP connection pool. */
public final class UserDB {
    private static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS email_subscribers (
                id BIGSERIAL PRIMARY KEY,
                email VARCHAR(254) NOT NULL,
                first_name VARCHAR(100) NOT NULL,
                last_name VARCHAR(100) NOT NULL,
                created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
            )
            """;
    private static final String CREATE_EMAIL_INDEX =
            "CREATE UNIQUE INDEX IF NOT EXISTS uq_email_subscribers_email_lower "
            + "ON email_subscribers (LOWER(email))";
    private static final String INSERT =
            "INSERT INTO email_subscribers (email, first_name, last_name) VALUES (?, ?, ?)";
    private static final String UPDATE =
            "UPDATE email_subscribers SET first_name = ?, last_name = ? WHERE LOWER(email) = LOWER(?)";
    private static final String DELETE =
            "DELETE FROM email_subscribers WHERE LOWER(email) = LOWER(?)";

    private static volatile HikariDataSource dataSource;

    private UserDB() { }

    /** @return false when a case-insensitive duplicate email already exists. */
    public static boolean insert(User user) throws SQLException {
        try (Connection connection = getDataSource().getConnection()) {
            ensureSchema(connection);
            try (PreparedStatement statement = connection.prepareStatement(INSERT)) {
                statement.setString(1, user.getEmail());
                statement.setString(2, user.getFirstName());
                statement.setString(3, user.getLastName());
                statement.executeUpdate();
                return true;
            } catch (SQLException ex) {
                if ("23505".equals(ex.getSQLState())) {
                    return false;
                }
                throw ex;
            }
        }
    }

    public static int update(User user) throws SQLException {
        try (Connection connection = getDataSource().getConnection()) {
            ensureSchema(connection);
            try (PreparedStatement statement = connection.prepareStatement(UPDATE)) {
                statement.setString(1, user.getFirstName());
                statement.setString(2, user.getLastName());
                statement.setString(3, user.getEmail());
                return statement.executeUpdate();
            }
        }
    }

    public static int deleteByEmail(String email) throws SQLException {
        try (Connection connection = getDataSource().getConnection()) {
            ensureSchema(connection);
            try (PreparedStatement statement = connection.prepareStatement(DELETE)) {
                statement.setString(1, email);
                return statement.executeUpdate();
            }
        }
    }

    private static void ensureSchema(Connection connection) throws SQLException {
        try (Statement schema = connection.createStatement()) {
            schema.execute(CREATE_TABLE);
            schema.execute(CREATE_EMAIL_INDEX);
        }
    }

    public static void close() {
        HikariDataSource pool = dataSource;
        if (pool != null) {
            pool.close();
            dataSource = null;
        }
    }

    private static HikariDataSource getDataSource() {
        HikariDataSource pool = dataSource;
        if (pool == null) {
            synchronized (UserDB.class) {
                pool = dataSource;
                if (pool == null) {
                    HikariConfig config = new HikariConfig();
                    config.setJdbcUrl(resolveJdbcUrl());
                    config.setDriverClassName("org.postgresql.Driver");
                    String username = resolveCredential(false);
                    String password = resolveCredential(true);
                    if (username != null) config.setUsername(username);
                    if (password != null) config.setPassword(password);
                    config.setPoolName("EmailListPool");
                    config.setMaximumPoolSize(5);
                    config.setMinimumIdle(0);
                    config.setConnectionTimeout(10000);
                    config.setInitializationFailTimeout(-1);
                    pool = new HikariDataSource(config);
                    dataSource = pool;
                }
            }
        }
        return pool;
    }

    private static String resolveJdbcUrl() {
        String jdbcUrl = firstNonBlank("DB_JDBC_URL", "JDBC_DATABASE_URL");
        if (jdbcUrl != null) return jdbcUrl;

        String databaseUrl = firstNonBlank("DATABASE_URL", "RENDER_EXTERNAL_DATABASE_URL");
        if (databaseUrl == null) {
            throw new IllegalStateException(
                    "Database is not configured. Set DB_JDBC_URL or DATABASE_URL.");
        }
        if (databaseUrl.startsWith("jdbc:postgresql:")) return databaseUrl;

        URI uri = URI.create(databaseUrl);
        String scheme = uri.getScheme();
        if (!"postgres".equals(scheme) && !"postgresql".equals(scheme)) {
            throw new IllegalStateException("DATABASE_URL must use the PostgreSQL protocol.");
        }
        String path = uri.getRawPath();
        if (path == null || path.length() < 2) {
            throw new IllegalStateException("DATABASE_URL must include a database name.");
        }
        String query = uri.getRawQuery();
        String url = "jdbc:postgresql://" + uri.getHost()
                + (uri.getPort() == -1 ? "" : ":" + uri.getPort())
                + path + (query == null ? "" : "?" + query);
        return url;
    }

    private static String firstNonBlank(String primary, String fallback) {
        String value = System.getenv(primary);
        if (value == null || value.isBlank()) value = System.getenv(fallback);
        return value == null || value.isBlank() ? null : value;
    }

    private static String resolveCredential(boolean password) {
        String configured = password
                ? firstNonBlank("DB_PASSWORD", "PGPASSWORD")
                : firstNonBlank("DB_USERNAME", "PGUSER");
        if (configured != null) return configured;
        String databaseUrl = firstNonBlank("DATABASE_URL", "RENDER_EXTERNAL_DATABASE_URL");
        if (databaseUrl == null || databaseUrl.startsWith("jdbc:postgresql:")) return null;
        String userInfo = URI.create(databaseUrl).getRawUserInfo();
        if (userInfo == null) return null;
        String[] credentials = userInfo.split(":", 2);
        if (password) return credentials.length == 2 ? decode(credentials[1]) : null;
        return decode(credentials[0]);
    }

    private static String decode(String value) {
        // URI user-info uses percent encoding; unlike form encoding, '+' is literal.
        return URLDecoder.decode(value.replace("+", "%2B"), StandardCharsets.UTF_8);
    }
}
