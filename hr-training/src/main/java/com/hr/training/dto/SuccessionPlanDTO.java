package com.hr.training.dto;

import lombok.Data;

@Data
public class SuccessionPlanDTO {
    private String planNo;
    private String planName;
    private String targetPosition;
    private Long orgId;
    private String orgName;
    private String criticalLevel;
    private Integer successorCount;
    private Integer readyCount;
    private String status;
}