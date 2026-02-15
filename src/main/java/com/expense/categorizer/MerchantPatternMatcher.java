package com.expense.categorizer;

import com.expense.tracker.CategoryType;
import java.util.*;
import java.util.regex.Pattern;

/**
 * Uses merchant name patterns to categorize transactions.
 * Maintains a database of known merchants and keyword patterns.
 */
public class MerchantPatternMatcher {
    
    private Map<String, CategoryType> merchantDatabase;
    private Map<CategoryType, List<Pattern>> keywordPatterns;

    public MerchantPatternMatcher() {
        initializeMerchantDatabase();
        initializeKeywordPatterns();
    }

    /**
     * Initialize known merchant -> category mappings
     */
    private void initializeMerchantDatabase() {
        merchantDatabase = new HashMap<>();
        
        // Groceries
        merchantDatabase.put("AMAZON FRESH", CategoryType.GROCERIES);
        merchantDatabase.put("WHOLE FOODS", CategoryType.GROCERIES);
        merchantDatabase.put("WALMART SUPERCENTER", CategoryType.GROCERIES);
        merchantDatabase.put("COSTCO", CategoryType.GROCERIES);
        merchantDatabase.put("KROGER", CategoryType.GROCERIES);
        merchantDatabase.put("SAFEWAY", CategoryType.GROCERIES);
        
        // Dining
        merchantDatabase.put("PIZZA HUT", CategoryType.DINING);
        merchantDatabase.put("MCDONALDS", CategoryType.FAST_FOOD);
        merchantDatabase.put("STARBUCKS", CategoryType.COFFEE_TEA);
        merchantDatabase.put("CHIPOTLE", CategoryType.DINING);
        merchantDatabase.put("CHICK-FIL-A", CategoryType.FAST_FOOD);
        
        // Shopping
        merchantDatabase.put("AMAZON.COM", CategoryType.ONLINE_SHOPPING);
        merchantDatabase.put("EBAY", CategoryType.ONLINE_SHOPPING);
        merchantDatabase.put("TARGET", CategoryType.SHOPPING);
        merchantDatabase.put("ZARA", CategoryType.CLOTHING);
        merchantDatabase.put("H&M", CategoryType.CLOTHING);
        
        // Subscriptions
        merchantDatabase.put("NETFLIX", CategoryType.SUBSCRIPTIONS);
        merchantDatabase.put("SPOTIFY", CategoryType.SUBSCRIPTIONS);
        merchantDatabase.put("APPLE ID", CategoryType.SUBSCRIPTIONS);
        
        // Transportation
        merchantDatabase.put("UBER", CategoryType.TRANSPORTATION);
        merchantDatabase.put("LYFT", CategoryType.TRANSPORTATION);
        merchantDatabase.put("SHELL OIL", CategoryType.TRANSPORTATION);
        merchantDatabase.put("CHEVRON", CategoryType.TRANSPORTATION);
        
        // Entertainment
        merchantDatabase.put("REGAL CINEMA", CategoryType.ENTERTAINMENT);
        merchantDatabase.put("IMAX", CategoryType.ENTERTAINMENT);
        merchantDatabase.put("STEAM GAMES", CategoryType.GAMING);
    }

    /**
     * Initialize keyword patterns for flexible matching
     */
    private void initializeKeywordPatterns() {
        keywordPatterns = new HashMap<>();
        
        // Coffee/Tea keywords
        List<Pattern> coffeePatterns = Arrays.asList(
            Pattern.compile("(?i).*coff.*"),
            Pattern.compile("(?i).*cafe.*"),
            Pattern.compile("(?i).*dunkin.*"),
            Pattern.compile("(?i).*espresso.*")
        );
        keywordPatterns.put(CategoryType.COFFEE_TEA, coffeePatterns);
        
        // Fast Food keywords
        List<Pattern> fastFoodPatterns = Arrays.asList(
            Pattern.compile("(?i).*burger.*"),
            Pattern.compile("(?i).*taco.*"),
            Pattern.compile("(?i).*sandwich.*"),
            Pattern.compile("(?i).*chicken.*"),
            Pattern.compile("(?i).*kfc.*")
        );
        keywordPatterns.put(CategoryType.FAST_FOOD, fastFoodPatterns);
        
        // Online Shopping keywords
        List<Pattern> shoppingPatterns = Arrays.asList(
            Pattern.compile("(?i).*amazon.*"),
            Pattern.compile("(?i).*ebay.*"),
            Pattern.compile("(?i).*shop.*"),
            Pattern.compile("(?i).*cart.*")
        );
        keywordPatterns.put(CategoryType.ONLINE_SHOPPING, shoppingPatterns);
        
        // Gas/Fuel keywords
        List<Pattern> gasPatterns = Arrays.asList(
            Pattern.compile("(?i).*gas.*"),
            Pattern.compile("(?i).*fuel.*"),
            Pattern.compile("(?i).*shell.*"),
            Pattern.compile("(?i).*chevron.*"),
            Pattern.compile("(?i).*bp.*")
        );
        keywordPatterns.put(CategoryType.TRANSPORTATION, gasPatterns);
    }

    /**
     * Find category for a merchant name
     */
    public CategoryType findCategory(String merchant) {
        if (merchant == null || merchant.trim().isEmpty()) {
            return CategoryType.UNCATEGORIZED;
        }

        String upperMerchant = merchant.toUpperCase().trim();

        // Exact match
        if (merchantDatabase.containsKey(upperMerchant)) {
            return merchantDatabase.get(upperMerchant);
        }

        // Keyword pattern matching
        for (Map.Entry<CategoryType, List<Pattern>> entry : keywordPatterns.entrySet()) {
            for (Pattern pattern : entry.getValue()) {
                if (pattern.matcher(merchant).matches()) {
                    return entry.getKey();
                }
            }
        }

        return CategoryType.UNCATEGORIZED;
    }

    /**
     * Add a new merchant to the database for learning
     */
    public void addMerchant(String merchant, CategoryType category) {
        merchantDatabase.put(merchant.toUpperCase(), category);
    }

    /**
     * Get all known merchants for a category
     */
    public Set<String> getMerchantsForCategory(CategoryType category) {
        return merchantDatabase.entrySet().stream()
            .filter(e -> e.getValue() == category)
            .map(Map.Entry::getKey)
            .collect(java.util.stream.Collectors.toSet());
    }

    /**
     * Get total known merchants
     */
    public int getTotalKnownMerchants() {
        return merchantDatabase.size();
    }
}
