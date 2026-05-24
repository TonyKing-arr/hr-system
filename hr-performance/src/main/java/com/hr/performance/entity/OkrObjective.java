package com.hr.performance.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("okr_objectives")
public class OkrObjective extends BaseEntity {
    private String tenantId;
    private Long planId;
    private String objectiveNo;
    private String objectiveTitle;
    private String objectiveType;
    private Long ownerId;
    private Long parentId;
    private Integer confidence;
    private Double progress;
    private String status;
}