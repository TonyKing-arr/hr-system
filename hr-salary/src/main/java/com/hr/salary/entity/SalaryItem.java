package com.hr.salary.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 薪资项目
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("salary_items")
public class SalaryItem extends BaseEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String tenantId;
    private String itemCode;
    private String itemName;
    private String category;
    private String direction;
    private String dataSource;
    private String formula;
    private String unit;
    private BigDecimal defaultValue;
    private Integer isSystem;
    private Integer isVisible;
    private Integer sortOrder;
    private String status;
}