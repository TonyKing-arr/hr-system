package com.hr.salary.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 计算公式
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("salary_formulas")
public class SalaryFormula extends BaseEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String tenantId;
    private String formulaCode;
    private String formulaName;
    private String expression;
    private String description;
    private String parameters;
    private String status;
}