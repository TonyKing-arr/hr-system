package com.hr.training.dto;

import lombok.Data;

@Data
public class CreditSummaryDTO {
    private Long personId;
    private String personName;
    private Long orgId;
    private String orgName;
    private Integer year;
    private Double totalCredits;
    private Double trainingCredits;
    private Double certificationCredits;
    private Double experienceCredits;
    private Double requiredCredits;
    private Double completionRate;
}