package com.hr.organization.dto;

import lombok.Data;

@Data
public class OrgQuotaSummaryDTO {
    private Long orgId;
    private String orgName;
    private Integer totalPlanQuota;
    private Integer totalActualCount;
    private Integer totalAvailable;
    private Integer postCount;
}