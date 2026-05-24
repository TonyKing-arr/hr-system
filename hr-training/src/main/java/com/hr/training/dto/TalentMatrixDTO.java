package com.hr.training.dto;

import lombok.Data;

@Data
public class TalentMatrixDTO {
    private Long personId;
    private String personName;
    private Long orgId;
    private String orgName;
    private Integer year;
    private String performanceLevel;
    private String potentialLevel;
    private String matrixPosition;
    private String reviewNotes;
    private String developmentPlan;
}