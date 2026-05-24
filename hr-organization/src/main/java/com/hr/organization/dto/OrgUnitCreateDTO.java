package com.hr.organization.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.time.LocalDate;

@Data
public class OrgUnitCreateDTO {
    private String tenantId;
    @NotBlank private String orgCode;
    @NotBlank private String orgName;
    @NotBlank private String orgType;
    private Long parentId;
    private Integer orgLevel;
    private Long managerId;
    private Integer headcount;
    private Integer sortOrder;
    private LocalDate effectiveDate;
}