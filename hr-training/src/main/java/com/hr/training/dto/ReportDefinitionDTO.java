package com.hr.training.dto;

import lombok.Data;

@Data
public class ReportDefinitionDTO {
    private String reportCode;
    private String reportName;
    private String reportType;
    private String category;
    private String description;
    private String dataSource;
    private String parameters;
    private String scheduleCron;
    private String status;
}