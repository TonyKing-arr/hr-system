package com.hr.workflow.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class WorkflowInstanceDTO {
    private String instanceNo;
    private String processKey;
    private String processName;
    private String businessKey;
    private String title;
    private String initiatorId;
    private String initiatorName;
    private String currentNode;
    private String currentApprovers;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Long durationMs;
    private String status;
}