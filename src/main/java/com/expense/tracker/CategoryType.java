package com.expense.tracker;

/**
 * Enumeration of transaction categories with behavioral classifications.
 * Categories are grouped by behavioral type to enable intelligent spending analysis
 * and impulse pattern detection.
 */
public enum CategoryType {
    // Essential Expenses
    GROCERIES("Groceries", "Essential", 0.0),
    UTILITIES("Utilities", "Essential", 0.0),
    RENT_MORTGAGE("Rent/Mortgage", "Essential", 0.0),
    INSURANCE("Insurance", "Essential", 0.0),
    HEALTHCARE("Healthcare", "Essential", 0.0),
    TRANSPORTATION("Transportation", "Essential", 0.0),
    
    // Discretionary Spending
    DINING("Dining Out", "Discretionary", 0.15),
    ENTERTAINMENT("Entertainment", "Discretionary", 0.15),
    SHOPPING("Shopping", "Discretionary", 0.15),
    
    // Impulse/Luxury
    COFFEE_TEA("Coffee & Tea", "Impulse", 0.25),
    FAST_FOOD("Fast Food", "Impulse", 0.20),
    ONLINE_SHOPPING("Online Shopping", "Impulse", 0.20),
    SUBSCRIPTIONS("Subscriptions", "Impulse", 0.15),
    GAMING("Gaming & Apps", "Impulse", 0.25),
    PERSONAL_CARE("Personal Care", "Discretionary", 0.10),
    CLOTHING("Clothing", "Discretionary", 0.10),
    
    // Financial
    DEBT_PAYMENT("Debt Payment", "Financial", 0.0),
    INVESTMENT("Investment", "Financial", 0.0),
    SAVINGS("Savings", "Financial", 0.0),
    
    // Other
    UNCATEGORIZED("Uncategorized", "Other", 0.0);

    private final String displayName;
    private final String behavioralType;
    private final double impulseScore;  // 0 = essential, 1 = pure impulse

    CategoryType(String displayName, String behavioralType, double impulseScore) {
        this.displayName = displayName;
        this.behavioralType = behavioralType;
        this.impulseScore = impulseScore;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBehavioralType() {
        return behavioralType;
    }

    public double getImpulseScore() {
        return impulseScore;
    }

    /**
     * Check if this is an essential category
     */
    public boolean isEssential() {
        return "Essential".equals(behavioralType);
    }

    /**
     * Check if this is an impulse category
     */
    public boolean isImpulse() {
        return "Impulse".equals(behavioralType);
    }

    /**
     * Check if this is a discretionary category
     */
    public boolean isDiscretionary() {
        return "Discretionary".equals(behavioralType);
    }

    /**
     * Get category by name (case-insensitive)
     */
    public static CategoryType getByDisplayName(String name) {
        if (name == null) return UNCATEGORIZED;
        
        for (CategoryType category : CategoryType.values()) {
            if (category.displayName.equalsIgnoreCase(name)) {
                return category;
            }
        }
        return UNCATEGORIZED;
    }
}
