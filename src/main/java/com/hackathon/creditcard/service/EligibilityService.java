package com.hackathon.creditcard.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class EligibilityService {

    public static final int MIN_CREDIT_SCORE = 600;
    public static final BigDecimal MIN_ANNUAL_INCOME = new BigDecimal("20000");

    private static final String LOW_CREDIT_SCORE_REASON =
            "Credit score is below the minimum required score of 600.";
    private static final String LOW_INCOME_REASON =
            "Annual income is below the minimum required income of 20000.";

    /**
     * Evaluates whether an applicant meets the credit score and annual income thresholds.
     */
    public EligibilityResult evaluate(Integer creditScore, BigDecimal annualIncome) {
        List<String> reasons = new ArrayList<>();

        if (creditScore == null || creditScore < MIN_CREDIT_SCORE) {
            reasons.add(LOW_CREDIT_SCORE_REASON);
        }

        if (annualIncome == null || annualIncome.compareTo(MIN_ANNUAL_INCOME) < 0) {
            reasons.add(LOW_INCOME_REASON);
        }

        if (reasons.isEmpty()) {
            return new EligibilityResult(true, null);
        }

        return new EligibilityResult(false, String.join(" ", reasons));
    }

    public record EligibilityResult(boolean eligible, String rejectionReason) {
    }
}
