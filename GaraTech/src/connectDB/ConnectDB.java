
package connectDB;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConnectDB {

    // ================= DATABASE CONFIG =================

    private static final String SERVER = "localhost";
    private static final String PORT = "1433";
    private static final String DATABASE = "GaraTechDB";

    private static final String USER = "sa";
    private static final String PASSWORD = "sapassword";

    private static final boolean DEMO_MODE = false;

    private static final String URL =
            "jdbc:sqlserver://" + SERVER + ":" + PORT + ";"
            + "databaseName=" + DATABASE + ";"
            + "encrypt=true;"
            + "trustServerCertificate=true;";

    private ConnectDB() {
    }

    // ================= DATABASE CONNECTION =================

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // ================= DEMO MODE =================

    public static boolean demoMode() {
        return DEMO_MODE;
    }

    // ================= TRANSACTION =================

    @FunctionalInterface
    public interface TxWork<T> {
        T run(Connection c) throws SQLException;
    }

    public static <T> T inTransaction(TxWork<T> work)
            throws SQLException {

        try (Connection c = getConnection()) {

            c.setAutoCommit(false);

            try {
                T result = work.run(c);

                c.commit();

                return result;

            } catch (SQLException | RuntimeException e) {

                try {
                    c.rollback();
                } catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                }

                throw e;
            }
        }
    }
}
