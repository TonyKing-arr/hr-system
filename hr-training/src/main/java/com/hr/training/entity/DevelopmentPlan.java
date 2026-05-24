package com.hr.training.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("development_plans")
public class DevelopmentPlan extends BaseEntity {
    private String tenantId;
    private Long personId;
    private Integer planYear;
    private String planType;
    private String developmentGoals;
    private String actionItems;
    private LocalDate startDate;
    private LocalDate endDate;
    private Double progress;
    private String status;
    private Long supervisorId;
    private String approvalId;
}