package com.hr.training.dto;

import lombok.Data;

@Data
public class SuccessionCandidateDTO {
    private Long candidateId;
    private Long personId;
    private String personName;
    private String currentPosition;
    private String readinessLevel;
    private String developmentPlan;
    private String expectedReadyDate;
    private String status;
}