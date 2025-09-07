//package yourmoney;
//
//import org.jfree.chart.ChartFactory;
//import org.jfree.chart.ChartPanel;
//import org.jfree.chart.JFreeChart;
//import org.jfree.chart.plot.PiePlot;
//import org.jfree.data.general.DefaultPieDataset;
//
//import java.awt.*;
//import java.awt.event.ActionEvent;
//import java.awt.event.ActionListener;
//import java.sql.SQLException;
//import javax.swing.*;
//
//public class GUI_analyze extends JFrame{
//	
//    JLabel CategoryExpense;
//    JLabel HighestMonthlyExpense;
//    JLabel HighestExpense;
//    JComboBox<Integer> monthComboBox1;
//    JComboBox<Integer> monthComboBox2;
//    JComboBox<Integer> monthComboBox3;
//    JComboBox<Integer> monthComboBox4;
//    JComboBox<Integer> monthComboBox5;
//    JComboBox<String> categoryComboBox1;
//    JComboBox<String> categoryComboBox2;
//    JComboBox<String> categoryComboBox3;
//    static ChartPanel chartPanel;
//
//    public GUI_analyze() {
//    	//the title of the JFrame
//        setTitle("Monthly Report");
//        setSize(800, 600);
//        setLayout(null);
//
//        //create the month options for the dropdown list
//        Integer[] months = new Integer[12];
//        for (int i = 0; i < 12; i++) {
//            months[i] = i + 1; // months will be 1 to 12
//        }
//
//        //initializing all the dropdown lists
//        monthComboBox1 = new JComboBox<>(months);
//        monthComboBox2 = new JComboBox<>(months);
//        monthComboBox3 = new JComboBox<>(months);
//        monthComboBox4 = new JComboBox<>(months);
//        monthComboBox5 = new JComboBox<>(months);
//        //these dropdown lists are for different categories
//        categoryComboBox1 = new JComboBox<>(new String[]{"Food", "Clothing", "Housing", "Transportation", "Education", "Entertainment"});
//        categoryComboBox2 = new JComboBox<>(new String[]{"Food", "Clothing", "Housing", "Transportation", "Education", "Entertainment"});
//        categoryComboBox3 = new JComboBox<>(new String[]{"Food", "Clothing", "Housing", "Transportation", "Education", "Entertainment"});
//
//        //you can see how many purchases you have done this month
//        JLabel TotalAmountText = new JLabel("Purchases this month (choose the month you want): ");
//        TotalAmountText.setBounds(10, 10, 350, 25);
//        add(TotalAmountText);
//        //choose the month you want 
//        monthComboBox1.setBounds(370, 10, 50, 25);
//        add(monthComboBox1);
//
//        //show the total expense from the given month
//        JLabel TotalExpenseText = new JLabel("Total expense this month (choose the month you want): ");
//        TotalExpenseText.setBounds(10, 50, 350, 25);
//        add(TotalExpenseText);
//
//        monthComboBox2.setBounds(370, 50, 50, 25);
//        add(monthComboBox2);
//
//        //show the balance from the given month
//        JLabel BalanceText = new JLabel("Balance (choose the month you want):");
//        BalanceText.setBounds(10, 90, 350, 25);
//        add(BalanceText);
//
//        monthComboBox3.setBounds(370, 90, 50, 25);
//        add(monthComboBox3);
//
//        //show the total expense from the given category and the given month
//        JLabel CategoryExpenseText = new JLabel("Search for expense of the category in the month you want:");
//        CategoryExpenseText.setBounds(10, 130, 350, 25);
//        add(CategoryExpenseText);
//
//        monthComboBox4.setBounds(370, 130, 50, 25);
//        add(monthComboBox4);
//
//        categoryComboBox1.setBounds(430, 130, 100, 25);
//        add(categoryComboBox1);
//
//        //show the highest expense from the given month
//        JLabel HighestMonthlyExpenseText = new JLabel("Highest Monthly:");
//        HighestMonthlyExpenseText.setBounds(10, 170, 200, 25);
//        add(HighestMonthlyExpenseText);
//
//        monthComboBox5.setBounds(370, 170, 50, 25);
//        add(monthComboBox5);
//
//        //show the highest expense from the given category
//        JLabel HighestExpenseText = new JLabel("Highest Expense in the given category:");
//        HighestExpenseText.setBounds(10, 210, 300, 25);
//        add(HighestExpenseText);
//
//        categoryComboBox2.setBounds(370, 210, 150, 25);
//        add(categoryComboBox2);
//
//        // create the initial pie chart
//        DefaultPieDataset dataset = new DefaultPieDataset();
//        dataset.setValue("Category", 100);
//        JFreeChart chart = ChartFactory.createPieChart("Expense by Category", dataset, true, true, false);
//        chartPanel = new ChartPanel(chart);
//        chartPanel.setBounds(10, 250, 500, 300);
//        add(chartPanel);
//
//        // when you select the month it connects to the database and show the results
//        monthComboBox1.addActionListener(new ActionListener() {
//            public void actionPerformed(ActionEvent e) {
//                try {
//                    int month = (int) monthComboBox1.getSelectedItem();
//                    int timesSpent = analyze_db.times(month);
//                    TotalAmountText.setText("Purchases this month: " + timesSpent);
//                } catch (SQLException ex) {
//                    ex.printStackTrace();
//                }
//            }
//        });
//
//        monthComboBox2.addActionListener(new ActionListener() {
//            public void actionPerformed(ActionEvent e) {
//                try {
//                    int month = (int) monthComboBox2.getSelectedItem();
//                    double totalExpense = analyze_db.monthlyExpense(month);
//                    TotalExpenseText.setText("Total expense this month: " + totalExpense);
//                } catch (SQLException ex) {
//                    ex.printStackTrace();
//                }
//            }
//        });
//
//        monthComboBox3.addActionListener(new ActionListener() {
//            public void actionPerformed(ActionEvent e) {
//                try {
//                    int month = (int) monthComboBox3.getSelectedItem();
//                    double balance = analyze_db.monthlyBalance(month);
//                    BalanceText.setText("Balance: " + balance);
//                } catch (SQLException ex) {
//                    ex.printStackTrace();
//                }
//            }
//        });
//     // when you select the month and category it connects to the database and show the results
//        monthComboBox4.addActionListener(new ActionListener() {
//            public void actionPerformed(ActionEvent e) {
//                try {
//                    int month = (int) monthComboBox4.getSelectedItem();
//                    String category = (String) categoryComboBox1.getSelectedItem();
//                    double categoryExpense = analyze_db.categorySearch(month, category);
//                    CategoryExpenseText.setText("Category Expense: " + categoryExpense);
//                } catch (SQLException ex) {
//                    ex.printStackTrace();
//                }
//            }
//        });
//
//        monthComboBox5.addActionListener(new ActionListener() {
//            public void actionPerformed(ActionEvent e) {
//                try {
//                    int month = (int) monthComboBox5.getSelectedItem();
//                    double highestMonthlyExpense = analyze_db.maxOfMonth(month);
//                    HighestMonthlyExpenseText.setText("Highest Monthly: " + highestMonthlyExpense);
//                } catch (SQLException ex) {
//                    ex.printStackTrace();
//                }
//            }
//        });
//
//     // when you select the month it connects to the database and show the results
//        categoryComboBox2.addActionListener(new ActionListener() {
//            public void actionPerformed(ActionEvent e) {
//                try {
//                    String category = (String) categoryComboBox2.getSelectedItem();
//                    double highestExpense = analyze_db.maxOfCategory(category);
//                    HighestExpenseText.setText("Highest Expense in the given category: " + highestExpense);
//                } catch (SQLException ex) {
//                    ex.printStackTrace();
//                }
//            }
//        });
//
//        // action listener to update pie chart from the given month
//        monthComboBox4.addActionListener(new ActionListener() {
//            public void actionPerformed(ActionEvent e) {
//                try {
//                    int month = (int) monthComboBox4.getSelectedItem();
//                    updatePieChart(month);
//                } catch (SQLException ex) {
//                    ex.printStackTrace();
//                }
//            }
//        });
//    }
//
//    // update the pie chart from the given month
//    static void updatePieChart(int month) throws SQLException {
//        DefaultPieDataset dataset = new DefaultPieDataset();
//        String[] categories = {"Food", "Clothing", "Housing", "Transportation", "Education", "Entertainment"};
//
//        for (String category : categories) {
//            double amount = analyze_db.categorySearch(month, category);
//            dataset.setValue(category, amount);
//        }
//
//        JFreeChart chart = ChartFactory.createPieChart("Expense by Category", dataset, true, true, false);
//        chartPanel.setChart(chart);
//    }
//
//    public static void main(String[] args) {
//        JFrame frame = new GUI_analyze();
//        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
//        frame.setVisible(true);
//    }
//}
