
import java.util.*;
import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

class Stock {
    String symbol;
    String name;
    double price;

    Stock(String symbol, String name, double price) {
        this.symbol = symbol;
        this.name = name;
        this.price = price;
    }
}

class Transaction {
    String type;
    String symbol;
    int quantity;
    double price;
    String date;

    Transaction(String type, String symbol, int quantity, double price) {
        this.type = type;
        this.symbol = symbol;
        this.quantity = quantity;
        this.price = price;
        this.date = LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")
        );
    }

    public String toString() {
        return date + " | " + type + " | " + symbol
            + " | Quantity: " + quantity
            + " | Price: Rs." + price;
    }
}

class User {
    String name;
    double cash;

    Map<String, Integer> holdings = new HashMap<>();
    Map<String, Double> averageBuyPrice = new HashMap<>();

    User(String name) {
        this.name = name;
        this.cash = 100000.00;
    }
}

public class Main {

    static Scanner sc = new Scanner(System.in);

    static Map<String, Stock> market = new LinkedHashMap<>();
    static User user = new User("Investor");

    static final String PORTFOLIO_FILE = "portfolio.txt";
    static final String HISTORY_FILE = "transaction_history.txt";
    static final String PERFORMANCE_FILE = "portfolio_history.csv";

    public static void main(String[] args) {

        loadMarket();
        loadPortfolio();

        System.out.println("==================================");
        System.out.println("     STOCK TRADING PLATFORM");
        System.out.println("==================================");

      int choice;

do {
    System.out.println("\n========== STOCK TRADING PLATFORM ==========");
    System.out.println("1. View Market Data");
    System.out.println("2. Update Stock Prices");
    System.out.println("3. Buy Stocks");
    System.out.println("4. Sell Stocks");
    System.out.println("5. View Portfolio");
    System.out.println("6. View Transaction History");
    System.out.println("7. Track Portfolio Performance");
    System.out.println("8. Exit");

    System.out.print("\nEnter your choice: ");

    choice = sc.nextInt();

    switch (choice) {
        case 1:
            displayMarket();
            break;

        case 2:
            updateStockPrices();
            break;

        case 3:
            buyStock();
            break;

        case 4:
            sellStock();
            break;

        case 5:
            displayPortfolio();
            break;

        case 6:
            displayTransactions();
            break;

        case 7:
            trackPerformance();
            break;

        case 8:
            savePortfolio();
            System.out.println("Thank you for using Stock Trading Platform!");
            break;

        default:
            System.out.println("Invalid choice. Try again.");
    }

} while (choice != 8);

sc.close();

        sc.close();
    }

    static void loadMarket() {
        market.put("TCS", new Stock("TCS", "Tata Consultancy Services", 3500));
        market.put("INFY", new Stock("INFY", "Infosys", 1800));
        market.put("RELIANCE", new Stock("RELIANCE", "Reliance Industries", 2900));
        market.put("HDFC", new Stock("HDFC", "HDFC Bank", 1700));
        market.put("WIPRO", new Stock("WIPRO", "Wipro", 550));
    }

    static void displayMarket() {
    System.out.println("\n========== STOCK MARKET ==========");

    System.out.printf("%-12s %-32s %-12s%n",
            "Symbol", "Company", "Price");

    for (Stock stock : market.values()) {
        System.out.printf("%-12s %-32s Rs.%-10.2f%n",
                stock.symbol, stock.name, stock.price);
    }

    System.out.println("==================================");
}
static void updateStockPrices() {
    Random random = new Random();

    for (Stock stock : market.values()) {
        double change = (random.nextDouble() * 10) - 5;
        stock.price += stock.price * change / 100;

        stock.price = Math.max(1, stock.price);
    }

    System.out.println("\nStock market prices updated successfully!");
}

   static void buyStock() {
    displayMarket();

    System.out.print("\nEnter stock symbol to buy: ");
    String symbol = sc.next().toUpperCase();

    Stock stock = market.get(symbol);

    if (stock == null) {
        System.out.println("Stock not found.");
        return;
    }

    System.out.print("Enter quantity: ");
    int quantity = sc.nextInt();

    if (quantity <= 0) {
        System.out.println("Quantity must be greater than zero.");
        return;
    }

    double total = stock.price * quantity;

    if (total > user.cash) {
        System.out.println("Insufficient balance.");
        return;
    }

    int oldQuantity = user.holdings.getOrDefault(symbol, 0);
    double oldAverage = user.averageBuyPrice.getOrDefault(symbol, 0.0);

    double newAverage =
        ((oldQuantity * oldAverage) + total) / (oldQuantity + quantity);

    user.cash -= total;

    user.holdings.put(symbol, oldQuantity + quantity);
    user.averageBuyPrice.put(symbol, newAverage);

    saveTransaction(new Transaction("BUY", symbol, quantity, stock.price));
    savePortfolio();

    System.out.println("Stock purchased successfully!");
    System.out.printf("Total Amount: Rs.%.2f%n", total);
    System.out.printf("Average Buy Price: Rs.%.2f%n", newAverage);
}

   static void sellStock() {
    System.out.print("\nEnter stock symbol to sell: ");
    String symbol = sc.next().toUpperCase();

    Stock stock = market.get(symbol);

    if (stock == null) {
        System.out.println("Stock not found.");
        return;
    }

    int owned = user.holdings.getOrDefault(symbol, 0);

    if (owned <= 0) {
        System.out.println("You do not own this stock.");
        return;
    }

    System.out.print("Enter quantity to sell: ");
    int quantity = sc.nextInt();

    if (quantity <= 0 || quantity > owned) {
        System.out.println("Invalid quantity.");
        return;
    }

    double total = stock.price * quantity;
    double averageBuy = user.averageBuyPrice.getOrDefault(symbol, 0.0);
    double profitLoss = (stock.price - averageBuy) * quantity;

    user.cash += total;

    int remaining = owned - quantity;

    if (remaining == 0) {
        user.holdings.remove(symbol);
        user.averageBuyPrice.remove(symbol);
    } else {
        user.holdings.put(symbol, remaining);
    }

    saveTransaction(new Transaction("SELL", symbol, quantity, stock.price));
    savePortfolio();

    System.out.println("Stock sold successfully!");
    System.out.printf("Amount Received: Rs.%.2f%n", total);
    System.out.printf("Profit/Loss on Sale: Rs.%.2f%n", profitLoss);
}

    static double calculatePortfolioValue() {
        double value = 0;

        for (String symbol : user.holdings.keySet()) {
            Stock stock = market.get(symbol);

            if (stock != null) {
                value += stock.price * user.holdings.get(symbol);
            }
        }

        return value;
    }

   static void displayPortfolio() {
    System.out.println("\n========== MY PORTFOLIO ==========");

    System.out.printf("Available Cash: Rs.%.2f%n", user.cash);

    double stockValue = 0;
    double investedValue = 0;

    if (user.holdings.isEmpty()) {
        System.out.println("\nNo stocks purchased yet.");
    } else {
        System.out.println("\nYour Holdings:");

        System.out.printf("%-12s %-10s %-15s %-15s %-15s%n",
                "Symbol", "Quantity", "Buy Price", "Current Price", "Profit/Loss");

        for (String symbol : user.holdings.keySet()) {
            Stock stock = market.get(symbol);
            int quantity = user.holdings.get(symbol);

            double buyPrice =
                    user.averageBuyPrice.getOrDefault(symbol, stock.price);

            double currentValue = stock.price * quantity;
            double invested = buyPrice * quantity;
            double profitLoss = currentValue - invested;

            stockValue += currentValue;
            investedValue += invested;

            System.out.printf("%-12s %-10d Rs.%-12.2f Rs.%-12.2f Rs.%-12.2f%n",
                    symbol, quantity, buyPrice, stock.price, profitLoss);
        }
    }

    double totalProfitLoss = stockValue - investedValue;
    double profitPercentage = investedValue > 0
            ? (totalProfitLoss / investedValue) * 100
            : 0;

    System.out.println("\n-----------------------------------");
    System.out.printf("Total Invested: Rs.%.2f%n", investedValue);
    System.out.printf("Current Stock Value: Rs.%.2f%n", stockValue);
    System.out.printf("Total Profit/Loss: Rs.%.2f (%.2f%%)%n",
            totalProfitLoss, profitPercentage);
    System.out.printf("Total Portfolio Value: Rs.%.2f%n",
            user.cash + stockValue);

    System.out.println("===================================");
}

    static void saveTransaction(Transaction transaction) {
        try {
            Files.writeString(
                Path.of(HISTORY_FILE),
                transaction.toString() + System.lineSeparator(),
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
            );
        } catch (IOException e) {
            System.out.println("Could not save transaction history.");
        }
    }

    static void displayTransactions() {
        System.out.println("\n---------- TRANSACTION HISTORY ----------");

        try {
            Path path = Path.of(HISTORY_FILE);

            if (!Files.exists(path)) {
                System.out.println("No transactions available.");
                return;
            }

            List<String> lines = Files.readAllLines(path);

            if (lines.isEmpty()) {
                System.out.println("No transactions available.");
            } else {
                for (String line : lines) {
                    System.out.println(line);
                }
            }

        } catch (IOException e) {
            System.out.println("Unable to read transaction history.");
        }
    }

    static void trackPerformance() {
        double stockValue = calculatePortfolioValue();
        double totalValue = user.cash + stockValue;

        String record = LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")
        ) + "," + user.cash + "," + stockValue + "," + totalValue;

        try {
            Path path = Path.of(PERFORMANCE_FILE);

            if (!Files.exists(path)) {
                Files.writeString(path,
                    "Date,Available Cash,Stock Value,Total Portfolio Value\n",
                    StandardOpenOption.CREATE
                );
            }

            Files.writeString(path,
                record + System.lineSeparator(),
                StandardOpenOption.APPEND
            );

            System.out.printf("\nCurrent Portfolio Value: Rs.%.2f%n", totalValue);
            System.out.println("Performance snapshot saved successfully!");

        } catch (IOException e) {
            System.out.println("Unable to save performance data.");
        }
    }
static void savePortfolio() {
    try {
        StringBuilder data = new StringBuilder();

        data.append(user.cash).append("\n");

        for (String symbol : user.holdings.keySet()) {
            data.append(symbol)
                .append(",")
                .append(user.holdings.get(symbol))
                .append(",")
                .append(user.averageBuyPrice.getOrDefault(symbol, 0.0))
                .append("\n");
        }

        Files.writeString(Path.of(PORTFOLIO_FILE), data.toString());

    } catch (IOException e) {
        System.out.println("Unable to save portfolio.");
    }
}

   static void loadPortfolio() {
    Path path = Path.of(PORTFOLIO_FILE);

    if (!Files.exists(path)) {
        return;
    }

    try {
        List<String> lines = Files.readAllLines(path);

        if (lines.isEmpty()) {
            return;
        }

        user.cash = Double.parseDouble(lines.get(0));

        for (int i = 1; i < lines.size(); i++) {
            String[] parts = lines.get(i).split(",");

            if (parts.length >= 2 && market.containsKey(parts[0])) {
                String symbol = parts[0];
                int quantity = Integer.parseInt(parts[1]);

                if (quantity > 0) {
                    user.holdings.put(symbol, quantity);

                    double averagePrice;

                    if (parts.length >= 3) {
                        averagePrice = Double.parseDouble(parts[2]);
                    } else {
                        averagePrice = market.get(symbol).price;
                    }

                    user.averageBuyPrice.put(symbol, averagePrice);
                }
            }
        }

    } catch (Exception e) {
        System.out.println("Could not load saved portfolio.");
    }
}
}