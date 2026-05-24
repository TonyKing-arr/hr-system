package com.hr.workflow.dto;

import lombok.Data;

@Data
public class WorkflowDeployDTO {
    private String processKey;
    private String processName;
    private String processCategory;
    private String processDescription;
    private String bpmnXml;
    private String formConfig;
    private String businessKeyPrefix;
    private String processType;
}