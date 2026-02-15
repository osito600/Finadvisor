package com.expense.tracker;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents a financial transaction with merchant and behavioral analysis support.
 * This class is the foundation for the auto-categorization engine in Phase 1.
 */
public class Transaction {
    private String id;
    private LocalDateTime timestamp;
    private String merchant;
    private double amount;
    private String description;
    private String category;  // Auto-assigned by categorizer
    private String userCorrectedCategory;  // For learning mechanism
    private boolean isLateNightPurchase;
    private String accountId;
    private boolean isManualEntry;

    /**
     * Constructor for manual transaction entry
     */
    public Transaction(String merchant, double amount, String description) {
        this.id = generateId();
        this.timestamp = LocalDateTime.now();
        this.merchant = merchant;
        this.amount = amount;
        this.description = description;
        this.category = "UNCATEGORIZED";
        this.accountId = "MANUAL";
        this.isManualEntry = true;
        this.isLateNightPurchase = detectLateNightPurchase();
    }

    /**
     * Constructor for bank-imported transaction
     */
    public Transaction(String id, LocalDateTime timestamp, String merchant, 
                      double amount, String description, String accountId) {
        this.id = id;
        this.timestamp = timestamp;
        this.merchant = merchant;
        this.amount = amount;
        this.description = description;
        this.category = "UNCATEGORIZED";
        this.accountId = accountId;
        this.isManualEntry = false;
        this.isLateNightPurchase = detectLateNightPurchase();
    }

    /**
     * Detects if purchase was made during late night hours (11 PM - 6 AM)
     * Useful for identifying impulse spending patterns
     */
    private boolean detectLateNightPurchase() {
        int hour = timestamp.getHour();
        return hour >= 23 || hour < 6;
    }

    /**
     * Generate unique transaction ID
     */
    private String generateId() {
        return "TXN_" + System.currentTimeMillis() + "_" + (int)(Math.random() * 10000);
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getMerchant() {
        return merchant;
    }

    public double getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getUserCorrectedCategory() {
        return userCorrectedCategory;
    }

    public void setUserCorrectedCategory(String userCorrectedCategory) {
        this.userCorrectedCategory = userCorrectedCategory;
    }

    public boolean isLateNightPurchase() {
        return isLateNightPurchase;
    }

    public String getAccountId() {
        return accountId;
    }

    public boolean isManualEntry() {
        return isManualEntry;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | %s | ₹%.2f | %s%s",
                id,
                timestamp.toLocalDate(),
                merchant,
                amount,
                category,
                isLateNightPurchase ? " [LATE NIGHT ⏰]" : "");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Transaction that = (Transaction) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
