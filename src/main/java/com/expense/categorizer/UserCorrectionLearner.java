package com.expense.categorizer;

import com.expense.tracker.CategoryType;
import java.util.*;

/**
 * Learns from user corrections to improve categorization accuracy over time.
 * Maintains a database of user-corrected categorizations for pattern recognition.
 */
public class UserCorrectionLearner {
    
    private static class CorrectionRecord {
        String merchant;
        double amount;
        CategoryType category;
        long timestamp;
        int correctionsCount = 1;

        CorrectionRecord(String merchant, double amount, CategoryType category) {
            this.merchant = merchant;
            this.amount = amount;
            this.category = category;
            this.timestamp = System.currentTimeMillis();
        }

        String getKey() {
            return merchant.toUpperCase() + "_" + roundAmount(amount);
        }

        private static double roundAmount(double amount) {
            return Math.round(amount * 100.0) / 100.0;
        }
    }

    private Map<String, CorrectionRecord> correctionDatabase;
    private int totalCorrections = 0;
    private int accurateCorrections = 0;

    public UserCorrectionLearner() {
        this.correctionDatabase = new HashMap<>();
    }

    /**
     * Record a user correction for learning
     */
    public void recordCorrection(String merchant, double amount, CategoryType correctedCategory) {
        String key = generateKey(merchant, amount);
        
        if (correctionDatabase.containsKey(key)) {
            CorrectionRecord record = correctionDatabase.get(key);
            record.correctionsCount++;
            record.timestamp = System.currentTimeMillis();
        } else {
            correctionDatabase.put(key, 
                new CorrectionRecord(merchant, amount, correctedCategory));
        }
        
        totalCorrections++;
        accurateCorrections++;
    }

    /**
     * Get learned category for a merchant and amount
     * Returns null if no learned pattern exists
     */
    public CategoryType getLearnedCategory(String merchant, double amount) {
        String key = generateKey(merchant, amount);
        
        if (correctionDatabase.containsKey(key)) {
            return correctionDatabase.get(key).category;
        }

        // Try fuzzy matching with similar amounts (within 10%)
        String merchantUpper = merchant.toUpperCase();
        for (Map.Entry<String, CorrectionRecord> entry : correctionDatabase.entrySet()) {
            String recordMerchant = entry.getValue().merchant.toUpperCase();
            if (recordMerchant.equals(merchantUpper)) {
                double diff = Math.abs(amount - entry.getValue().amount) / entry.getValue().amount;
                if (diff < 0.1) { // Within 10%
                    return entry.getValue().category;
                }
            }
        }

        return null;
    }

    /**
     * Get top suggestions for a merchant based on learned patterns
     */
    public List<CategoryType> getSuggestions(String merchant) {
        String merchantUpper = merchant.toUpperCase();
        return correctionDatabase.values().stream()
            .filter(record -> record.merchant.toUpperCase().contains(merchantUpper))
            .sorted((r1, r2) -> Integer.compare(r2.correctionsCount, r1.correctionsCount))
            .map(record -> record.category)
            .distinct()
            .limit(3)
            .toList();
    }

    /**
     * Get learning statistics
     */
    public int getTotalPatterns() {
        return correctionDatabase.size();
    }

    /**
     * Get accuracy of learned patterns
     */
    public double getAccuracy() {
        if (totalCorrections == 0) return 0.0;
        return (double) accurateCorrections / totalCorrections;
    }

    /**
     * Get correction database size
     */
    public int getDatabaseSize() {
        return correctionDatabase.size();
    }

    /**
     * Get a report of all learned patterns
     */
    public Map<String, CategoryType> getLearningReport() {
        Map<String, CategoryType> report = new HashMap<>();
        correctionDatabase.forEach((key, record) -> {
            report.put(record.merchant + " (~₹" + record.amount + ")", record.category);
        });
        return report;
    }

    /**
     * Clear learning database (optional reset)
     */
    public void clearLearning() {
        correctionDatabase.clear();
        totalCorrections = 0;
        accurateCorrections = 0;
    }

    /**
     * Generate composite key for merchant and amount
     */
    private String generateKey(String merchant, double amount) {
        return merchant.toUpperCase().trim() + "_" + roundAmount(amount);
    }

    private double roundAmount(double amount) {
        return Math.round(amount * 100.0) / 100.0;
    }
}
