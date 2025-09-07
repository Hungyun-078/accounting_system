package yourmoney;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * The {@code Bookkeping} class represents a JFrame that allows users to track their expenses.
 * It provides a user interface for adding, deleting, and viewing expense records.
 * @author Kao Li Ping B11505063
 * @author Tseng Ching Xuan B11505054
 */
public class Bookkeping extends JFrame {
    LocalDate dateField;
    JTextField moneyField;
    JComboBox<String> labelcombobox;
    JComboBox<String> categoryComboBox;
    DefaultTableModel tableModel;
    JTable recordsTable;

    /**
     * Interface to define a listener for account changes.
     */
    public interface OnAccountChangedListener {
        void onAccountChanged();
    }

    private OnAccountChangedListener listener;

    /**
     * Sets the listener for account changes.
     *
     * @param listener the listener to be set
     */
    public void setOnAccountChangedListener(OnAccountChangedListener listener) {
        this.listener = listener;
    }

    /**
     * Constructs a new {@code Bookkeping} frame.
     *
     * @param Date the date for which the bookkeeping is being done
     */
    public Bookkeping(LocalDate Date) {
        setTitle("Expense Tracker");
        setSize(400, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new GridLayout(5, 2));
        JLabel dateLabel = new JLabel("Date: " + Date.toString());
        JLabel Label = new JLabel("Label:");
        JLabel moneyLabel = new JLabel("Money:");
        JLabel categoryLabel = new JLabel("Category:");
        moneyField = new JTextField();
        labelcombobox = new JComboBox<>(new String[]{"Income", "Expense"});
        categoryComboBox = new JComboBox<>(new String[]{"Food", "Clothing", "Housing", "Transportation", "Education", "Entertainment"});
        JButton addButton = new JButton("Add Expense");

        topPanel.add(dateLabel);
        topPanel.add(new JLabel());
        topPanel.add(Label);
        topPanel.add(labelcombobox);
        topPanel.add(moneyLabel);
        topPanel.add(moneyField);
        topPanel.add(categoryLabel);
        topPanel.add(categoryComboBox);
        topPanel.add(new JLabel());
        topPanel.add(addButton);

        add(topPanel, BorderLayout.NORTH);

        String[] columnNames = {"ID", "Label", "Money", "Category"};
        tableModel = new DefaultTableModel(columnNames, 0);
        recordsTable = new JTable(tableModel);
        loadRecords(Date);

        JScrollPane scrollPane = new JScrollPane(recordsTable);
        add(scrollPane, BorderLayout.CENTER);

        JButton deleteButton = new JButton("Delete Selected");
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = recordsTable.getSelectedRow();
                if (selectedRow != -1) {
                    int id = (int) tableModel.getValueAt(selectedRow, 0);
                    deleteRecord(id);
                    tableModel.removeRow(selectedRow);
                    if (listener != null) {
                        listener.onAccountChanged();
                    }
                }
            }
        });

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(deleteButton);
        add(bottomPanel, BorderLayout.SOUTH);

        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String date = Date.toString();
                String label = (String) labelcombobox.getSelectedItem();
                double money = Double.parseDouble(moneyField.getText());
                String category = (String) categoryComboBox.getSelectedItem();
                String[] day = date.split("-");
                Integer y = Integer.valueOf(day[0]);
                Integer m = Integer.valueOf(day[1]);
                Integer d = Integer.valueOf(day[2]);
                System.out.println("Date: " + date);
                System.out.println("Label: " + label);
                System.out.println("Money: $" + money);
                System.out.println("Category: " + category);
                try {
                    Accounting.account(money, category, y, m, d, label);
                    JOptionPane.showMessageDialog(Bookkeping.this, getFeedbackMessage(category, money, label),
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                    if (listener != null) {
                        listener.onAccountChanged();
                    }
                    loadRecords(Date);
                } catch (SQLException ex) {
                    System.out.println("into catch block");
                    JOptionPane.showMessageDialog(Bookkeping.this, "Failed to add expense", "Error",
                            JOptionPane.INFORMATION_MESSAGE);
                    System.out.println(ex.getMessage());
                }
            }
        });

        setVisible(true);
    }

    /**
     * Loads records from the database for the given date and populates the table model.
     *
     * @param date the date for which records are to be loaded
     */
    private void loadRecords(LocalDate date) {
        tableModel.setRowCount(0);
        try (Connection conn = Accounting.getconnection()) {
            String query = "SELECT id, label, money, category FROM account WHERE year = ? AND month = ? AND day = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, date.getYear());
            stmt.setInt(2, date.getMonthValue());
            stmt.setInt(3, date.getDayOfMonth());
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("id");
                String label = rs.getString("label");
                double money = rs.getDouble("money");
                String category = rs.getString("category");
                tableModel.addRow(new Object[]{id, label, money, category});
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Deletes a record from the database with the given id.
     *
     * @param id the id of the record to be deleted
     */
    private void deleteRecord(int id) {
        try (Connection conn = Accounting.getconnection()) {
            String query = "DELETE FROM account WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Generates a feedback message based on the category and amount of the expense or income.
     *
     * @param category the category of the expense or income
     * @param amount   the amount of the expense or income
     * @param label    the label indicating whether it is an expense or income
     * @return a feedback message
     */
    private String getFeedbackMessage(String category, double amount, String label) {
        String[] messages = null;
        if (label.equals("Expense")) {
            switch (category) {
                case "Food":
                    if (amount <= 200) {
                        messages = new String[]{"非常好，有乖乖吃飯喔", "今天也好好吃飯了呢"};
                    } else if (amount <= 1000) {
                        messages = new String[]{"唉呦，今天吃很好喔", "囤積脂肪有助世界末日生存"};
                    } else if (amount <= 10000) {
                        messages = new String[]{"有錢請我吃個飯吧", "請客不揪是不是"};
                    } else {
                        messages = new String[]{"不要再吃啦！再吃荷包就要破啦！"};
                    }
                    break;
                case "Clothing":
                    if (amount <= 3000) {
                        messages = new String[]{"佛要金裝，人要衣裝，出門記得要化妆", "星期一，猴子穿新衣"};
                    } else if (amount <= 10000) {
                        messages = new String[]{"唉呦，金光閃閃喔"};
                    } else {
                        messages = new String[]{"我建議買皮衣的時候順便買個新的皮包"};
                    }
                    break;
                case "Housing":
                    if (amount <= 1000) {
                        messages = new String[]{"蟑螂...螞蟻..."};
                    } else if (amount <= 10000) {
                        messages = new String[]{"希望不是哪根水管壞了"};
                    } else {
                        messages = new String[]{"乾脆搬家吧..."};
                    }
                    break;
                case "Transportation":
                    if (amount <= 100) {
                        messages = new String[]{"今天是去玩嗎？", "上班or上課加油！"};
                    } else if (amount <= 1000) {
                        messages = new String[]{"偷跑外縣市找誰呀", "今天出差嗎？辛苦了"};
                    } else {
                        messages = new String[]{"出遠門不揪..."};
                    }
                    break;
                case "Education":
                    messages = new String[]{"養兒方知父母恩", "Life difficulty: Asian"};
                    break;
                case "Entertainment":
                    if (amount <= 500) {
                        messages = new String[]{"人生及時行樂", "希望這一切都可以成為美好的回憶"};
                    } else if (amount <= 5000) {
                        messages = new String[]{"出去玩不揪的喔", "又去看了誰的演唱會呢？"};
                    } else {
                        messages = new String[]{"出國玩沒有買個伴手禮嗎(失望)", "你的存款允許你這樣玩嗎？"};
                    }
                    break;
                default:
                    messages = new String[]{"Expense added successfully"};
                    break;
            }
        } else messages = new String[]{"唉呦，有賺錢喔，請個飯吧"};

        return messages[(int) (Math.random() * messages.length)];
    }
}
