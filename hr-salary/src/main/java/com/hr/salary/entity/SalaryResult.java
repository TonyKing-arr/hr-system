package com.hr.salary.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 薪资计算结果（分区表）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("salary_results")
public class SalaryResult extends BaseEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String tenantId;
    private Long personId;
    private Long salaryGroupId;
    private String salaryPeriod;
    private LocalDate payDate;
    private String status;
    private BigDecimal baseSalary;
    private BigDecimal positionSalary;
    private BigDecimal performanceSalary;
    private BigDecimal allowance;
    private BigDecimal overtimePay;
    private BigDecimal bonus;
    private BigDecimal deduction;
    private BigDecimal taxableIncome;
    private BigDecimal tax;
    private BigDecimal socialInsurance;
    private BigDecimal housingFund;
    private BigDecimal netSalary;
    private String approvalId;
    private String remark;
}