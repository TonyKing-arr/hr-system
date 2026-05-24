package com.hr.training.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("succession_plans")
public class SuccessionPlan extends BaseEntity {
    private String tenantId;
    private String planNo;
    private String planName;
    private String targetPosition;
    private Long orgId;
    private String criticalLevel;
    private Integer successorCount;
    private String status;
    private Long creatorId;
    private String approvalId;
}