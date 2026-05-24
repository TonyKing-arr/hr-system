package com.hr.organization.dto;

import lombok.Data;
import java.util.List;

@Data
public class OrgTreeDTO {
    private Long id;
    private String orgCode;
    private String orgName;
    private String orgType;
    private Long parentId;
    private Integer orgLevel;
    private List<OrgTreeDTO> children;
}