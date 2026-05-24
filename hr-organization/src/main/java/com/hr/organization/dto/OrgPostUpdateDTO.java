package com.hr.organization.dto;

import lombok.Data;

@Data
public class OrgPostUpdateDTO {
    private String postName;
    private String postCategory;
    private String postLevel;
    private String gradeRange;
    private Integer standardQuota;
    private String responsibility;
    private String qualification;
    private String status;
}