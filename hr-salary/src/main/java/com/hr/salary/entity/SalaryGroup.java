package com.hr.salary.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 薪资组
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("salary_groups")
public class SalaryGroup extends BaseEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String tenantId;
    private String groupCode;
    private String groupName;
    private String description;
    private String status;
    private String currency;
    private String payCycle;
    private String payDay;
    private String taxPolicy;
    private String socialPolicy;
    private String fundPolicy;
}