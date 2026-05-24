package com.hr.organization.dto;

import lombok.Data;

@Data
public class OrgUnitQueryDTO {
    private String tenantId;
    private String orgType;
    private String orgName;
    private String status;
    private long current = 1;
    private long size = 20;
}