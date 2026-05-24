package com.hr.workflow.dto;

import lombok.Data;

@Data
public class ApprovalActionDTO {
    private String instanceNo;
    private String nodeKey;
    private String approverId;
    private String approverName;
    private String comment;
}