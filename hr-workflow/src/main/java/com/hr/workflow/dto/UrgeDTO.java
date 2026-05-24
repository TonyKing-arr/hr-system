package com.hr.workflow.dto;

import lombok.Data;

@Data
public class UrgeDTO {
    private String instanceNo;
    private String nodeKey;
    private String targetApproverId;
    private String urgeMessage;
}