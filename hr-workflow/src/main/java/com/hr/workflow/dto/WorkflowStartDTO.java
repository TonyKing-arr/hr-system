package com.hr.workflow.dto;

import lombok.Data;
import java.util.Map;

@Data
public class WorkflowStartDTO {
    private String processKey;
    private String businessKey;
    private String businessType;
    private String title;
    private String initiatorId;
    private String initiatorName;
    private Map<String, Object> variables;
}