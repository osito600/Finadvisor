package com.expense.categorizer;

import com.expense.tracker.CategoryType;

/**
 * Uses amount-based heuristics to categorize transactions.
 * Analyzes spending amount patterns typical for different categories.
 */
public class AmountBasedHeuristics {

    /**
     * Categorize based on transaction amount and merchant keywords
     * Different spending amounts indicate different spending types
     */
    public CategoryType categorizeByAmount(double amount, String merchant, String description) {
        String combined = (merchant + " " + description).toLowerCase();

        // Very low amounts (micro transactions) - usually coffee/snacks/impulse
        if (amount < 5) {
            if (combined.contains("coffee") || combined.contains("cafe") || 
                combined.contains("donut") || combined.contains("snack")) {
                return CategoryType.COFFEE_TEA;
            }
            return CategoryType.FAST_FOOD; // Default for small amounts
        }

        // Low amounts (5-20) - fast food, coffee, small shopping
        if (amount >= 5 && amount < 20) {
            if (combined.contains("food") || combined.contains("restaurant") ||
                combined.contains("dining")) {
                return CategoryType.DINING;
            }
            if (combined.contains("shop") || combined.contains("amazon") ||
                combined.contains("store")) {
                return CategoryType.SHOPPING;
            }
            return CategoryType.FAST_FOOD;
        }

        // Medium amounts (20-100) - groceries, dining, shopping
        if (amount >= 20 && amount < 100) {
            if (combined.contains("grocery") || combined.contains("whole foods") ||
                combined.contains("costco") || combined.contains("walmart")) {
                return CategoryType.GROCERIES;
            }
            if (combined.contains("restaurant") || combined.contains("dining") ||
                combined.contains("cafe")) {
                return CategoryType.DINING;
            }
            if (combined.contains("shop") || combined.contains("amazon") ||
                combined.contains("target") || combined.contains("mall")) {
                return CategoryType.SHOPPING;
            }
            return CategoryType.GROCERIES; // Default for medium amounts
        }

        // Large amounts (100+) - typically essential purchases
        if (amount >= 100) {
            if (combined.contains("utility") || combined.contains("electric") ||
                combined.contains("water") || combined.contains("internet")) {
                return CategoryType.UTILITIES;
            }
            if (combined.contains("insurance")) {
                return CategoryType.INSURANCE;
            }
            if (combined.contains("rent") || combined.contains("mortgage")) {
                return CategoryType.RENT_MORTGAGE;
            }
            if (combined.contains("doctor") || combined.contains("hospital") ||
                combined.contains("pharmacy")) {
                return CategoryType.HEALTHCARE;
            }
            // Large online purchases could be shopping or deliveries
            if (combined.contains("amazon") || combined.contains("ebay")) {
                return CategoryType.ONLINE_SHOPPING;
            }
            return CategoryType.UNCATEGORIZED; // Ambiguous large amount
        }

        return CategoryType.UNCATEGORIZED;
    }

    /**
     * Calculate average typical amount for a category
     * Useful for anomaly detection
     */
    public double getTypicalAmount(CategoryType category) {
        return switch (category) {
            case COFFEE_TEA -> 3.50;
            case FAST_FOOD -> 10.00;
            case DINING -> 35.00;
            case GROCERIES -> 60.00;
            case SHOPPING -> 45.00;
            case TRANSPORTATION -> 25.00;
            case UTILITIES -> 150.00;
            case RENT_MORTGAGE -> 1200.00;
            case INSURANCE -> 200.00;
            case HEALTHCARE -> 100.00;
            case SUBSCRIPTIONS -> 15.00;
            case GAMING -> 20.00;
            case PERSONAL_CARE -> 30.00;
            case CLOTHING -> 60.00;
            default -> 50.00;
        };
    }

    /**
     * Check if amount is unusual for the category
     */
    public boolean isUnusualAmount(double amount, CategoryType category) {
        double typical = getTypicalAmount(category);
        double deviation = Math.abs(amount - typical) / typical;
        return deviation > 0.5; // More than 50% deviation is unusual
    }

    /**
     * Get amount range for a category
     */
    public AmountRange getAmountRange(CategoryType category) {
        return switch (category) {
            case COFFEE_TEA -> new AmountRange(1.00, 8.00);
            case FAST_FOOD -> new AmountRange(5.00, 20.00);
            case DINING -> new AmountRange(15.00, 100.00);
            case GROCERIES -> new AmountRange(20.00, 200.00);
            case SHOPPING -> new AmountRange(10.00, 300.00);
            case TRANSPORTATION -> new AmountRange(5.00, 100.00);
            case UTILITIES -> new AmountRange(50.00, 500.00);
            case RENT_MORTGAGE -> new AmountRange(500.00, 5000.00);
            case INSURANCE -> new AmountRange(50.00, 1000.00);
            case HEALTHCARE -> new AmountRange(20.00, 5000.00);
            case SUBSCRIPTIONS -> new AmountRange(5.00, 50.00);
            case GAMING -> new AmountRange(0.99, 100.00);
            case PERSONAL_CARE -> new AmountRange(10.00, 150.00);
            case CLOTHING -> new AmountRange(20.00, 200.00);
            default -> new AmountRange(0.01, 10000.00);
        };
    }

    /**
     * Inner class for amount range representation
     */
    public static class AmountRange {
        public double min;
        public double max;

        public AmountRange(double min, double max) {
            this.min = min;
            this.max = max;
        }

        public boolean isInRange(double amount) {
            return amount >= min && amount <= max;
        }
    }
}
