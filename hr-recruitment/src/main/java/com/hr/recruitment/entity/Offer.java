package com.hr.recruitment.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("offers")
public class Offer extends BaseEntity {
    private String tenantId;
    private String offerNo;
    private Long resumeId;
    private String candidateName;
    private String position;
    private Long orgId;
    private String salary;
    private String probationSalary;
    private Integer probationMonths;
    private LocalDate expectedJoinDate;
    private LocalDate expireDate;
    private String approvalId;
    private String approvalStatus;
    private Long onboardingPersonId;
    private String status;
}