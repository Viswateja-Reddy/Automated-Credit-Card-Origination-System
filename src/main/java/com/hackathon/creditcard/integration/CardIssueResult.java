package com.hackathon.creditcard.integration;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Shared card summary returned by Part 2 (Virtual Card Management) upon card issuance.
 * Excludes sensitive fields such as full card number, CVV, PIN, and PIN hash.
 */
public class CardIssueResult {

    private Long cardId;
    private String maskedCardNumber;
    private String cardTier;
    private BigDecimal creditLimit;
    private LocalDate expiryDate;

    public CardIssueResult() {
    }

    public CardIssueResult(
            Long cardId,
            String maskedCardNumber,
            String cardTier,
            BigDecimal creditLimit,
            LocalDate expiryDate) {
        this.cardId = cardId;
        this.maskedCardNumber = maskedCardNumber;
        this.cardTier = cardTier;
        this.creditLimit = creditLimit;
        this.expiryDate = expiryDate;
    }

    public Long getCardId() {
        return cardId;
    }

    public void setCardId(Long cardId) {
        this.cardId = cardId;
    }

    public String getMaskedCardNumber() {
        return maskedCardNumber;
    }

    public void setMaskedCardNumber(String maskedCardNumber) {
        this.maskedCardNumber = maskedCardNumber;
    }

    public String getCardTier() {
        return cardTier;
    }

    public void setCardTier(String cardTier) {
        this.cardTier = cardTier;
    }

    public BigDecimal getCreditLimit() {
        return creditLimit;
    }

    public void setCreditLimit(BigDecimal creditLimit) {
        this.creditLimit = creditLimit;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }
}
