package com.hr.organization.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrgPostCreateDTO {
    private String tenantId;
    @NotBlank private String postCode;
    @NotBlank private String postName;
    @NotNull private Long orgId;
    private String postCategory;
    private String postLevel;
    private String gradeRange;
    private Integer standardQuota;
    private String responsibility;
    private String qualification;
}