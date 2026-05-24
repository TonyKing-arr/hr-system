package com.hr.organization.dto;

import lombok.Data;

@Data
public class OrgUnitUpdateDTO {
    private String orgName;
    private String orgType;
    private Long parentId;
    private Long managerId;
    private Integer headcount;
    private Integer sortOrder;
    private String status;
}