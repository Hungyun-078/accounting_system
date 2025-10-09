# Accounting System

It opens to a calendar.

After selecting a date on the calendar and pressing, the accounting system (income, various types of expenses) will be displayed.

The data will be stored in the database. Then, the expense data is retrieved from the MySQL database and a corresponding pie chart is generated.

## datbase design

There is a dataset with two table: account, settings
|account|meaning|setting|meaning|
|-------|-------|--------|------|
|id|index|id|index|
|year/month/date|the expense/income date|money_limit|limitation of cost|
|label|expense/income|year/month|limit month|
|category|type of expense/income|   |   |
|money|The cost/deposit|   | |

## GUI display

### Calendar
<img width="355" height="225" alt="截圖 2025-10-10 凌晨1 54 01" src="https://github.com/user-attachments/assets/f76a5aea-e039-487c-a2d9-926c67f5bd6d" />

### Accounting history
<img width="681" height="237" alt="截圖 2025-10-10 凌晨1 54 58" src="https://github.com/user-attachments/assets/08b0e331-45c3-49bf-9042-9cf589219644" />

### Setting limitation of expense
<img width="706" height="438" alt="截圖 2025-10-10 凌晨1 56 05" src="https://github.com/user-attachments/assets/a923a44c-6f66-49a3-addd-de107f88002c" />

### Analysis of expense
<img width="706" height="339" alt="截圖 2025-10-10 凌晨1 56 41" src="https://github.com/user-attachments/assets/dbccb5f8-53c0-4e41-8661-eb7ac5d7534e" />




