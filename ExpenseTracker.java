import java.io.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

class Transaction {
    private String type; // "Income" or "Expense"
    private double amount;
    private String category;
    private Date date;
    private String description;

    private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

    public Transaction(String type, double amount, String category, String dateStr, String description) throws ParseException {
        this.type = type;
        this.amount = amount;
        this.category = category;
        this.date = sdf.parse(dateStr);
        this.description = description;
    }

    public String getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public String getCategory() {
        return category;
    }

    public Date getDate() {
        return date;
    }

    public String getDescription() {
        return description;
    }

    public String toFileString() {
        return type + "," + amount + "," + category + "," + sdf.format(date) + "," + description;
    }

    public static Transaction fromFileString(String line) throws ParseException {
        String[] parts = line.split(",");
        return new Transaction(parts[0], Double.parseDouble(parts[1]), parts[2], parts[3], parts[4]);
    }

    @Override
    public String toString() {
        return String.format("[%s] %.2f | %s | %s | %s", type, amount, category, sdf.format(date), description);
    }
}

public class ExpenseTracker {
    private static final String FILE_NAME = "transactions.txt";
    private static final Scanner scanner = new Scanner(System.in);
    private static final List<Transaction> transactions = new ArrayList<>();

    public static void main(String[] args) {
        loadTransactions();
        int choice;

        do {
            System.out.println("\n==== Personal Expense Tracker ====");
            System.out.println("1. Add Income");
            System.out.println("2. Add Expense");
            System.out.println("3. View All Transactions");
            System.out.println("4. Generate Monthly Report");
            System.out.println("5. Exit");
            System.out.print("Enter your choice: ");
            choice = scanner.nextInt();
            scanner.nextLine(); // consume newline

            switch (choice) {
                case 1 -> addTransaction("Income");
                case 2 -> addTransaction("Expense");
                case 3 -> viewTransactions();
                case 4 -> generateMonthlyReport();
                case 5 -> System.out.println("Exiting... Goodbye!");
                default -> System.out.println("Invalid choice. Try again.");
            }
        } while (choice != 5);
    }

    private static void addTransaction(String type) {
        try {
            System.out.print("Enter amount: ");
            double amount = scanner.nextDouble();
            scanner.nextLine();

            System.out.print("Enter category: ");
            String category = scanner.nextLine();

            System.out.print("Enter date (yyyy-MM-dd): ");
            String dateStr = scanner.nextLine();

            System.out.print("Enter description: ");
            String description = scanner.nextLine();

            Transaction transaction = new Transaction(type, amount, category, dateStr, description);
            transactions.add(transaction);
            saveTransaction(transaction);

            System.out.println("Transaction added successfully!");
        } catch (Exception e) {
            System.out.println("Error: Invalid input. Please try again.");
        }
    }

    private static void viewTransactions() {
        if (transactions.isEmpty()) {
            System.out.println("No transactions available.");
            return;
        }

        System.out.println("\n--- All Transactions ---");
        for (Transaction t : transactions) {
            System.out.println(t);
        }
    }

    private static void generateMonthlyReport() {
        if (transactions.isEmpty()) {
            System.out.println("No transactions to generate report.");
            return;
        }

        System.out.print("Enter month (MM): ");
        int month = scanner.nextInt();
        System.out.print("Enter year (yyyy): ");
        int year = scanner.nextInt();

        double totalIncome = 0, totalExpense = 0;
        System.out.println("\n--- Monthly Report for " + month + "/" + year + " ---");

        Calendar cal = Calendar.getInstance();
        for (Transaction t : transactions) {
            cal.setTime(t.getDate());
            int tMonth = cal.get(Calendar.MONTH) + 1;
            int tYear = cal.get(Calendar.YEAR);

            if (tMonth == month && tYear == year) {
                System.out.println(t);
                if (t.getType().equalsIgnoreCase("Income")) {
                    totalIncome += t.getAmount();
                } else {
                    totalExpense += t.getAmount();
                }
            }
        }

        System.out.println("\nTotal Income: " + totalIncome);
        System.out.println("Total Expense: " + totalExpense);
        System.out.println("Net Balance: " + (totalIncome - totalExpense));
    }

    private static void saveTransaction(Transaction transaction) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME, true))) {
            writer.write(transaction.toFileString());
            writer.newLine();
        } catch (IOException e) {
            System.out.println("Error saving transaction: " + e.getMessage());
        }
    }

    private static void loadTransactions() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = reader.readLine()) != null) {
                try {
                    Transaction t = Transaction.fromFileString(line);
                    transactions.add(t);
                } catch (Exception ignored) {}
            }
        } catch (IOException e) {
            System.out.println("Error loading transactions: " + e.getMessage());
        }
    }
}