package com.hr.workflow.dto;

import lombok.Data;

@Data
public class TransferDTO {
    private String instanceNo;
    private String nodeKey;
    private String fromApproverId;
    private String toApproverId;
    private String toApproverName;
    private String transferReason;
}