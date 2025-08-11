import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.text.DecimalFormat;
import java.util.InputMismatchException;

/**
 * Custom exception for portfolio-related errors.
 */
class PortfolioException extends Exception {
    public PortfolioException(String message) {
        super(message);
    }
}

/**
 * Represents a single stock holding.
 * It's an immutable object to ensure data integrity.
 */
final class Stock {
    private final String symbol;
    private final int quantity;
    private final double purchasePrice;

    public Stock(String symbol, int quantity, double purchasePrice) {
        if (symbol == null || symbol.trim().isEmpty()) {
            throw new IllegalArgumentException("Stock symbol cannot be empty.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be a positive number.");
        }
        if (purchasePrice <= 0.0) {
            throw new IllegalArgumentException("Purchase price must be a positive number.");
        }
        this.symbol = symbol.toUpperCase();
        this.quantity = quantity;
        this.purchasePrice = purchasePrice;
    }

    // Getters for all fields
    public String getSymbol() { return symbol; }
    public int getQuantity() { return quantity; }
    public double getPurchasePrice() { return purchasePrice; }

    @Override
    public String toString() {
        return String.format("Symbol: %s, Quantity: %d, Purchase Price: $%.2f",
                             symbol, quantity, purchasePrice);
    }
}

/**
 * The core class that manages the entire stock portfolio.
 * It uses a HashMap for efficient access to stocks by symbol.
 */
class Portfolio {
    private final Map<String, Stock> holdings;

    public Portfolio() {
        this.holdings = new HashMap<>();
    }

    /**
     * Adds a stock to the portfolio. If the stock symbol already exists, it updates the holding.
     * @param newStock The stock to add.
     */
    public void addStock(Stock newStock) throws PortfolioException {
        if (holdings.containsKey(newStock.getSymbol())) {
            throw new PortfolioException("Stock with this symbol already exists. Use 'Update' to modify it.");
        }
        holdings.put(newStock.getSymbol(), newStock);
        System.out.println("Stock added to portfolio.");
    }

    /**
     * Removes a stock from the portfolio by its symbol.
     * @param symbol The symbol of the stock to remove.
     */
    public void removeStock(String symbol) throws PortfolioException {
        if (holdings.remove(symbol.toUpperCase()) == null) {
            throw new PortfolioException("Stock not found in portfolio: " + symbol);
        }
        System.out.println("Stock removed from portfolio.");
    }

    /**
     * Calculates the total current value of the portfolio.
     * This method simulates fetching real-time prices.
     * @return A map of stock symbols to their current values.
     */
    public Map<String, Double> getCurrentValues() {
        Map<String, Double> currentValues = new HashMap<>();
        for (String symbol : holdings.keySet()) {
            // In a real application, this would be an API call to get the latest price.
            // For this example, we'll use a simulated random price change.
            double currentPrice = getSimulatedCurrentPrice(symbol);
            currentValues.put(symbol, currentPrice);
        }
        return currentValues;
    }

    /**
     * Calculates the total value of the portfolio.
     * @return The total portfolio value.
     */
    public double getTotalPortfolioValue() {
        double totalValue = 0.0;
        Map<String, Double> currentPrices = getCurrentValues();
        for (Map.Entry<String, Stock> entry : holdings.entrySet()) {
            Stock stock = entry.getValue();
            double currentPrice = currentPrices.getOrDefault(stock.getSymbol(), stock.getPurchasePrice());
            totalValue += currentPrice * stock.getQuantity();
        }
        return totalValue;
    }

    /**
     * Calculates the total profit or loss for the portfolio.
     * @return The total profit/loss amount.
     */
    public double getTotalProfitOrLoss() {
        double totalPurchaseValue = 0.0;
        for (Stock stock : holdings.values()) {
            totalPurchaseValue += stock.getPurchasePrice() * stock.getQuantity();
        }
        return getTotalPortfolioValue() - totalPurchaseValue;
    }

    /**
     * Displays a detailed summary of the portfolio.
     */
    public void displaySummary() {
        DecimalFormat df = new DecimalFormat("#,##0.00");
        if (holdings.isEmpty()) {
            System.out.println("Portfolio is empty.");
            return;
        }

        System.out.println("\n--- Portfolio Summary ---");
        System.out.println("-------------------------");
        Map<String, Double> currentPrices = getCurrentValues();

        for (Stock stock : holdings.values()) {
            double currentPrice = currentPrices.getOrDefault(stock.getSymbol(), stock.getPurchasePrice());
            double currentValue = currentPrice * stock.getQuantity();
            double profitLoss = currentValue - (stock.getPurchasePrice() * stock.getQuantity());
            double profitLossPercentage = (profitLoss / (stock.getPurchasePrice() * stock.getQuantity())) * 100;

            System.out.println("Stock: " + stock.getSymbol());
            System.out.println("  Quantity: " + stock.getQuantity());
            System.out.println("  Purchase Price: $" + df.format(stock.getPurchasePrice()));
            System.out.println("  Current Price: $" + df.format(currentPrice));
            System.out.println("  Current Value: $" + df.format(currentValue));
            System.out.println("  P/L: $" + df.format(profitLoss) + " (" + df.format(profitLossPercentage) + "%)");
            System.out.println("-------------------------");
        }

        double totalValue = getTotalPortfolioValue();
        double totalProfitLoss = getTotalProfitOrLoss();
        double totalPurchaseValue = totalValue - totalProfitLoss;
        double totalPercentage = (totalProfitLoss / totalPurchaseValue) * 100;

        System.out.println("\n--- Overall Performance ---");
        System.out.println("Total Portfolio Value: $" + df.format(totalValue));
        System.out.println("Total P/L: $" + df.format(totalProfitLoss) + " (" + df.format(totalPercentage) + "%)");
    }
    
    /**
     * Simulates fetching a current stock price.
     * This could be replaced with a real API call.
     * @param symbol The stock symbol.
     * @return A randomly generated price based on the purchase price.
     */
    private double getSimulatedCurrentPrice(String symbol) {
        // Find the stock to get its purchase price
        Stock stock = holdings.get(symbol);
        if (stock == null) {
            return 0.0; // Should not happen in this logic, but for safety.
        }
        
        // Simulate a price that is up to +/- 10% from the purchase price
        double min = stock.getPurchasePrice() * 0.9;
        double max = stock.getPurchasePrice() * 1.1;
        return min + (Math.random() * (max - min));
    }
}

/**
 * The main application class to handle user interaction.
 */
public class PortfolioManager {

    private static Portfolio portfolio = new Portfolio();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        int choice;
        do {
            displayMenu();
            System.out.print("Enter your choice: ");
            try {
                choice = scanner.nextInt();
                scanner.nextLine(); // Consume newline
                handleChoice(choice);
            } catch (InputMismatchException e) {
                System.err.println("Invalid input. Please enter a number.");
                scanner.nextLine(); // Clear the invalid input from the scanner
                choice = -1; // Reset choice to loop again
            }
        } while (choice != 5);

        scanner.close();
    }

    private static void displayMenu() {
        System.out.println("\n--- Stock Portfolio Tracker ---");
        System.out.println("1. Add a new stock holding");
        System.out.println("2. Remove a stock holding");
        System.out.println("3. View portfolio summary");
        System.out.println("4. Refresh and view summary");
        System.out.println("5. Exit");
    }

    private static void handleChoice(int choice) {
        try {
            switch (choice) {
                case 1:
                    addStockHolding();
                    break;
                case 2:
                    removeStockHolding();
                    break;
                case 3:
                case 4:
                    portfolio.displaySummary();
                    break;
                case 5:
                    System.out.println("Exiting portfolio tracker.");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        } catch (PortfolioException e) {
            System.err.println("Error: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private static void addStockHolding() {
        try {
            System.out.print("Enter stock symbol: ");
            String symbol = scanner.nextLine();
            System.out.print("Enter quantity: ");
            int quantity = scanner.nextInt();
            System.out.print("Enter purchase price: ");
            double purchasePrice = scanner.nextDouble();
            scanner.nextLine(); // Consume newline

            Stock newStock = new Stock(symbol, quantity, purchasePrice);
            portfolio.addStock(newStock);
        } catch (InputMismatchException e) {
            System.err.println("Invalid input. Quantity must be an integer, and price must be a number.");
            scanner.nextLine(); // Clear invalid input
        } catch (IllegalArgumentException | PortfolioException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private static void removeStockHolding() {
        System.out.print("Enter stock symbol to remove: ");
        String symbol = scanner.nextLine();
        try {
            portfolio.removeStock(symbol);
        } catch (PortfolioException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}
