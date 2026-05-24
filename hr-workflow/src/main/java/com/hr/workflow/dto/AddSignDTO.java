package com.hr.workflow.dto;

import lombok.Data;

@Data
public class AddSignDTO {
    private String instanceNo;
    private String nodeKey;
    private String addSignUserId;
    private String addSignUserName;
    private String addSignType;
    private String addSignReason;
    private String requestApproverId;
}