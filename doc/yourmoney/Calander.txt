package yourmoney;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import javax.imageio.ImageIO;
import javax.swing.*;

/**
 * The {@code Calander} class represents a calendar panel that displays a monthly view
 * and allows interaction such as changing months, updating spending limits, and generating
 * expense analysis.
 * @author Kao Li Ping B11505063
 * @author Tseng Ching Xuan B11505054
 */
public class Calander extends JPanel {
    private JLabel remainingAmountLabel;
    
    /**
     * Constructs a new {@code Calander} panel.
     *
     * @param year the year to be displayed
     * @param month the month to be displayed
     * @param selectedDay the selected day
     * @param mainPanel the main panel to switch between months
     */
    public Calander(int year, int month, LocalDate selectedDay, JPanel mainPanel) {
        setLayout(new BorderLayout(30, 30));
        setBorder(BorderFactory.createEmptyBorder(40, 20, 30, 20));
        setBackground(Color.WHITE);

        JPanel top = new JPanel(new BorderLayout(10, 10));
        top.setBackground(null);

        JLabel date = new JLabel(LocalDate.of(year, month, 1).format(DateTimeFormatter.ofPattern("MMMM yyyy")));
        date.setHorizontalAlignment(JLabel.CENTER);
        date.setFont(new Font("Helvetica", Font.PLAIN, 25));
        date.setForeground(Color.decode("#0ecf78"));
        top.add(date, BorderLayout.CENTER);

        // Resize the icons
        BufferedImage originalImage1 = null;
        BufferedImage originalImage2 = null;
        BufferedImage bufferedResizedLeftImage = null;
        BufferedImage bufferedResizedRightImage = null;

        try {
            originalImage1 = ImageIO.read(new File("pics/angle-circle-left.png"));
            originalImage2 = ImageIO.read(new File("pics/angle-circle-right.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }

        if ((originalImage1 != null) && (originalImage2 != null)) {
            // Resize the images
            int newWidth = 30;
            int newHeight = 30;
            Image resizedImage1 = originalImage1.getScaledInstance(newWidth, newHeight, Image.SCALE_SMOOTH);
            Image resizedImage2 = originalImage2.getScaledInstance(newWidth, newHeight, Image.SCALE_SMOOTH);

            // Convert the Images back to BufferedImage
            bufferedResizedLeftImage = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2dleft = bufferedResizedLeftImage.createGraphics();
            g2dleft.drawImage(resizedImage1, 0, 0, null);
            g2dleft.dispose();

            bufferedResizedRightImage = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2dright = bufferedResizedRightImage.createGraphics();
            g2dright.drawImage(resizedImage2, 0, 0, null);
            g2dright.dispose();
        }

        JLabel left = new JLabel(new ImageIcon(bufferedResizedLeftImage));
        left.setCursor(new Cursor(Cursor.HAND_CURSOR));
        left.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                mainPanel.removeAll();
                if (month != 1) {
                    mainPanel.add(new Calander(year, month - 1, selectedDay, mainPanel));
                } else {
                    mainPanel.add(new Calander(year - 1, 12, selectedDay, mainPanel));
                }
                mainPanel.revalidate();
            }
        });

        top.add(left, BorderLayout.WEST);

        JLabel right = new JLabel(new ImageIcon(bufferedResizedRightImage));
        right.setCursor(new Cursor(Cursor.HAND_CURSOR));
        right.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                mainPanel.removeAll();
                if (month != 12) {
                    mainPanel.add(new Calander(year, month + 1, selectedDay, mainPanel));
                } else {
                    mainPanel.add(new Calander(year + 1, 1, selectedDay, mainPanel));
                }
                mainPanel.revalidate();
            }
        });
        top.add(right, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);

        JPanel days = new JPanel(new GridLayout(7, 7));
        days.setBackground(null);

        Color header = Color.decode("#f90069");
        days.add(new DayLabel("Sun", header, Color.white, false));
        days.add(new DayLabel("Mon", header, Color.white, false));
        days.add(new DayLabel("Tue", header, Color.white, false));
        days.add(new DayLabel("Wed", header, Color.white, false));
        days.add(new DayLabel("Thu", header, Color.white, false));
        days.add(new DayLabel("Fri", header, Color.white, false));
        days.add(new DayLabel("Sat", header, Color.white, false));

        String[] weekDays = new String[] { "SUNDAY", "MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY" };

        LocalDate firstDay = LocalDate.of(year, month, 1);

        int j = 0;
        while (!firstDay.getDayOfWeek().toString().equals(weekDays[j])) {
            days.add(new DayLabel("", Color.decode("#f0f0f0"), Color.black, false));
            j++;
        }

        int daysNum = YearMonth.of(year, month).lengthOfMonth();

        for (int i = 1; i <= daysNum; i++) {
            DayLabel dayLabel;
            if (selectedDay.getYear() == year && selectedDay.getMonthValue() == month && selectedDay.getDayOfMonth() == i) {
                dayLabel = new DayLabel(i + "", Color.decode("#0ecf78"), Color.black, true);
            } else {
                dayLabel = new DayLabel(i + "", Color.decode("#f0f0f0"), Color.black, true);
            }
            dayLabel.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (e.getClickCount() == 1) {
                        String dayText = dayLabel.getText();
                        LocalDate clickedDate = LocalDate.of(year, month, Integer.parseInt(dayText));
                        Bookkeping bookkeping = new Bookkeping(clickedDate);
                        bookkeping.setOnAccountChangedListener(() -> updateRemainingAmount());
                        bookkeping.setVisible(true);
                    }
                }
            });
            days.add(dayLabel);
        }

        for (int i = 0; i < (42 - (j + daysNum)); i++) {
            days.add(new DayLabel("", Color.decode("#f0f0f0"), Color.black, true));
        }
        add(days, BorderLayout.CENTER);

        // Bottom panel with buttons and remaining amount label
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(null);

        remainingAmountLabel = new JLabel();
        remainingAmountLabel.setHorizontalAlignment(JLabel.CENTER);
        remainingAmountLabel.setFont(new Font("Helvetica", Font.PLAIN, 18));
        updateRemainingAmount();
        bottomPanel.add(remainingAmountLabel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        buttonPanel.setBackground(null);

        JButton updateLimitButton = new JButton("修改最高花費限額");
        updateLimitButton.addActionListener(e -> {
            String newLimit = JOptionPane.showInputDialog(Calander.this, "請設定每月最高花費額度：");
            try {
                double limit = Double.parseDouble(newLimit);
                Main.setMonthlyLimit(limit);
                updateRemainingAmount();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(Calander.this, "請輸入有效的數字", "錯誤", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(Calander.this, "數據庫錯誤：" + ex.getMessage(), "錯誤", JOptionPane.ERROR_MESSAGE);
            }
        });
        buttonPanel.add(updateLimitButton);

        JButton generateAnalysisButton = new JButton("生成花費分析");
        generateAnalysisButton.addActionListener(e -> {
            int monthValue = LocalDate.now().getMonthValue();
            analyze_db.generateAnalysis(monthValue);
        });
        buttonPanel.add(generateAnalysisButton);

        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    /**
     * Updates the remaining amount label with the current remaining amount
     * based on the monthly limit and total expenses for the current month.
     */
    private void updateRemainingAmount() {
        try {
            double monthlyLimit = Main.getMonthlyLimit();
            LocalDate now = LocalDate.now();
            double totalExpense = analyze_db.monthlyExpense(now.getMonthValue());
            double remainingAmount = monthlyLimit - totalExpense;
            remainingAmountLabel.setText("剩餘金額: $" + String.format("%.2f", remainingAmount));
            if (remainingAmount < 0) {
                remainingAmountLabel.setForeground(Color.RED);
            } else {
                remainingAmountLabel.setForeground(Color.decode("#00cc00"));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(Calander.this, "數據庫錯誤：" + ex.getMessage(), "錯誤", JOptionPane.ERROR_MESSAGE);
        }
    }
}
