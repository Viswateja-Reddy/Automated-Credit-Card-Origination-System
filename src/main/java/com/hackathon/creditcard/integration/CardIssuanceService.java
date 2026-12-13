package com.hackathon.creditcard.integration;

import com.hackathon.creditcard.entity.Application;

/**
 * Shared integration contract between Part 1 (Customer Application & Eligibility)
 * and Part 2 (Virtual Card Management).
 *
 * <p>Part 2's {@code CardService} must implement this interface so that approved
 * applications automatically trigger virtual card issuance without coupling Part 1
 * to Part 2's internal implementation.
 */
public interface CardIssuanceService {

    /**
     * Issues a virtual credit card for an approved application.
     *
     * @param application the persisted approved application
     * @return summary of the issued card (without CVV, PIN, or full card number)
     */
    CardIssueResult issueCard(Application application);
}
