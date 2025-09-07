package yourmoney;

import java.sql.*;

/**
 * This class provides methods to manage database connections and perform acounting operations
 * @author Hung Yun B11608020
 * @author Tseng Ching Xuan B11505054
 */
public class Accounting {
	/**
	 * Connect with MySQL database
	 * @return
	 * @throws SQLException
	 */
    public static Connection getconnection() throws SQLException {
        String url = "jdbc:mysql://localhost:3306/yourmoney";
        String user = "root";
        String pass = "ad930527";
        Connection con = DriverManager.getConnection(url, user, pass);
        return con;
    }

    /**
     * Records the changes of the transaction in database
     * @param money    the amount of money involved in the transaction
     * @param category the category of the transaction (e.g. food, clothing, etc.)
     * @param year     the year of the transaction
     * @param month    the month of the transaction
     * @param day      the day of the transaction
     * @param label    to show whether it's an income or expense
     * @throws SQLException if a database access error occurs
     */
    public static void account(double money, String category, Integer year, Integer month, Integer day, String label) throws SQLException {
        try {
            Connection conn = getconnection();
            String ac = "INSERT INTO account (year, month, day, label, money, category) VALUES (?, ?, ?, ?, ?, ?);";
            PreparedStatement stmt = conn.prepareStatement(ac);
            stmt.setInt(1, year);
            stmt.setInt(2, month);
            stmt.setInt(3, day);
            stmt.setString(4, label);
            if (label.equals("Income")) {
                stmt.setDouble(5, money);
            } else {
                stmt.setDouble(5, -money);
            }
            stmt.setString(6, category);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    /**
     * Get the monthly spending limit from the database
     * @return the monthly spending limit
     * @throws SQLException if a database access error occurs
     */
    public static Double getMonthlyLimitFromDB() throws SQLException {
        Connection conn = getconnection();
        String query = "SELECT monthly_limit FROM settings WHERE id = 1";
        PreparedStatement stmt = conn.prepareStatement(query);
        ResultSet rs = stmt.executeQuery();
        if (rs.next()) {
            return rs.getDouble("monthly_limit");
        } else {
            return null;
        }
    }

    /**
     * Saves the new monthly spending limit
     * @param limit the new monthly spending limit
     * @throws SQLException if a database access error occurs
     */
    public static void saveMonthlyLimitToDB(Double limit) throws SQLException {
        Connection conn = getconnection();
        String query = "INSERT INTO settings (id, monthly_limit) VALUES (1, ?) ON DUPLICATE KEY UPDATE monthly_limit = ?";
        PreparedStatement stmt = conn.prepareStatement(query);
        stmt.setDouble(1, limit);
        stmt.setDouble(2, limit);
        stmt.executeUpdate();
    }
}
