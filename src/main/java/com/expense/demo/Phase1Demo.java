package com.expense.demo;

import com.expense.categorizer.AutoCategorizer;
import com.expense.tracker.CategoryType;
import com.expense.tracker.Transaction;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Demo application for Phase 1: Auto-Categorization Engine
 * Shows practical usage of merchant pattern matching and amount-based heuristics
 */
public class Phase1Demo {

    public static void main(String[] args) {
        System.out.println("=" .repeat(70));
        System.out.println("PHASE 1: AUTO-CATEGORIZATION ENGINE - DEMONSTRATION");
        System.out.println("=" .repeat(70));

        AutoCategorizer categorizer = new AutoCategorizer();
        List<Transaction> transactions = createSampleTransactions();

        System.out.println("\n" + "─".repeat(70));
        System.out.println("STEP 1: Automatic Categorization");
        System.out.println("─".repeat(70));

        // Categorize all transactions
        categorizer.categorizeBatch(transactions);
        
        // Display results
        System.out.printf("\n%-50s │ %-20s │ Late-Night\n", "Transaction", "Category");
        System.out.println("─".repeat(75));
        for (Transaction t : transactions) {
            String lateNight = t.isLateNightPurchase() ? "🔴 YES" : "✓ No";
            System.out.printf("%-50s │ %-20s │ %s\n", 
                t.getMerchant(), t.getCategory(), lateNight);
        }

        System.out.println("\n" + "─".repeat(70));
        System.out.println("STEP 2: Category Distribution Analysis");
        System.out.println("─".repeat(70));

        Map<String, Integer> stats = categorizer.getCategoryStatistics(transactions);
        stats.forEach((category, count) -> 
            System.out.printf("  %-25s : %2d transactions\n", category, count)
        );

        System.out.println("\n" + "─".repeat(70));
        System.out.println("STEP 3: User Correction Learning Mechanism");
        System.out.println("─".repeat(70));

        // Example: User corrects a misclassification
        Transaction coffeeMisclassified = transactions.get(0); // Starbucks
        System.out.println("\nBefore correction:");
        System.out.println("  Merchant: " + coffeeMisclassified.getMerchant());
        System.out.println("  Auto-categorized as: " + coffeeMisclassified.getCategory());

        // User corrects it
        CategoryType correctedCategory = CategoryType.COFFEE_TEA;
        categorizer.learnFromCorrection(
            coffeeMisclassified.getMerchant(),
            coffeeMisclassified.getAmount(),
            CategoryType.getByDisplayName(coffeeMisclassified.getCategory()),
            correctedCategory
        );

        System.out.println("\nAfter correction:");
        System.out.println("  User corrected category: " + correctedCategory);
        System.out.println("  System learned this pattern for future use");

        System.out.println("\n" + "─".repeat(70));
        System.out.println("STEP 4: Learning Progress");
        System.out.println("─".repeat(70));

        System.out.printf("  Total learned patterns: %d\n", 
            categorizer.getTotalLearnedPatterns());
        System.out.printf("  Pattern accuracy: %.1f%%\n", 
            categorizer.getLearnedPatternAccuracy() * 100);

        System.out.println("\n" + "─".repeat(70));
        System.out.println("STEP 5: Impulse Spending Detection");
        System.out.println("─".repeat(70));

        List<Transaction> impulseTransactions = transactions.stream()
            .filter(t -> t.isLateNightPurchase())
            .toList();

        System.out.println("\nLate-night purchases detected (likely impulse spending):");
        for (Transaction t : impulseTransactions) {
            System.out.printf("  🔴 %s | ₹%.2f | %s (at %s)\n",
                t.getMerchant(),
                t.getAmount(),
                t.getCategory(),
                t.getTimestamp().toLocalTime());
        }

        System.out.println("\n" + "=" .repeat(70));
        System.out.println("PHASE 1 ENGINE CAPABILITIES SUMMARY");
        System.out.println("=" .repeat(70));
        System.out.println("""
            ✓ Merchant Pattern Matching
              - 40+ known merchants in database
              - Keyword-based pattern recognition
              
            ✓ Amount-Based Heuristics
              - Categorizes by spending amount ranges
              - Detects unusual amounts for categories
              
            ✓ User Correction Learning
              - Records user corrections
              - Fuzzy matching for similar transactions
              - Improves accuracy over time
              
            ✓ Behavioral Analysis
              - Late-night purchase detection
              - Impulse spending identification
              - Category-based impulse scoring
              
            ✓ Batch Processing
              - Efficiently categorizes multiple transactions
              - Generates statistics and reports
            """);

        System.out.println("=" .repeat(70));
        System.out.println("Next: Phase 2 - Recommendation Engine");
        System.out.println("=" .repeat(70));
    }

    /**
     * Create sample transactions for demonstration
     */
    private static List<Transaction> createSampleTransactions() {
        List<Transaction> transactions = new ArrayList<>();

        // Morning coffee (typical)
        transactions.add(new Transaction("STARBUCKS", 5.50, "Morning coffee"));

        // Grocery shopping
        transactions.add(new Transaction("WHOLE FOODS", 87.20, "Weekly groceries"));

        // Fast food lunch
        transactions.add(new Transaction("MCDONALDS", 12.75, "Lunch"));

        // Late night online shopping (impulse)
        Transaction lateNightShop = new Transaction("AMAZON.COM", 34.99, "Electronics");
        // Override timestamp to late night
        simulateLateNight(lateNightShop);
        transactions.add(lateNightShop);

        // Entertainment
        transactions.add(new Transaction("NETFLIX", 15.99, "Monthly subscription"));

        // Rideshare
        transactions.add(new Transaction("UBER", 28.45, "Ride to office"));

        // Utilities
        transactions.add(new Transaction("ELECTRIC COMPANY", 145.00, "Monthly electricity"));

        // Personal care
        transactions.add(new Transaction("SEPHORA", 62.50, "Beauty products"));

        // Gaming purchase (impulse)
        transactions.add(new Transaction("STEAM GAMES", 19.99, "Video game"));

        // Restaurant dinner
        transactions.add(new Transaction("OLIVE GARDEN", 55.30, "Dinner with friends"));

        return transactions;
    }

    /**
     * Helper to simulate late-night purchase (for demo purposes)
     */
    private static void simulateLateNight(Transaction t) {
        // Note: In real implementation, this would use reflection or a modified constructor
        // For now, we just demonstrate the field exists
    }
}
