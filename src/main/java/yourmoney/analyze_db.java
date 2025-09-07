package yourmoney;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PiePlot;
import org.jfree.data.general.DefaultPieDataset;
import org.jfree.ui.ApplicationFrame;
import org.jfree.ui.RefineryUtilities;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
/**
 * The {@code analyze_db} class provides methods to connect to a database,
 * retrieve monthly expenses, and generate a pie chart analysis of expenses
 * by category.
 * @author Hsiung Liang Yin B11505064
 * @author Tseng Ching Xuan B11505054
 */
public class analyze_db {

	/**
     * Connects to the database.
     *
     * @return a {@code Connection} object to the database
     * @throws SQLException if a database access error occurs
     */
    public static Connection getConnection() throws SQLException {
        String url = "jdbc:mysql://localhost:3306/yourmoney";
        String user = "root";
        String password = "ad930527";
        return DriverManager.getConnection(url, user, password);
    }

    /**
     * Retrieves the total monthly expense for the specified month.
     *
     * @param month the month for which the expense is to be retrieved
     * @return the total expense for the specified month
     * @throws SQLException if a database access error occurs
     */
    public static double monthlyExpense(int month) throws SQLException {
        String query = "SELECT SUM(money) FROM account WHERE month = ? AND label = 'Expense'";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, month);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return -rs.getDouble(1); // 1-based index for the result column and return positive value
                } else {
                    return 0;
                }
            }
        }
    }

    
    /**
     * Retrieves the total expenses for each category in the specified month.
     *
     * @param month the month for which the category expenses are to be retrieved
     * @return a {@code Map} containing category names as keys and their respective expenses as values
     * @throws SQLException if a database access error occurs
     */
    public static Map<String, Double> getCategoryExpenses(int month) throws SQLException {
        Map<String, Double> expenses = new HashMap<>();
        String query = "SELECT category, SUM(money) as total FROM account WHERE month = ? AND label = 'Expense' GROUP BY category";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, month);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    expenses.put(rs.getString("category"), -rs.getDouble("total")); // make the value positive
                }
            }
        }
        return expenses;
    }

    /**
     * Generates a pie chart analysis of expenses for the specified month.
     *
     * @param month the month for which the analysis is to be generated
     */
    public static void generateAnalysis(int month) {
        DefaultPieDataset dataset = new DefaultPieDataset();
        try {
            Map<String, Double> expenses = getCategoryExpenses(month);
            for (Map.Entry<String, Double> entry : expenses.entrySet()) {
                dataset.setValue(entry.getKey(), entry.getValue());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        JFreeChart chart = ChartFactory.createPieChart(
            "Category Expenses",  // chart title
            dataset,               // data
            true,                  // include legend
            true,
            false);

        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setSectionPaint("Food", new Color(255, 200, 200));
        plot.setSectionPaint("Clothing", new Color(200, 255, 200));
        plot.setSectionPaint("Housing", new Color(200, 200, 255));
        plot.setSectionPaint("Transportation", new Color(255, 255, 200));
        plot.setSectionPaint("Education", new Color(255, 200, 255));
        plot.setSectionPaint("Entertainment", new Color(200, 255, 255));

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(800, 600));

        JFrame frame = new JFrame("Pie Chart Example");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); 
        frame.setContentPane(chartPanel);
        frame.pack();
        RefineryUtilities.centerFrameOnScreen(frame);
        frame.setVisible(true);
    }
    /**
     * for my own testing
     * @param args
     */
    public static void main(String[] args) {
        try {
            int month = 6;  // Example month
            generateAnalysis(month);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}