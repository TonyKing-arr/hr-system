package com.hr.workflow.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ApprovalRecordDTO {
    private Long recordId;
    private String instanceNo;
    private String nodeName;
    private String approverId;
    private String approverName;
    private String action;
    private String comment;
    private LocalDateTime approveTime;
    private Long durationMs;
    private String actionSource;
}