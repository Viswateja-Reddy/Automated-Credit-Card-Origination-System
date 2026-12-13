package com.hackathon.creditcard.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.hackathon.creditcard.service.EligibilityService.EligibilityResult;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EligibilityServiceTest {

    private EligibilityService eligibilityService;

    @BeforeEach
    void setUp() {
        eligibilityService = new EligibilityService();
    }

    @Test
    void evaluate_whenCreditScoreBelow600_returnsRejectedWithScoreReason() {
        EligibilityResult result = eligibilityService.evaluate(550, new BigDecimal("50000"));

        assertFalse(result.eligible());
        assertEquals(
                "Credit score is below the minimum required score of 600.",
                result.rejectionReason());
    }

    @Test
    void evaluate_whenAnnualIncomeBelow20000_returnsRejectedWithIncomeReason() {
        EligibilityResult result = eligibilityService.evaluate(700, new BigDecimal("15000"));

        assertFalse(result.eligible());
        assertEquals(
                "Annual income is below the minimum required income of 20000.",
                result.rejectionReason());
    }

    @Test
    void evaluate_whenBothCreditScoreAndIncomeFail_returnsRejectedWithBothReasons() {
        EligibilityResult result = eligibilityService.evaluate(550, new BigDecimal("15000"));

        assertFalse(result.eligible());
        assertTrue(result.rejectionReason().contains("minimum required score of 600"));
        assertTrue(result.rejectionReason().contains("minimum required income of 20000"));
    }

    @Test
    void evaluate_whenBothConditionsPass_returnsApprovedWithNoRejectionReason() {
        EligibilityResult result = eligibilityService.evaluate(700, new BigDecimal("50000"));

        assertTrue(result.eligible());
        assertNull(result.rejectionReason());
    }
}
