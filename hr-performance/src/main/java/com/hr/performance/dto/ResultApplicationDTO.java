package com.hr.performance.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class ResultApplicationDTO {
    private String applicationId;
    private Long planId;
    private String planName;
    private Long personId;
    private String personName;
    private String applicationType;
    private String beforeValue;
    private String afterValue;
    private LocalDate applicationDate;
    private String approvalStatus;
    private String remark;
}