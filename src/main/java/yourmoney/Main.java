package yourmoney;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * The {@code Main} class is the entry point of the application, responsible for initializing
 * the user interface, setting monthly spending limits, and interacting with the database
 * to store and retrieve these limits.
 * @author Kao Li Ping B11505063
 * @author Lu Ping Hsun B10505016
 */
public class Main {
    private static Double monthlyLimit = null;

    /**
     * The main method initializes the application.
     * It sets the monthly spending limit, initializes the main frame and calendar panel,
     * and handles user interactions for setting the spending limit.
     *
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        try {
            LocalDate currentDate = LocalDate.now();
            int currentYear = currentDate.getYear();
            int currentMonth = currentDate.getMonthValue();
            
            if (currentDate.getDayOfMonth() == 1) {
                String newLimit = JOptionPane.showInputDialog(null, "請設定本月最高花費額度：");
                if (newLimit != null && !newLimit.isEmpty()) {
                    try {
                        monthlyLimit = Double.parseDouble(newLimit);
                        saveMonthlyLimitToDB(currentYear, currentMonth, monthlyLimit);
                    } catch (NumberFormatException e) {
                        JOptionPane.showMessageDialog(null, "請輸入一個有效的數字");
                        System.exit(1); // Exit if the input is not valid
                    }
                } else {
                    JOptionPane.showMessageDialog(null, "月度最高花費額度未設置，程式將退出");
                    System.exit(1); // Exit if the input is null or empty
                }
            } else {
                monthlyLimit = getMonthlyLimitFromDB(currentYear, currentMonth);
                if (monthlyLimit == null) {
                    String limit = JOptionPane.showInputDialog(null, "請設定每月最高花費額度：");
                    if (limit != null && !limit.isEmpty()) {
                        try {
                            monthlyLimit = Double.parseDouble(limit);
                            saveMonthlyLimitToDB(currentYear, currentMonth, monthlyLimit);
                        } catch (NumberFormatException e) {
                            JOptionPane.showMessageDialog(null, "請輸入一個有效的數字");
                            System.exit(1); // Exit if the input is not valid
                        }
                    } else {
                        JOptionPane.showMessageDialog(null, "月度最高花費額度未設置，程式將退出");
                        System.exit(1); // Exit if the input is null or empty
                    }
                }
            }

            JFrame frame = new JFrame("Calendar");
            frame.setSize(800, 500);
            frame.setLocationRelativeTo(null);
            frame.getContentPane().setBackground(Color.white);

            JPanel mainPanel = new JPanel(new GridLayout(1, 2, 0, 0));

            LocalDate date = LocalDate.now();
            mainPanel.add(new Calander(date.getYear(), date.getMonthValue(), date, mainPanel));
            // mainPanel.add(new Event());

            frame.getContentPane().add(mainPanel);
            frame.setVisible(true);
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "資料庫錯誤：" + e.getMessage());
            System.exit(1);
        }
    }

    /**
     * Gets the monthly spending limit.
     *
     * @return the monthly spending limit
     */
    public static Double getMonthlyLimit() {
        return monthlyLimit;
    }

    /**
     * Sets the monthly spending limit and saves it to the database.
     *
     * @param limit the new monthly spending limit
     * @throws SQLException if a database access error occurs
     */
    public static void setMonthlyLimit(Double limit) throws SQLException {
        LocalDate currentDate = LocalDate.now();
        int currentYear = currentDate.getYear();
        int currentMonth = currentDate.getMonthValue();
        monthlyLimit = limit;
        saveMonthlyLimitToDB(currentYear, currentMonth, limit);
    }

    /**
     * Retrieves the monthly spending limit from the database for the given year and month.
     *
     * @param year the year
     * @param month the month
     * @return the monthly spending limit, or null if not found
     * @throws SQLException if a database access error occurs
     */

    private static Double getMonthlyLimitFromDB(int year, int month) throws SQLException {
        Connection conn = Accounting.getconnection();
        String query = "SELECT monthly_limit FROM settings WHERE year = ? AND month = ?";
        PreparedStatement stmt = conn.prepareStatement(query);
        stmt.setInt(1, year);
        stmt.setInt(2, month);
        ResultSet rs = stmt.executeQuery();
        if (rs.next()) {
            return rs.getDouble("monthly_limit");
        } else {
            return null;
        }
    }

    /**
     * Saves the monthly spending limit to the database for the given year and month.
     * If a record for the given year and month already exists, it updates the limit.
     *
     * @param year the year
     * @param month the month
     * @param limit the new monthly spending limit
     * @throws SQLException if a database access error occurs
     */
    private static void saveMonthlyLimitToDB(int year, int month, Double limit) throws SQLException {
        Connection conn = Accounting.getconnection();
        String query = "INSERT INTO settings (year, month, monthly_limit) VALUES (?, ?, ?) ON DUPLICATE KEY UPDATE monthly_limit = ?";
        PreparedStatement stmt = conn.prepareStatement(query);
        stmt.setInt(1, year);
        stmt.setInt(2, month);
        stmt.setDouble(3, limit);
        stmt.setDouble(4, limit);
        stmt.executeUpdate();
    }
}
