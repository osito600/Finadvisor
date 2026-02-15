package com.expense.categorizer;

import com.expense.tracker.CategoryType;
import com.expense.tracker.Transaction;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Auto-categorization engine that uses merchant matching and amount-based heuristics.
 * This is the core Phase 1 implementation for intelligent transaction categorization.
 */
public class AutoCategorizer {
    
    private MerchantPatternMatcher merchantMatcher;
    private AmountBasedHeuristics amountHeuristics;
    private UserCorrectionLearner correctionLearner;

    public AutoCategorizer() {
        this.merchantMatcher = new MerchantPatternMatcher();
        this.amountHeuristics = new AmountBasedHeuristics();
        this.correctionLearner = new UserCorrectionLearner();
    }

    /**
     * Categorize a transaction using multiple heuristics
     * Priority: User corrections > Merchant patterns > Amount-based heuristics
     */
    public CategoryType categorizeTransaction(Transaction transaction) {
        // Check if user has corrected this before (learning mechanism)
        CategoryType learnedCategory = correctionLearner.getLearnedCategory(
            transaction.getMerchant(), 
            transaction.getAmount()
        );
        if (learnedCategory != null) {
            transaction.setCategory(learnedCategory.name());
            return learnedCategory;
        }

        // Try merchant pattern matching
        CategoryType merchantCategory = merchantMatcher.findCategory(transaction.getMerchant());
        if (merchantCategory != null && merchantCategory != CategoryType.UNCATEGORIZED) {
            transaction.setCategory(merchantCategory.name());
            return merchantCategory;
        }

        // Fall back to amount-based heuristics
        CategoryType amountCategory = amountHeuristics.categorizeByAmount(
            transaction.getAmount(),
            transaction.getMerchant(),
            transaction.getDescription()
        );
        transaction.setCategory(amountCategory.name());
        return amountCategory;
    }

    /**
     * Batch categorize multiple transactions
     */
    public void categorizeBatch(List<Transaction> transactions) {
        transactions.forEach(this::categorizeTransaction);
    }

    /**
     * Learn from user correction for future categorizations
     */
    public void learnFromCorrection(String merchant, double amount, 
                                   CategoryType originalCategory, 
                                   CategoryType correctedCategory) {
        if (!originalCategory.equals(correctedCategory)) {
            correctionLearner.recordCorrection(merchant, amount, correctedCategory);
        }
    }

    /**
     * Get categorization statistics
     */
    public Map<String, Integer> getCategoryStatistics(List<Transaction> transactions) {
        return transactions.stream()
            .collect(Collectors.groupingBy(
                Transaction::getCategory,
                Collectors.summingInt(t -> 1)
            ));
    }

    /**
     * Get accuracy metrics
     */
    public double getLearnedPatternAccuracy() {
        return correctionLearner.getAccuracy();
    }

    /**
     * Get learning progress
     */
    public int getTotalLearnedPatterns() {
        return correctionLearner.getTotalPatterns();
    }
}
