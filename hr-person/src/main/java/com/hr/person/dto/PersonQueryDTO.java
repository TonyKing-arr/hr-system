package com.hr.person.dto;

import lombok.Data;

@Data
public class PersonQueryDTO {
    private String tenantId;
    private Long orgId;
    private String name;
    private String employeeNo;
    private String status;
    private long current = 1;
    private long size = 20;
}