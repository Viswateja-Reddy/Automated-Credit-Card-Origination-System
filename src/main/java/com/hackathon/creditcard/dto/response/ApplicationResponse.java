package com.hackathon.creditcard.dto.response;

import com.hackathon.creditcard.enums.ApplicationStatus;
import com.hackathon.creditcard.integration.CardIssueResult;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ApplicationResponse {

    private Long applicationId;
    private String applicantName;
    private String email;
    private ApplicationStatus status;
    private String rejectionReason;
    private BigDecimal annualIncome;
    private Integer creditScore;
    private LocalDateTime createdAt;
    private CardIssueResult cardDetails;

    public ApplicationResponse() {
    }

    public ApplicationResponse(
            Long applicationId,
            String applicantName,
            String email,
            ApplicationStatus status,
            String rejectionReason,
            BigDecimal annualIncome,
            Integer creditScore,
            LocalDateTime createdAt,
            CardIssueResult cardDetails) {
        this.applicationId = applicationId;
        this.applicantName = applicantName;
        this.email = email;
        this.status = status;
        this.rejectionReason = rejectionReason;
        this.annualIncome = annualIncome;
        this.creditScore = creditScore;
        this.createdAt = createdAt;
        this.cardDetails = cardDetails;
    }

    public Long getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(Long applicationId) {
        this.applicationId = applicationId;
    }

    public String getApplicantName() {
        return applicantName;
    }

    public void setApplicantName(String applicantName) {
        this.applicantName = applicantName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public void setStatus(ApplicationStatus status) {
        this.status = status;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

    public BigDecimal getAnnualIncome() {
        return annualIncome;
    }

    public void setAnnualIncome(BigDecimal annualIncome) {
        this.annualIncome = annualIncome;
    }

    public Integer getCreditScore() {
        return creditScore;
    }

    public void setCreditScore(Integer creditScore) {
        this.creditScore = creditScore;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public CardIssueResult getCardDetails() {
        return cardDetails;
    }

    public void setCardDetails(CardIssueResult cardDetails) {
        this.cardDetails = cardDetails;
    }
}
