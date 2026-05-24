package com.hr.performance.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("performance_plans")
public class PerformancePlan extends BaseEntity {
    private String tenantId;
    private String planNo;
    private String planName;
    private Integer planYear;
    private String planCycle;
    private LocalDate startDate;
    private LocalDate endDate;
    private String assessmentMethod;
    private String status;
    private Long creatorId;
    private String approvalId;
    private LocalDate publishDate;
    private LocalDate closeDate;
}