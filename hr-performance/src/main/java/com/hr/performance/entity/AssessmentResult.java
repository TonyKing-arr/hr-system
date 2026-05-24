package com.hr.performance.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("assessment_results")
public class AssessmentResult extends BaseEntity {
    private String tenantId;
    private Long planId;
    private Long personId;
    private Long assessorId;
    private Double totalScore;
    private String grade;
    private String level;
    private String selfAssessment;
    private String managerAssessment;
    private String peerAssessment;
    private String finalAssessment;
    private String improvementPlan;
    private String status;
    private String approvalId;
    private LocalDate confirmDate;
}