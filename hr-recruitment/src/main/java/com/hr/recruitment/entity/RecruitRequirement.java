package com.hr.recruitment.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("recruit_requirements")
public class RecruitRequirement extends BaseEntity {
    private String tenantId;
    private String requireNo;
    private Long orgId;
    private String orgPath;
    private Long postId;
    private String postName;
    private Integer headCount;
    private Integer filledCount;
    private String urgency;
    private String requirementReason;
    private String jobDescription;
    private String status;
}